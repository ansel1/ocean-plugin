import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import oceanExtension from '../extensions/ocean.js';
import { OceanLspClient } from '../lib/lsp-client.js';
import { oceanLanguage } from '../lib/ocean-hljs.js';

test('ocean-hljs defines Ocean keywords, nested comments, and raw strings', () => {
  const mockHljs = {
    COMMENT: (begin, end, opts) => ({ scope: 'comment', begin, end, ...opts }),
    C_LINE_COMMENT_MODE: { scope: 'comment', begin: '//', end: '$' },
    TITLE_MODE: { scope: 'title' },
  };
  const lang = oceanLanguage(mockHljs);
  assert.equal(lang.name, 'Ocean');
  assert.deepEqual(lang.aliases, ['oc']);
  assert.ok(lang.keywords.keyword.includes('match'));
  assert.ok(lang.keywords.keyword.includes('forward'));
  assert.ok(lang.keywords.type.includes('varint'));
  assert.ok(lang.keywords.type.includes('varuint'));
  assert.ok(lang.keywords.literal.includes('null'));
  assert.ok(lang.keywords.built_in.includes('recover'));

  const nestedComment = lang.contains.find(
    (rule) => rule.begin === '/\\*' && Array.isArray(rule.contains) && rule.contains.includes('self'),
  );
  assert.ok(nestedComment, 'nested /* */ comment rule should contain self');
});

test('OceanLspClient integrates with ocean check --lsp for diagnostics, hover, definition, and completion', async () => {
  const tmpDir = await fs.mkdtemp(path.join(os.tmpdir(), 'ocean-pi-lsp-'));
  const validFile = path.join(tmpDir, 'main.oc');
  const badFile = path.join(tmpDir, 'bad.oc');

  try {
    await fs.writeFile(
      path.join(tmpDir, 'ocean.mod'),
      'module example.com/test\n\nocean 0.1\n',
      'utf8',
    );
    await fs.writeFile(
      validFile,
      [
        'package main;',
        'import "io";',
        '',
        'func add(a int, b int) int {',
        '    return a + b;',
        '}',
        '',
        'func main() {',
        '    sum := add(2, 3);',
        '    io.Println(sum);',
        '}',
        '',
      ].join('\n'),
      'utf8',
    );

    const client = new OceanLspClient({ rootDir: tmpDir });
    try {
      const validDiags = await client.diagnostics(validFile);
      assert.equal(validDiags.length, 0, `expected no diagnostics on valid file, got ${JSON.stringify(validDiags)}`);

      // Hover over `add` on line 9 (`    sum := add(2, 3);`, 0-based line 8, char 11)
      const hover = await client.hover(validFile, 8, 11);
      assert.ok(hover && hover.contents, 'expected hover result for add()');

      // Go to definition on `add` at line 9
      const def = await client.definition(validFile, 8, 11);
      const defs = Array.isArray(def) ? def : def ? [def] : [];
      assert.ok(defs.length > 0, 'expected definition location for add()');
      assert.equal((defs[0].range || defs[0].targetSelectionRange).start.line, 3);

      // Completion after `io.` (line 10, `    io.Println`, char 7)
      const comp = await client.completion(validFile, 9, 7);
      const items = Array.isArray(comp) ? comp : comp?.items || [];
      assert.ok(items.some((item) => item.label === 'Println'), 'expected io.Println in completions');

      // Diagnostics on broken file in an isolated subdirectory
      const badDir = path.join(tmpDir, 'broken');
      await fs.mkdir(badDir, { recursive: true });
      const brokenPath = path.join(badDir, 'broken.oc');
      await fs.writeFile(
        brokenPath,
        'package main;\nfunc main() {\n    x: int = "wrong";\n}\n',
        'utf8',
      );
      const badClient = new OceanLspClient({ rootDir: badDir });
      try {
        const badDiags = await badClient.diagnostics(brokenPath);
        assert.ok(badDiags.length > 0, 'expected diagnostics on type mismatch');
      } finally {
        await badClient.shutdown();
      }
    } finally {
      await client.shutdown();
    }
  } finally {
    await fs.rm(tmpDir, { recursive: true, force: true });
  }
});

test('pi ocean extension registers ocean_lsp tool, command, and lifecycle hooks', async () => {
  const tmpDir = await fs.mkdtemp(path.join(os.tmpdir(), 'ocean-pi-ext-'));
  const file = path.join(tmpDir, 'hello.oc');
  await fs.writeFile(file, 'package main;\nfunc main() {}\n', 'utf8');

  const tools = new Map();
  const commands = new Map();
  const handlers = new Map();
  const notices = [];

  const mockPi = {
    registerTool(def) {
      tools.set(def.name, def);
    },
    registerCommand(name, def) {
      commands.set(name, def);
    },
    on(event, fn) {
      handlers.set(event, fn);
    },
  };

  try {
    oceanExtension(mockPi);
    assert.ok(tools.has('ocean_lsp'));
    assert.ok(commands.has('ocean-lsp'));
    assert.ok(handlers.has('session_start'));
    assert.ok(handlers.has('session_shutdown'));

    await handlers.get('session_start')({}, {});

    const toolRes = await tools.get('ocean_lsp').execute(
      'call-1',
      { action: 'diagnostics', file: 'hello.oc' },
      undefined,
      undefined,
      { cwd: tmpDir },
    );
    assert.match(toolRes.content[0].text, /no diagnostics/);

    const statusOut = await commands.get('ocean-lsp').handler('status', {
      cwd: tmpDir,
      ui: { notify: (msg) => notices.push(msg) },
    });
    assert.match(statusOut, /active workspaces: 1/);
  } finally {
    await handlers.get('session_shutdown')({}, {});
    await fs.rm(tmpDir, { recursive: true, force: true });
  }
});
