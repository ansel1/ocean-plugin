# Ocean for `revdiff`

**Ocean Dark**, **Ocean Abyss**, and **Ocean Light** themes for [`revdiff`](https://revdiff.com).

> **Note on syntax highlighting:** `revdiff` uses Go's Chroma library with built-in style names (`chroma-style`) rather than `.tmTheme` files. These themes pair the Ocean UI/diff palette with `catppuccin-macchiato` (dark/abyss) and `catppuccin-latte` (light). You can swap `chroma-style` to any other built-in Chroma style (such as `nord`, `github-dark`, or `github`) if you prefer.

## Installation

Install directly via `revdiff`:

```bash
revdiff --install-theme revdiff/themes/ocean-dark
revdiff --install-theme revdiff/themes/ocean-abyss
revdiff --install-theme revdiff/themes/ocean-light
```

Or copy the files manually into `~/.config/revdiff/themes/`:

```bash
mkdir -p ~/.config/revdiff/themes
cp revdiff/themes/ocean-* ~/.config/revdiff/themes/
```

## Usage

Set your default theme in `~/.config/revdiff/config`:

```ini
theme = ocean-dark
```

Or with automatic dark/light switching:

```ini
theme = auto
auto-theme-dark = ocean-dark
auto-theme-light = ocean-light
```

You can also pass `--theme ocean-abyss` on the command line or press `T` inside `revdiff` to preview and switch themes interactively.
