# Ocean for JetBrains IDEs

Full plugin for the [Ocean Programming Language](https://ocean-lang.dev) across all JetBrains IDEs (GoLand, IntelliJ IDEA, PyCharm, WebStorm, RustRover, CLion, Rider, DataGrip, etc.), providing:

- **Ocean language support** for `.oc` files: native lexer/syntax highlighter (supporting nested `/* */` comments, multiline raw strings, all Ocean keywords/builtins), line/block commenting, and brace matching
- **Ocean LSP integration** (`ocean check --lsp`): uses JetBrains' native LSP API (`com.intellij.modules.lsp`) when available and falls back to [LSP4IJ](https://plugins.jetbrains.com/plugin/23257-lsp4ij) (`com.redhat.devtools.lsp4ij`) on Community / older editions
- **UI themes & color schemes**: **Ocean Dark**, **Ocean Abyss**, and **Ocean Light**

## Build

### Full plugin (syntax highlighting + LSP + themes)

Requires **JDK 21** and **Gradle** (or a Gradle wrapper):

```bash
cd jetbrains
./build.sh
# or: gradle buildPlugin
```

This creates the installable plugin archive under `jetbrains/build/distributions/ocean-jetbrains-2.0.0.zip`.

### Theme-only JAR (no JDK or Gradle required)

If you only want the **Ocean Dark**, **Ocean Abyss**, and **Ocean Light** themes without language/LSP support:

```bash
./jetbrains/build.sh --theme-only
```

This creates `jetbrains/ocean-lang-theme-only.jar`.

## Install

1. Open **Settings → Plugins → ⚙️ → Install Plugin from Disk...**
2. Select `jetbrains/build/distributions/ocean-jetbrains-2.0.0.zip` (or `ocean-lang-theme-only.jar` for themes only) and restart the IDE.
3. Open **Settings → Appearance & Behavior → Appearance → Theme** and pick **Ocean Dark**, **Ocean Abyss**, or **Ocean Light**.
4. Configure the Ocean binary path, arguments (`check --lsp`), or optional `OCEAN_SRC` under **Settings → Languages & Frameworks → Ocean**.
