# Ocean for Helix

Complete Helix language bundle for the [Ocean Programming Language](https://ocean-lang.dev), including:

- **Tree-sitter grammar** configured from [`ocean-foundation/tree-sitter-ocean`](https://github.com/ocean-foundation/tree-sitter-ocean)
- **Highlight & indent queries** (`queries/ocean/highlights.scm`, `queries/ocean/indents.scm`)
- **Language & LSP config** (`languages.toml`) wired to `ocean check --lsp`
- **Themes**: `themes/ocean-dark.toml`, `themes/ocean-abyss.toml`, and `themes/ocean-light.toml`

## Installation

### Automatic install

```bash
./helix/install.sh --configure
hx --grammar fetch
hx --grammar build
hx --health ocean
```

Or run `./helix/install.sh --dry-run` first to preview target paths.

### Manual install

1. Copy `themes/*.toml` to `~/.config/helix/themes/`.
2. Copy `queries/ocean/*.scm` to `~/.config/helix/runtime/queries/ocean/`.
3. Merge `languages.toml` into `~/.config/helix/languages.toml`.
4. Run `hx --grammar fetch && hx --grammar build` and verify with `hx --health ocean`.
5. Select a theme inside Helix with `:theme ocean-dark`, `:theme ocean-abyss`, or `:theme ocean-light`.

If running a development checkout of the `ocean` compiler, uncomment `environment = { OCEAN_SRC = "/absolute/path/to/ocean-src" }` in `languages.toml`.
