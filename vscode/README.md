# Ocean for VS Code (and Antigravity IDE)

Full language extension and themes for the [Ocean Programming Language](https://ocean-lang.dev), providing:

- **Syntax highlighting & language configuration** for `.oc` files (`syntaxes/ocean.tmLanguage.json`, generated from [`../textmate/ocean.tmLanguage.json`](../textmate/ocean.tmLanguage.json) by `textmate/sync-grammar.py`; edit the `textmate/` copy) and `ocean.mod` files (`syntaxes/ocean-mod.tmLanguage.json`)
- **Language server support** via `ocean check --lsp` (diagnostics, hover, definitions, declarations, type definitions, references, rename, and `.` completion)
- **Color themes**: **Ocean Dark**, **Ocean Abyss**, and **Ocean Light**

## Installation

### Copy into VS Code / Antigravity extensions

The pre-bundled `dist/extension.js` is checked in, so copying or symlinking this directory works directly without running a build step:

```bash
ln -s /path/to/ocean-lang-theme/vscode ~/.vscode/extensions/ocean-lang-theme
```

For Antigravity IDE, symlink or copy into `~/.antigravity/extensions/` instead, then reload the window and select **Ocean Dark**, **Ocean Abyss**, or **Ocean Light** (`⌘K ⌘T`).

### Package as `.vsix`

```bash
cd vscode
npm install
npm run typecheck
npm run build
npx @vscode/vsce package
```

## Language Server Settings

| Setting | Default | Description |
| --- | --- | --- |
| `ocean.lsp.enabled` | `true` | Enable `ocean check --lsp` for `.oc` files |
| `ocean.lsp.path` | `"ocean"` | Path to the `ocean` compiler executable |
| `ocean.lsp.args` | `["check", "--lsp"]` | Arguments passed to start the LSP |
| `ocean.lsp.oceanSrc` | `""` | Optional `OCEAN_SRC` stdlib path for development checkouts |
| `ocean.lsp.env` | `{}` | Extra environment variables for the LSP process |

Use **Ocean: Restart Language Server** from the Command Palette after updating the compiler or settings.
