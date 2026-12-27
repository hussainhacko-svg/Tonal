# Tonal roadmap

Saved on 27 December 2026 after the review of `0.3.0-beta.1`.

The next release work is still real-device testing and the checks in [RELEASING.md](RELEASING.md). The milestones below preserve the proposed order for future work. Version numbers are tentative. Some ideas fall outside the [current version 1 scope](AGENTS.md#version-1). Confirm those with the owner before scheduling them, along with any new permissions or dependencies outside AndroidX, as required by [RULES.md](RULES.md).

## Top five priorities

1. **My widgets** lets users find and configure every placed widget from inside Tonal.
2. **Saved styles and theme collections** let users reuse their own designs and choose coordinated sets.
3. **Countdown** shows the days until a birthday, holiday, exam or custom event.
4. **Hijri calendar** offers Hijri dates alone or alongside Gregorian dates.
5. **Clock and weather** combines the time and local conditions in one widget.

## Proposed milestones

| Version | Focus |
|---|---|
| 0.4.0 | Manage placed widgets, save named styles and copy a style between widgets. Implemented locally for beta 1. |
| 0.5.0 | Add countdowns, a world clock and Hijri calendar support. |
| 0.6.0 | Expand weather and battery information and layouts. |
| 0.7.0 | Introduce coordinated theme collections and combined widgets, starting with clock and weather. |
| 0.8.0 | Add notes, to-do lists and backup and restore. |
| 0.9.0 | Improve performance, polish layouts and test across phones and launchers. |
| 1.0.0 | Publish the first stable release once the release checks pass. |

## Widget ideas

| Priority | Widget | What users could do |
|---|---|---|
| High | Countdown | Track an event by date and see the days remaining. |
| High | World clock | Compare cities, time differences and day or night at a glance. |
| High | Notes | Keep a sticky note on the home screen with custom typography. |
| High | To-do list | Check off tasks directly from the widget. |
| Medium | Device information | See storage, memory and battery temperature. |
| Medium | Sunrise and sunset | Follow the sun's position, daylight duration and golden hour. |
| Medium | Moon phases | See the phase, illumination and next full moon. |
| Medium | Prayer times | See daily prayers and the time until the next one. |
| Medium | Daily quote | Read a selection from an offline collection. |
| Medium | Quick shortcuts | Group favorite apps into a custom launcher panel. |
| Medium | Calendar events | See upcoming appointments and schedules. |
| Later | Music player | View album art and control playback. |
| Later | Photo frame | Show one photo or rotate through an album. |

## Improvements to existing widgets

- **Clocks** — Roman numerals, minimalist faces, optional seconds where supported, custom date formats, configurable tap actions and more typography layouts.
- **Weather** — Feels-like temperature, humidity, wind speed, UV index, rain probability, air quality, temperature graphs, sunrise and sunset, and multiple saved cities.
- **Calendar** — Hijri and dual dates, week numbers, custom weekend highlighting and previous or next month controls.
- **Battery** — Temperature, remaining time where available, charging animations where supported, level-based colors and more shapes.

## Styles and collections

Keep each placed widget independent. A saved style can remain the default for new widgets while users build a library of named alternatives.

- Copy and paste styles between widgets. Share styles through files or QR codes.
- Offer radial gradients, more color stops, adjustable direction, squircles, pills, scalloped edges and expressive Material shapes.
- Allow separate dark mode colors, wallpaper-based palettes and adjustable shadows where supported.
- Generate random palettes that meet contrast requirements. Add undo and redo while editing.

| Collection | Palette |
|---|---|
| Midnight | Deep blue and muted lavender |
| Matcha | Soft green and cream |
| Mocha | Warm coffee and beige |
| Monochrome | Black, white and grayscale |
| Sakura | Pastel pink and soft purple |
| AMOLED | Pure black with vivid accents |

## App experience

- **My widgets** gives each placed copy its own entry. Favorites and search help users find widgets and styles as the collection grows.
- **Home screen simulator** previews several widgets together against a wallpaper.
- **Backup and restore** moves customization between devices.
- **What's new** explains changes after an update. Alternative app icons offer more ways to personalize Tonal.
- **Tonal Studio** lets users arrange supported elements in predefined layouts. Prototype launcher behavior before committing to finer positioning.

## Combined widgets

Start with clock and weather. Other candidates are clock and battery, calendar and weather, date and countdown, and clock and prayer times.

Before starting a milestone, check what already exists, verify Android and launcher support, and agree on any scope changes. Keep the shared style, English and Arabic support, privacy and battery requirements for every addition.
