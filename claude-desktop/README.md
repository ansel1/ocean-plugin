# Ocean Lang Theme for Claude Desktop

A Claude Code / Claude Desktop plugin that provides:

- **Full UI surface palettes**, frosted-glass tints, animated SVG backdrops, and color schemes (**Ocean Dark**, **Ocean Abyss**, and **Ocean Light**) via `makeColors` in Claude Desktop's **Code** tab
- **Ocean LSP integration** (`ocean check --lsp`) for `.oc` files via `.lsp.json`
- **TextMate grammar**: [`../textmate/ocean.tmLanguage.json`](../textmate/ocean.tmLanguage.json), the repository's single authoritative grammar

## Installation

Add this directory to `CLAUDE_CODE_PLUGIN_DIRS` in `~/.claude/settings.json` (or load with `claude --plugin-dir /path/to/ocean-lang-theme/claude-desktop`):

```json
{
  "env": {
    "CLAUDE_CODE_PLUGIN_DIRS": "/path/to/ocean-lang-theme/claude-desktop"
  }
}
```

Then start a new local session in Claude Desktop's **Code** tab (requires Claude Code v2.1.324+ and OS transparency enabled for backdrops; ensure `ocean` is on `PATH` for LSP).

## Usage

* `/ocean-theme` — show the current setting
* `/ocean-theme dark` — apply Ocean Dark surfaces and backdrop (default)
* `/ocean-theme abyss` — apply Ocean Abyss high-contrast dark surfaces and backdrop
* `/ocean-theme light` — apply Ocean Light surfaces and backdrop
* `/ocean-theme auto` — follow Claude Desktop's light/dark appearance automatically
* `/ocean-theme off` — clear the theme

## Surface Palette Anchors

Generated at load time via Claude Code's `hooks/make-colors.js` helper:

* **Dark:** `surface-0: #081120`, `surface-1: #0c1729`, `surface-2: #101e34`, `surface-3: #14243d`, `text-primary: #e8eff9`, `text-secondary: #c2ccd6`, `text-muted: #a0aec2`
* **Abyss:** `surface-0: #050b16`, `surface-1: #0a1426`, `surface-2: #0e1b30`, `surface-3: #142540`, `text-primary: #f5f9ff`, `text-secondary: #e6eef8`, `text-muted: #b8c7dc`
* **Light:** `surface-0: #e3ebf7`, `surface-1: #edf3fc`, `surface-2: #f5f9ff`, `surface-3: #f5f9ff`, `text-primary: #182d4d`, `text-secondary: #344b6b`, `text-muted: #526680`
