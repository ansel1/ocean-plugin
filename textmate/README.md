# Ocean for TextMate, Sublime Text, `bat`, `git-delta`, and Codex CLI

Provides the complete Ocean TextMate bundle (`Ocean.tmbundle`), standalone `.tmLanguage` and `.sublime-syntax` grammars, `.tmTheme` color themes, and Sublime Text LSP configuration (`ocean check --lsp`).

## The authoritative grammar

`ocean.tmLanguage.json` is the single source of the Ocean TextMate grammar for every plugin in this repository. Edit only that file, then regenerate the derived copies:

```bash
python3 textmate/sync-grammar.py          # writes the copies below
python3 textmate/sync-grammar.py --check  # exits 1 if any copy is stale (for CI)
```

Derived copies (do not edit by hand):

- `Ocean.tmLanguage` and `Ocean.tmbundle/Syntaxes/Ocean.tmLanguage`: plist form for TextMate and Sublime Text
- `Ocean.sublime-syntax`: Sublime Syntax YAML form for `bat`, `git-delta`, and Sublime Text
- `../vscode/syntaxes/ocean.tmLanguage.json`: VS Code loads grammars from inside the extension directory, so it keeps a generated copy

## TextMate 2

1. Double-click `Ocean.tmbundle` (or copy/symlink it into `~/Library/Application Support/TextMate/Bundles/Ocean.tmbundle`).
2. Select **Ocean Dark**, **Ocean Abyss**, or **Ocean Light** under **View → Theme**.
3. For LSP support in TextMate 2 (using [`LSP.tmbundle`](https://github.com/f1nnix/LSP.tmbundle)), configure the Ocean language server command to `ocean check --lsp` for scope `source.ocean`.

## Sublime Text

1. Copy or symlink `Ocean.tmbundle` into Sublime Text's `Packages/` directory (`~/Library/Application Support/Sublime Text/Packages/Ocean.tmbundle`).
2. Install the [LSP](https://packagecontrol.io/packages/LSP) package from Package Control and merge `LSP.sublime-settings` into `Packages/User/LSP.sublime-settings` (or copy it if you don't already have custom LSP clients):
   ```json
   {
     "clients": {
       "ocean": {
         "enabled": true,
         "command": ["ocean", "check", "--lsp"],
         "selector": "source.ocean"
       }
     }
   }
   ```
3. Pick **Ocean Dark**, **Ocean Abyss**, or **Ocean Light** via **UI: Select Color Scheme** (compatible with `.tmTheme`).

## `bat` and `git-delta`

Copy both the Sublime syntax grammar and the themes into `bat`'s config directory and rebuild the cache:

```bash
mkdir -p "$(bat --config-dir)/syntaxes" "$(bat --config-dir)/themes"
cp textmate/Ocean.sublime-syntax "$(bat --config-dir)/syntaxes/"
cp textmate/ocean-*.tmTheme "$(bat --config-dir)/themes/"
bat cache --build
```

Then run `bat --theme=ocean-dark file.oc` (or `ocean-abyss` / `ocean-light`).

## Codex CLI

Copy or symlink `textmate/ocean-*.tmTheme` into `~/.codex/themes/` and set `theme = "ocean-dark"` (or `"ocean-abyss"` / `"ocean-light"`) under `[tui]` in `~/.codex/config.toml`, or select it via `/theme`.
