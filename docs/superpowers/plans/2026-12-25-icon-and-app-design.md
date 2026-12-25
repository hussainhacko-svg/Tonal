# Icon and app design plan

**Goal:** build icon B and the app screens the owner approved from the mockups on 2026-12-25.

**Spec:** `docs/superpowers/specs/2026-12-25-sizes-looks-identity-design.md`, "App and icon". The owner has the mockups.

**Constraints:** Material 3 color roles, except the area behind a preview, which takes its color from that widget's style. Stable AndroidX only, no new permissions, English and Arabic, readable at 200% font size.

- [x] **Icon:** `ic_launcher_foreground.xml` with four shapes inside the 66 dp safe zone, also used as the themed icon.
- [x] **Catalog:** `ui/WidgetCatalog.kt` with `WidgetKind` (widget, receiver, names, category, number of looks) and `presets(style)`: "Yours" is the saved default style, then seven named styles, each with its own look.
- [x] **Adding with a style:** `ui/AddWidget.kt`. `requestPin` passes the options in its success callback, and `WidgetAddedReceiver` writes them to the placed widget. Without a callback, the widget starts with the default style, as before. Tests: options survive the trip, and a place chosen meanwhile is kept.
- [x] **Previews:** at most two are composed at once and each is retried, because Glance can hang.
- [x] **Home:** featured analog clock, categories, two columns of live previews.
- [x] **Widget page:** preview, ready-made styles, add button.
- [x] **Setup screen:** colored header, sizes, tabs Look, Color, Text, Shape. Header beside the options when the screen is low.
- [x] **Try it:** both Android versions, light and dark, English and Arabic, 200% font size, landscape, release build.
