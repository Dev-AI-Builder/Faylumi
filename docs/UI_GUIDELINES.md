# UI & Accessibility Guidelines

- Brand colors: Teal `#55B9A7` (dark text `#252A2B`, 6.15:1 contrast), Deep Teal `#2D7A6D` (white text `#FFFFFF`, 5.10:1 contrast), Peach `#F5B8A5`, Yellow `#F4D879`, Lavender `#B8A9E8`, Cream `#F8F5EC`, Dark Bg `#151A1B`, Dark Surface `#202728`.
- Adaptive navigation: `NavigationBar` (`< 600 dp`), `NavigationRail` (`600–839 dp`), `PermanentNavigationDrawer` (`>= 840 dp`).
- Never use white text directly on `#55B9A7` (2.36:1 fails WCAG AA).
- Touch targets >= 48 dp; typography uses `sp` exclusively and scales with both Android font scaling and the in-app text size boost.
- Every primary destination supports English and Hindi (`values/` and `values-hi/`).
