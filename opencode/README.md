# Ocean for OpenCode

Plugin, themes, and grammar for the [Ocean Programming Language](https://ocean-lang.dev) in [OpenCode](https://opencode.ai):

- **Ocean LSP integration** (`ocean check --lsp`) via `index.js` (`config` hook) and declarative `opencode.json`
- **Themes**: `themes/ocean.json` and `themes/ocean-abyss.json` (each supporting both dark and light modes)
- **TextMate grammar**: [`../textmate/ocean.tmLanguage.json`](../textmate/ocean.tmLanguage.json), the repository's single authoritative grammar (reference only; OpenCode currently uses internal built-in Tree-sitter parsers rather than loading external grammars dynamically — see [`ocean-foundation/tree-sitter-ocean`](https://github.com/ocean-foundation/tree-sitter-ocean) for the Tree-sitter grammar)

## Installation

### 1. Install Themes

```bash
mkdir -p ~/.config/opencode/themes
cp /path/to/ocean-lang-theme/opencode/themes/*.json ~/.config/opencode/themes/
```

Select `ocean` or `ocean-abyss` in OpenCode settings or `~/.config/opencode/cli.json`.

### 2. Enable Ocean Plugin & LSP

Copy or symlink `opencode/index.js` into `.opencode/plugin/ocean.js` (project) or `~/.config/opencode/plugin/ocean.js` (global), or configure `lsp.ocean` directly in `opencode.json` (see `opencode/opencode.json`):

```json
{
  "$schema": "https://opencode.ai/config.json",
  "lsp": {
    "ocean": {
      "command": ["ocean", "check", "--lsp"],
      "extensions": [".oc"]
    }
  }
}
```

Optional environment variables supported by `index.js`: `OCEAN_BIN` (custom `ocean` executable path) and `OCEAN_SRC` (stdlib path for development compiler checkouts).
