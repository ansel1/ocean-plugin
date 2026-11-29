# Ocean for Pi

Full [Pi](https://pi.dev) package for the [Ocean Programming Language](https://ocean-lang.dev), providing:

- **Themes**: `themes/ocean-dark.json`, `themes/ocean-abyss.json`, and `themes/ocean-light.json`
- **Ocean LSP extension** (`extensions/ocean.js`, powered by `lib/lsp-client.js` running `ocean check --lsp`):
  - `ocean_lsp` agent tool (`diagnostics`, `hover`, `definition`, `references`, `completion`)
  - `/ocean-lsp` command (`status`, `restart`, `check <file>`)
- **Syntax highlighting grammar**: `lib/ocean-hljs.js` (`highlight.js` language registration for `ocean` / `oc`); the TextMate grammar is [`../textmate/ocean.tmLanguage.json`](../textmate/ocean.tmLanguage.json), the repository's single authoritative grammar

## Installation

Install the local package directory (or git URL) with Pi:

```bash
pi install /path/to/ocean-lang-theme/pi
```

Or copy/symlink `themes/*.json` into `~/.pi/agent/themes/` and `extensions/` + `lib/` into `~/.pi/agent/extensions/`. Select `ocean-dark`, `ocean-abyss`, or `ocean-light` via `/theme` (or set `"theme": "ocean-light/ocean-abyss"` in `~/.pi/agent/settings.json` for automatic light/dark switching).

Optional environment variables:
- `OCEAN_BIN` — custom path to the `ocean` compiler binary (defaults to `ocean`)
- `OCEAN_SRC` — path to the Ocean standard library when using a development compiler checkout

## Tests

```bash
node --test pi/tests/ocean.test.mjs
```
