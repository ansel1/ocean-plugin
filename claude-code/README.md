# Ocean for Claude Code

Plugin and theme bundle for the [Ocean Programming Language](https://ocean-lang.dev) in Claude Code, providing:

- **Ocean LSP integration** (`ocean check --lsp`) for `.oc` files via `.lsp.json`
- **Themes**: `themes/ocean-dark.json`, `themes/ocean-abyss.json`, and `themes/ocean-light.json`
- **TextMate grammar**: [`../textmate/ocean.tmLanguage.json`](../textmate/ocean.tmLanguage.json), the repository's single authoritative grammar (reference only; Claude Code's built-in CLI markdown renderer does not currently load external TextMate grammars directly)

## Installation

### Load plugin (Ocean LSP)

Run Claude Code with the plugin directory:

```bash
claude --plugin-dir /path/to/ocean-lang-theme/claude-code
```

Ensure `ocean` is installed on your `PATH` (and set `OCEAN_SRC` in your environment if using a compiler checkout).

### Install terminal themes

Copy or symlink the theme files into `~/.claude/themes/`:

```bash
mkdir -p ~/.claude/themes
cp /path/to/ocean-lang-theme/claude-code/themes/*.json ~/.claude/themes/
```

Then pick **Ocean Dark**, **Ocean Abyss**, or **Ocean Light** via `/theme` (or set `"theme": "custom:ocean-abyss"` in `~/.claude/settings.json`).
