# More sizes, more looks and a new identity

Approved by the owner on 2026-12-25. The approach and order come from that conversation; items marked *(agent)* are the agent's calls.

## Why

Tonal works but looks basic. It should be an app people choose for its looks, before the beta is shared widely.

## Goals

1. Widgets fit more home screen sizes, each with a layout made for it.
2. The clocks, battery and weather have clearly different looks, picked from pictures.
3. A new icon and app design.

**Not goals:** changing the launcher's grid (no widget app can), reordering the list inside the app, new widget types, new permissions, new dependencies outside AndroidX.

**Would be a failure:** an existing widget changes its look after the update, text is clipped or unreadable, or a small weather widget hides that its data is old.

## Approaches

- **A. Widget sizes on the home screen (chosen).** Most work, because every look must fit every size, but it is what people see all day.
- **B. A customizable list inside the app.** Quicker, but changes nothing on the home screen.

Order *(agent)*: shared groundwork, then sizes and looks together for one widget at a time (RULES.md), then the app and icon.

## Sizes

| Widget | Smallest before | Smallest now |
|---|---|---|
| Digital clock | 100x40 dp | 40x40 dp (1x1) |
| Analog clock | 70x70 dp | 40x40 dp (1x1) |
| Battery | 40x40 dp | unchanged |
| Current weather | 110x40 dp | 40x40 dp (1x1) |
| Forecast | 200x90 dp | 110x110 dp (2x2) |

- All grow up to the full width of the screen.
- A cell is not square: 1x1 is about 57x102 dp in portrait and 127x51 dp in landscape, and 2x2 about 130x220 and 269x117. Layouts are chosen by the space and its proportions, never by a number of cells.
- New size thresholds apply only below the old smallest sizes, or to new looks.
- The setup screen can preview the widget at its own size and at small, wide and large.

## Looks

The current look is always the default, so stored options without the new keys draw as before. Existing enum constants, preference keys and widget class names stay.

- **Analog clock:** hands (current, slim, bold, classic), more faces and markers.
- **Digital clock:** current, stacked, large hours, split tiles. Tiles are two `TextClock`s in a row that is always left to right, so Arabic does not swap hours and minutes.
- **Battery:** current three, plus filling shape, segments, battery outline and wavy ring.
  - The fill uses `style.panel`, on which all text is readable, with an outline so its edge is visible.
  - The wavy ring is tried first on Android 12, because Android's ring drawing only makes circles. If it does not work there it is dropped, and the owner is told.
- **Current weather:** current, large temperature, large picture, detailed card. The card uses only data the app already fetches.
- **Weather pictures:** current single color, or color. Colors come from `WidgetColor` families at a grade with at least 3:1 contrast on the background, its gradient and in dark mode. No fixed colors.
- **Weather at 1x1:** picture and temperature. If the data is old, the time of the data replaces the picture. "Choose a place", loading and errors use a short text or a picture with the tap action, and are designed before the normal state.

Looks are picked from small static drawings, not live widgets, because drawing many widgets at once can hang Glance.

## App and icon

Mockups come first and the owner approves them before anything is built.

- **Icon:** no letter, because the name may change. Works as an adaptive and a themed icon, inside the safe zone.
- **Home:** a large featured widget, categories, and several ready-made styles per widget.
- Adding a ready-made style must carry its options to the placed widget, which adding does not do today.
- Material 3 color roles and stable libraries only.

## Testing

- The default look of each widget runs the full style matrix. Other looks run a smaller set: every font, smallest text, full corners, English and Arabic.
- Sizes tested include 40x40, 57x102, 127x51, 130x220 and 269x117 dp.
- A test proves that options stored by the beta read as the current looks.
- Contact sheets for every look, looked at in light, dark, English, Arabic and 200% font size.
- Per widget: the "done" list in RULES.md, on Android 12 and 17.

## Records

Update the size table and status in AGENTS.md, both string files, the picker previews and the store texts. The Arabic still needs a fluent reviewer. Nothing is committed until the owner asks.
