import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { OceanLspClient } from '../lib/lsp-client.js';
import { registerOceanHighlight } from '../lib/ocean-hljs.js';

function formatSeverity(severity) {
  switch (severity) {
    case 1:
      return 'error';
    case 2:
      return 'warning';
    case 3:
      return 'info';
    case 4:
      return 'hint';
    default:
      return 'diagnostic';
  }
}

function formatDiagnostics(filePath, diags) {
  if (!diags || diags.length === 0) {
    return `${filePath}: no diagnostics`;
  }
  return diags
    .map((d) => {
      const line = (d.range?.start?.line ?? 0) + 1;
      const col = (d.range?.start?.character ?? 0) + 1;
      return `${filePath}:${line}:${col}: ${formatSeverity(d.severity)}: ${d.message}`;
    })
    .join('\n');
}

function formatLocations(result) {
  if (!result) {
    return 'No locations found.';
  }
  const items = Array.isArray(result) ? result : [result];
  if (items.length === 0) {
    return 'No locations found.';
  }
  return items
    .map((loc) => {
      const uri = loc.uri || loc.targetUri || '';
      const range = loc.range || loc.targetSelectionRange || loc.targetRange;
      const file = uri.startsWith('file://') ? fileURLToPath(uri) : uri;
      const line = (range?.start?.line ?? 0) + 1;
      const col = (range?.start?.character ?? 0) + 1;
      return `${file}:${line}:${col}`;
    })
    .join('\n');
}

function formatHover(result) {
  if (!result || !result.contents) {
    return 'No hover information.';
  }
  const c = result.contents;
  if (typeof c === 'string') {
    return c;
  }
  if (Array.isArray(c)) {
    return c.map((part) => (typeof part === 'string' ? part : part.value || '')).join('\n');
  }
  return c.value || JSON.stringify(c);
}

function formatCompletions(result) {
  const items = Array.isArray(result) ? result : result?.items || [];
  if (items.length === 0) {
    return 'No completion items.';
  }
  return items
    .slice(0, 50)
    .map((item) => (item.detail ? `${item.label} — ${item.detail}` : item.label))
    .join('\n');
}

export default function oceanExtension(pi) {
  const clients = new Map();

  function getClient(cwd) {
    const rootDir = path.resolve(cwd || process.cwd());
    let client = clients.get(rootDir);
    if (!client) {
      client = new OceanLspClient({ rootDir });
      clients.set(rootDir, client);
    }
    return client;
  }

  async function shutdownAll() {
    const all = Array.from(clients.values());
    clients.clear();
    await Promise.all(all.map((c) => c.shutdown()));
  }

  pi.on('session_start', async () => {
    await registerOceanHighlight();
  });

  pi.on('session_shutdown', async () => {
    await shutdownAll();
  });

  pi.registerTool({
    name: 'ocean_lsp',
    label: 'Ocean LSP',
    description:
      'Query the Ocean language server (ocean check --lsp) for diagnostics, hover types, definitions, references, or completions on .oc files.',
    parameters: {
      type: 'object',
      properties: {
        action: {
          type: 'string',
          enum: ['diagnostics', 'hover', 'definition', 'references', 'completion'],
          description: 'LSP request type to execute',
        },
        file: {
          type: 'string',
          description: 'Path to the .oc file (absolute or relative to the working directory)',
        },
        line: {
          type: 'integer',
          minimum: 1,
          description: '1-based line number (required for hover, definition, references, completion)',
        },
        character: {
          type: 'integer',
          minimum: 1,
          description: '1-based column number (required for hover, definition, references, completion)',
        },
      },
      required: ['action', 'file'],
      additionalProperties: false,
    },
    async execute(_toolCallId, params, _signal, _onUpdate, ctx) {
      const cwd = ctx?.cwd || process.cwd();
      const filePath = path.isAbsolute(params.file) ? params.file : path.resolve(cwd, params.file);
      const client = getClient(path.dirname(filePath));

      if (params.action === 'diagnostics') {
        const diags = await client.diagnostics(filePath);
        return {
          content: [{ type: 'text', text: formatDiagnostics(filePath, diags) }],
          details: { diagnostics: diags },
        };
      }

      if (typeof params.line !== 'number' || typeof params.character !== 'number') {
        throw new Error(`'line' and 'character' (1-based) are required for action '${params.action}'`);
      }

      const line0 = Math.max(0, params.line - 1);
      const char0 = Math.max(0, params.character - 1);

      if (params.action === 'hover') {
        const res = await client.hover(filePath, line0, char0);
        return { content: [{ type: 'text', text: formatHover(res) }], details: { result: res } };
      }
      if (params.action === 'definition') {
        const res = await client.definition(filePath, line0, char0);
        return { content: [{ type: 'text', text: formatLocations(res) }], details: { result: res } };
      }
      if (params.action === 'references') {
        const res = await client.references(filePath, line0, char0, true);
        return { content: [{ type: 'text', text: formatLocations(res) }], details: { result: res } };
      }
      if (params.action === 'completion') {
        const res = await client.completion(filePath, line0, char0);
        return { content: [{ type: 'text', text: formatCompletions(res) }], details: { result: res } };
      }
      throw new Error(`Unsupported ocean_lsp action: ${params.action}`);
    },
  });

  pi.registerCommand('ocean-lsp', {
    description: 'Manage or query Ocean LSP (ocean check --lsp): status | restart | check <file>',
    async handler(args, ctx) {
      const trimmed = (args || '').trim();
      const [sub, ...rest] = trimmed.split(/\s+/).filter(Boolean);
      const notify = (text, level = 'info') => {
        if (ctx?.ui?.notify) {
          ctx.ui.notify(text, level);
        }
        return text;
      };

      if (!sub || sub === 'status') {
        return notify(`Ocean LSP active workspaces: ${clients.size}`);
      }
      if (sub === 'restart') {
        await shutdownAll();
        return notify('Ocean LSP clients restarted.');
      }
      if (sub === 'check') {
        const target = rest.join(' ');
        if (!target) {
          return notify('Usage: /ocean-lsp check <file.oc>', 'warning');
        }
        const cwd = ctx?.cwd || process.cwd();
        const filePath = path.isAbsolute(target) ? target : path.resolve(cwd, target);
        const client = getClient(path.dirname(filePath));
        const diags = await client.diagnostics(filePath);
        return notify(formatDiagnostics(filePath, diags), diags.length > 0 ? 'warning' : 'info');
      }
      return notify(`Unknown subcommand '${sub}'. Use status, restart, or check <file>.`, 'warning');
    },
  });
}
