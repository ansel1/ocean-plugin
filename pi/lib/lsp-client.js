import { spawn } from 'node:child_process';
import fs from 'node:fs/promises';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

/**
 * Minimal stdio JSON-RPC LSP client for `ocean check --lsp`.
 * Uses UTF-8 byte lengths for Content-Length framing.
 */
export class OceanLspClient {
  constructor(options = {}) {
    this.command = options.command || process.env.OCEAN_BIN || 'ocean';
    this.args = options.args || ['check', '--lsp'];
    this.rootDir = options.rootDir || process.cwd();
    this.env = {
      ...process.env,
      ...(process.env.OCEAN_SRC ? { OCEAN_SRC: process.env.OCEAN_SRC } : {}),
      ...(options.env || {}),
    };
    this.proc = null;
    this.nextId = 1;
    this.pending = new Map();
    this.buffer = Buffer.alloc(0);
    this.docs = new Map(); // uri -> { version, text }
    this.diagnosticsByUri = new Map(); // uri -> Diagnostic[]
    this.diagWaiters = new Map(); // uri -> Array<(diags) => void>
    this.initPromise = null;
    this.closed = false;
  }

  async ensureStarted() {
    if (this.initPromise) {
      return this.initPromise;
    }
    this.initPromise = this._start();
    try {
      return await this.initPromise;
    } catch (err) {
      this.initPromise = null;
      throw err;
    }
  }

  async _start() {
    this.closed = false;
    const proc = spawn(this.command, this.args, {
      cwd: this.rootDir,
      env: this.env,
      stdio: ['pipe', 'pipe', 'pipe'],
    });
    this.proc = proc;

    let stderr = '';
    proc.stderr.on('data', (chunk) => {
      stderr += chunk.toString('utf8');
    });

    proc.stdout.on('data', (chunk) => {
      this._onData(chunk);
    });

    proc.on('error', (err) => {
      this._rejectAll(new Error(`Ocean LSP process error: ${err.message}`));
    });

    proc.on('exit', (code, signal) => {
      this.proc = null;
      this.initPromise = null;
      if (!this.closed) {
        this._rejectAll(
          new Error(`Ocean LSP exited unexpectedly (code=${code}, signal=${signal})${stderr ? `: ${stderr.trim()}` : ''}`),
        );
      }
    });

    const initResult = await this.request('initialize', {
      processId: process.pid,
      rootUri: pathToFileURL(path.resolve(this.rootDir)).href,
      capabilities: {
        textDocument: {
          hover: { contentFormat: ['markdown', 'plaintext'] },
          completion: { completionItem: { snippetSupport: false } },
          publishDiagnostics: {},
        },
      },
    });
    this.notify('initialized', {});
    return initResult;
  }

  _rejectAll(err) {
    for (const { reject, timer } of this.pending.values()) {
      clearTimeout(timer);
      reject(err);
    }
    this.pending.clear();
  }

  _onData(chunk) {
    this.buffer = Buffer.concat([this.buffer, chunk]);
    while (true) {
      let headerEnd = this.buffer.indexOf('\r\n\r\n');
      let sepLen = 4;
      if (headerEnd === -1) {
        headerEnd = this.buffer.indexOf('\n\n');
        sepLen = 2;
      }
      if (headerEnd === -1) {
        return;
      }
      const header = this.buffer.subarray(0, headerEnd).toString('ascii');
      const match = /content-length:\s*(\d+)/i.exec(header);
      if (!match) {
        this.buffer = this.buffer.subarray(headerEnd + sepLen);
        continue;
      }
      const contentLength = Number.parseInt(match[1], 10);
      const bodyStart = headerEnd + sepLen;
      if (this.buffer.length < bodyStart + contentLength) {
        return;
      }
      const bodyStr = this.buffer.subarray(bodyStart, bodyStart + contentLength).toString('utf8');
      this.buffer = this.buffer.subarray(bodyStart + contentLength);

      let msg;
      try {
        msg = JSON.parse(bodyStr);
      } catch {
        continue;
      }
      this._dispatch(msg);
    }
  }

  _dispatch(msg) {
    if (msg.id !== undefined && msg.id !== null) {
      const entry = this.pending.get(msg.id);
      if (!entry) {
        return;
      }
      this.pending.delete(msg.id);
      clearTimeout(entry.timer);
      if (msg.error) {
        entry.reject(new Error(`LSP error ${msg.error.code}: ${msg.error.message}`));
      } else {
        entry.resolve(msg.result);
      }
      return;
    }

    if (msg.method === 'textDocument/publishDiagnostics' && msg.params?.uri) {
      const uri = msg.params.uri;
      const diags = Array.isArray(msg.params.diagnostics) ? msg.params.diagnostics : [];
      this.diagnosticsByUri.set(uri, diags);
      const waiters = this.diagWaiters.get(uri);
      if (waiters && waiters.length > 0) {
        this.diagWaiters.delete(uri);
        for (const resolve of waiters) {
          resolve(diags);
        }
      }
    }
  }

