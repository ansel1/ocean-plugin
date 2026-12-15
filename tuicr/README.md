# Ocean for `tuicr`

**Ocean Dark**, **Ocean Abyss**, and **Ocean Light** themes for [`tuicr`](https://github.com/agavra/tuicr).

Each `.toml` theme defines `tuicr`'s UI and diff colors and references the matching `.tmTheme` file from [`../textmate/`](../textmate/) for syntax highlighting.

## Installation

Copy (or symlink) both the `.toml` theme files and the companion `.tmTheme` syntax files into `tuicr`'s themes directory:

```bash
mkdir -p ~/.config/tuicr/themes
cp tuicr/themes/ocean-*.toml ~/.config/tuicr/themes/
cp textmate/ocean-*.tmTheme ~/.config/tuicr/themes/
```

*(On Windows, use `%APPDATA%\tuicr\themes\` instead of `~/.config/tuicr/themes/`.)*

## Usage

Set your default theme in `~/.config/tuicr/config.toml`:

```toml
theme = "ocean-dark"   # or "ocean-abyss", "ocean-light"
```

Or pass it on the command line / switch live inside `tuicr`:

```bash
tuicr --theme ocean-abyss
```

Run `:theme` inside `tuicr` to open the interactive theme picker, or `:theme ocean-dark` to switch directly.
