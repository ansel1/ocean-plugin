# Ocean Lang Theme & Plugins

Themes, syntax grammars, and Ocean LSP (`ocean check --lsp`) plugins/extensions for the [Ocean Programming Language](https://ocean-lang.dev), originally based on the Helix themes in [`ocean-foundation/ocean-c`](https://github.com/ocean-foundation/ocean-c/tree/main/editors/helix/themes) and Russ Egan's work in [ansel1/ocean-lang-theme](https://github.com/ansel1/ocean-lang-theme).

## Full Plugins & Extensions (Themes + Ocean Grammar + `ocean check --lsp`)

| App | Directory | What's Included & Installation |
| --- | --- | --- |
| **VS Code / Antigravity** | [`vscode/`](vscode/README.md) | TextMate grammars (`.oc` & `ocean.mod`), `ocean check --lsp` client (`dist/extension.js`), and **Ocean Dark**, **Ocean Abyss**, and **Ocean Light** themes. Symlink `vscode/` into `~/.vscode/extensions/` (or `~/.antigravity/extensions/`). |
| **Zed / Gram** | [`zed/`](zed/README.md) | Tree-sitter grammar (`ocean-foundation/tree-sitter-ocean`), `ocean check --lsp` extension (`src/lib.rs`), and themes (`zed/themes/ocean.json`). Install via **Install Dev Extension** and select `zed/`. |
| **JetBrains IDEs** (GoLand, IDEA, etc.) | [`jetbrains/`](jetbrains/README.md) | Native Ocean lexer/syntax highlighter, brace matcher, commenter, `ocean check --lsp` support (native LSP + LSP4IJ), and **Ocean Dark / Abyss / Light** themes. Run `./jetbrains/build.sh` (JDK 21 + Gradle) or `./jetbrains/build.sh --theme-only` for a pure theme JAR. |
| **Helix** | [`helix/`](helix/README.md) | Highlight/indent queries (`helix/queries/ocean/`), `languages.toml` (`ocean check --lsp` + `ocean-foundation/tree-sitter-ocean`), and themes (`helix/themes/`). Run `./helix/install.sh --configure && hx --grammar fetch && hx --grammar build`. |
| **TextMate / Sublime Text / `bat`** | [`textmate/`](textmate/README.md) | The authoritative TextMate grammar (`ocean.tmLanguage.json`) shared by every plugin, `Ocean.tmbundle` (syntax, `.tmTheme` themes, comment/indent preferences), standalone `Ocean.tmLanguage` and `Ocean.sublime-syntax` (for `bat` / `git-delta`), `LSP.sublime-settings` (`ocean check --lsp`), and Codex CLI `.tmTheme` files. |
| **Claude Code** | [`claude-code/`](claude-code/README.md) | Plugin manifest (`.claude-plugin/plugin.json`), `.lsp.json` (`ocean check --lsp`), and themes (`themes/*.json`). Load with `claude --plugin-dir ./claude-code`; copy `themes/*.json` to `~/.claude/themes/`. |
| **Claude Desktop** | [`claude-desktop/`](claude-desktop/README.md) | UI surface palettes + animated SVG backdrops (`/ocean-theme dark\|abyss\|light\|auto\|off`), and `.lsp.json` (`ocean check --lsp`). Add to `CLAUDE_CODE_PLUGIN_DIRS` in `~/.claude/settings.json`. |
| **OpenCode** | [`opencode/`](opencode/README.md) | OpenCode plugin (`index.js` registering `ocean check --lsp` for `.oc`), `opencode.json`, and themes (`themes/ocean.json`, `themes/ocean-abyss.json`). |
| **OpenCode Desktop** | [`opencode-desktop/`](opencode-desktop/README.md) | Desktop GUI theme plugin (`gui.cjs` registering `ocean` and `ocean-abyss`) and OpenCode plugin (`index.js` registering `ocean check --lsp`). |
| **Pi** | [`pi/`](pi/README.md) | Pi package (`package.json`) with themes (`themes/`), `ocean_lsp` tool + `/ocean-lsp` command (`extensions/ocean.js` running `ocean check --lsp`), and `highlight.js` grammar (`lib/ocean-hljs.js`). Install via `pi install ./pi`. |

## Themes Only (Apps Without an Editor/LSP Plugin System)

| App | Files | Installation |
| --- | --- | --- |
| **Rex** (Ghostty format) | `rex/Ocean Dark`, `rex/Ocean Abyss`, `rex/Ocean Light` | Terminal emulator/multiplexer (theme-only; no language/LSP plugin API). In Rex, open **Settings → Themes → Import Theme File** (or copy to `~/.config/ghostty/themes/` for Ghostty). |
| **T3 Code** | `t3code/ocean-lang.json`, `t3code/ocean-abyss.json` | Agent GUI control plane (theme-only; no custom grammar/LSP plugin API). Copy to `~/.t3/userdata/themes/`. |
| **Slack** | [`slack/README.md`](slack/README.md) | Chat app (theme-only). Paste the theme string into **Preferences → Appearance → Custom theme → Import**. |
| **`tuicr`** | [`tuicr/`](tuicr/README.md) | Terminal code review TUI (`tuicr/themes/ocean-*.toml` + `textmate/ocean-*.tmTheme`). Copy both into `~/.config/tuicr/themes/` and set `theme = "ocean-dark"` in `~/.config/tuicr/config.toml`. |
| **`hunk`** | [`hunk/`](hunk/README.md) | Terminal diff viewer (`hunk/ocean.mjs` extension and config-only `hunk/themes/ocean-*.toml`). Copy `hunk/ocean.mjs` to `~/.config/hunk/extensions/` and set `theme = "ocean-dark"` in `~/.config/hunk/config.toml`. |
| **`revdiff`** | [`revdiff/`](revdiff/README.md) | Terminal diff review TUI (`revdiff/themes/ocean-*`). Run `revdiff --install-theme revdiff/themes/ocean-dark` (or copy to `~/.config/revdiff/themes/`) and set `theme = ocean-dark` in `~/.config/revdiff/config`. |
