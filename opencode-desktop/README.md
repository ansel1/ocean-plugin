# Ocean for OpenCode Desktop

Plugin and Desktop theme package for the [Ocean Programming Language](https://ocean-lang.dev) in OpenCode Desktop:

- **Desktop GUI themes**: `gui.cjs` (`./gui-experimental` export) registering `ocean` and `ocean-abyss` (`ocean.json`, `ocean-abyss.json`) using the `https://opencode.ai/desktop-theme.json` schema
- **Ocean LSP integration** (`ocean check --lsp`): `index.js` registers `lsp.ocean` for `.oc` files via the OpenCode plugin `config` hook
- **TextMate grammar**: [`../textmate/ocean.tmLanguage.json`](../textmate/ocean.tmLanguage.json), the repository's single authoritative grammar

## Installation

Add this directory path to the `"plugin"` array in your `opencode.json` (or copy `index.js` into `~/.config/opencode/plugin/ocean.js`), and load `gui.cjs` as your OpenCode Desktop GUI plugin (`./gui-experimental`). Ensure `ocean` is available on your `PATH` (or set `OCEAN_BIN` / `OCEAN_SRC`).