  _send(payload) {
    if (!this.proc || !this.proc.stdin.writable) {
      throw new Error('Ocean LSP process is not running');
    }
    const body = Buffer.from(JSON.stringify(payload), 'utf8');
    const header = Buffer.from(`Content-Length: ${body.length}\r\n\r\n`, 'ascii');
    this.proc.stdin.write(Buffer.concat([header, body]));
  }

  request(method, params, timeoutMs = 15000) {
    const id = this.nextId++;
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        this.pending.delete(id);
        reject(new Error(`Ocean LSP request timed out: ${method}`));
      }, timeoutMs);
      this.pending.set(id, { resolve, reject, timer });
      try {
        this._send({ jsonrpc: '2.0', id, method, params });
      } catch (err) {
        this.pending.delete(id);
        clearTimeout(timer);
        reject(err);
      }
    });
  }

  notify(method, params) {
    this._send({ jsonrpc: '2.0', method, params });
  }

  uriFor(filePath) {
    const abs = path.isAbsolute(filePath) ? filePath : path.resolve(this.rootDir, filePath);
    return pathToFileURL(abs).href;
  }

  async syncDocument(filePath, explicitText) {
    await this.ensureStarted();
    const abs = path.isAbsolute(filePath) ? filePath : path.resolve(this.rootDir, filePath);
    const text = explicitText !== undefined ? explicitText : await fs.readFile(abs, 'utf8');
    const uri = pathToFileURL(abs).href;
    const prev = this.docs.get(uri);
    if (!prev) {
      this.docs.set(uri, { version: 1, text });
      const waitDiag = this._waitForDiagnostics(uri, 2000);
      this.notify('textDocument/didOpen', {
        textDocument: { uri, languageId: 'ocean', version: 1, text },
      });
      await waitDiag;
    } else if (prev.text !== text) {
      const version = prev.version + 1;
      this.docs.set(uri, { version, text });
      const waitDiag = this._waitForDiagnostics(uri, 2000);
      this.notify('textDocument/didChange', {
        textDocument: { uri, version },
        contentChanges: [{ text }],
      });
      await waitDiag;
    }
    return uri;
  }

  _waitForDiagnostics(uri, timeoutMs = 2000) {
    return new Promise((resolve) => {
      const list = this.diagWaiters.get(uri) || [];
      let done = false;
      const finish = (diags) => {
        if (done) return;
        done = true;
        clearTimeout(timer);
        resolve(diags);
      };
      const timer = setTimeout(() => {
        const current = this.diagWaiters.get(uri);
        if (current) {
          const filtered = current.filter((fn) => fn !== finish);
          if (filtered.length > 0) this.diagWaiters.set(uri, filtered);
          else this.diagWaiters.delete(uri);
        }
        finish(this.diagnosticsByUri.get(uri) || []);
      }, timeoutMs);
      list.push(finish);
      this.diagWaiters.set(uri, list);
    });
  }

  async diagnostics(filePath, explicitText) {
    const uri = await this.syncDocument(filePath, explicitText);
    return this.diagnosticsByUri.get(uri) || [];
  }

  async hover(filePath, line0, character0) {
    const uri = await this.syncDocument(filePath);
    return this.request('textDocument/hover', {
      textDocument: { uri },
      position: { line: line0, character: character0 },
    });
  }

  async definition(filePath, line0, character0) {
    const uri = await this.syncDocument(filePath);
    return this.request('textDocument/definition', {
      textDocument: { uri },
      position: { line: line0, character: character0 },
    });
  }

  async references(filePath, line0, character0, includeDeclaration = true) {
    const uri = await this.syncDocument(filePath);
    return this.request('textDocument/references', {
      textDocument: { uri },
      position: { line: line0, character: character0 },
      context: { includeDeclaration },
    });
  }

  async completion(filePath, line0, character0) {
    const uri = await this.syncDocument(filePath);
    return this.request('textDocument/completion', {
      textDocument: { uri },
      position: { line: line0, character: character0 },
    });
  }

  async shutdown() {
    this.closed = true;
    const proc = this.proc;
    if (!proc) {
      return;
    }
    try {
      await this.request('shutdown', null, 3000);
      this.notify('exit', null);
    } catch {
      // Ignore errors during shutdown and force-terminate below if needed.
    }
    await new Promise((resolve) => {
      if (!this.proc) {
        resolve();
        return;
      }
      const killTimer = setTimeout(() => {
        try {
          proc.kill('SIGKILL');
        } catch {
          // Process already exited.
        }
        resolve();
      }, 1500);
      proc.once('exit', () => {
        clearTimeout(killTimer);
        resolve();
      });
    });
    this.proc = null;
    this.initPromise = null;
    this.docs.clear();
  }
}
