# Ocean for `hunk`

**Ocean Dark**, **Ocean Abyss**, and **Ocean Light** themes for [`hunk`](https://hunk.dev).

Provides both a single-file Hunk extension (`ocean.mjs`) that registers all three variants at once, and standalone config-only TOML snippets (`themes/ocean-*.toml`) for `~/.config/hunk/config.toml`.

## Installation

### Option 1: Hunk extension (recommended — installs all three variants)

Copy or symlink `ocean.mjs` into Hunk's extensions directory:

```bash
mkdir -p ~/.config/hunk/extensions
cp hunk/ocean.mjs ~/.config/hunk/extensions/ocean.mjs
```

Set the active theme at the top of `~/.config/hunk/config.toml` (before any `[...]` TOML tables):

```toml
theme = "ocean-dark"   # or "ocean-abyss", "ocean-light"
```

Or try it for a single session without installing:

```bash
hunk diff --extension hunk/ocean.mjs --theme ocean-abyss
```

### Option 2: Config-only TOML (no extension)

Append one or more files from `hunk/themes/` to `~/.config/hunk/config.toml` (or a repository's `.hunk/config.toml`) and set the top-level `theme` key at the start of the file:

```bash
mkdir -p ~/.config/hunk
cat hunk/themes/ocean-dark.toml >> ~/.config/hunk/config.toml
```

```toml
# At the top of ~/.config/hunk/config.toml (before any TOML tables):
theme = "ocean-dark"
```

### Tip: Inherit your terminal palette

If your terminal already uses [`rex/Ocean Dark`](../rex/Ocean%20Dark), [`rex/Ocean Abyss`](../rex/Ocean%20Abyss), or [`rex/Ocean Light`](../rex/Ocean%20Light) (e.g., Rex or Ghostty), you can also use Hunk's built-in `theme = "terminal"` preset to follow your terminal's live ANSI palette automatically.
