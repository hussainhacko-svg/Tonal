# Tonal: rules

These apply to every change. To make an exception, get the owner's agreement and update this file first.

## Working together

- Ask before adding a permission, a dependency outside AndroidX, or a feature outside version 1.
- Finish one widget before starting the next.
- Report what was tested and on which device. Never claim something works on a phone or launcher where it was not run.
- Commit, push or publish only when the owner asks. Never commit signing keys or secrets.

## Design

- App screens take all colors from Material 3 color roles, paired correctly (`onPrimary` on `primary`). Widgets take them from `WidgetStyle`. No hardcoded colors.
- Every widget that can be styled supports the whole shared style. Add new style options to the shared system, not to one widget.
- Text contrast is at least 4.5:1, or 3:1 for large text and icons, against the widget's own background. When the background is transparent enough for the wallpaper to affect this, tell the user.
- Use the system widget corner radius unless the user chooses other corners.
- Adapt to the size the launcher reports. Nothing may be clipped at the smallest supported size.
- Touch targets are at least 48x48 dp.

## Widget behavior

- Never wake the app to move a clock forward.
- No exact alarms or permanent foreground services.
- Never do network or slow work while drawing a widget.
- Stop background work when no placed widget needs it.
- Every widget handles loading, missing data and errors. Never show a blank widget or a technical error.
- Each placed widget keeps its own options.

## Weather

- Refresh a place at most every 30 minutes, share the result between widgets, and wait longer after errors.
- If a refresh fails, keep the last good data and show its age. Offer manual refresh.
- Credit Open-Meteo in the app, with a link and its CC BY 4.0 license.
- The free service is for non-commercial use only, under 10,000 calls a day, 5,000 an hour and 600 a minute (checked 2026-12-22). Review this choice before adding any income, or if usage could approach a limit.
- Keep the provider behind an interface so it can be replaced.

## Privacy

- No ads, analytics, tracking or accounts.
- Use the network only for weather and city search.
- Ask for approximate location only when the user chooses it, and explain why first. Never request precise or background location. Round coordinates before sending them.
- Everything except automatic location still works if permission is refused.

## Open source

- Every library, font, icon and image has a GPL-3.0 compatible license, recorded in the repository.
- No Google Play Services, Firebase, closed source libraries or downloadable fonts.
- Use stable library releases, checked when added. Versions live only in `gradle/libs.versions.toml`.

## Language and accessibility

- All visible text is in string resources, in English and Arabic. A fluent speaker reviews the Arabic before release.
- Use start and end, never left and right. Do not mirror clocks.
- Format times, dates, numbers and units for the user's locale, including the 12/24-hour setting.
- Label meaningful icons for TalkBack and hide decorative ones.
- Essential information stays readable at 200% font size.

## A widget is done when

- [ ] It builds, its tests pass, and lint shows no new warnings.
- [ ] Every size was checked in light and dark, and in English and Arabic.
- [ ] It was checked with TalkBack and at 200% font size.
- [ ] Loading, missing data and error states were seen working, where they apply.
- [ ] It survives resizing, reconfiguring, removal, a reboot and an app update.
- [ ] Two copies with different options work independently.
- [ ] It has a name, description and preview in the widget picker.
- [ ] It passed on Android 12 and the latest Android.

## Before a release

- [ ] Every widget was tested on at least one real phone.
- [ ] The release notes list which launchers were tested and which were not.
- [ ] The open questions in AGENTS.md are settled.
