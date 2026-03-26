# WhatsApp Backup Chat Viewer

A native Android app for viewing exported WhatsApp chat backups, built for when someone loses their chat history and needs to browse conversations that were exported from other participants' phones.

## Features

- **Dynamic chat discovery** — Place exported chat folders under `WhatsappBackups/` on the device, and the app automatically lists them
- **WhatsApp-like chat UI** — Messages rendered in familiar chat bubbles with correct left/right alignment
- **RTL/LTR text detection** — Automatically detects text direction per message for proper rendering of Hebrew, Arabic, and mixed-language content
- **Image support** — Inline thumbnails with tap-to-view fullscreen (pinch-to-zoom)
- **Video support** — First-frame thumbnails with play button overlay; tapping opens an external video player
- **Audio/voice messages** — Displayed with appropriate icons; tapping opens an external audio player
- **Document support** — PDF, VCard, and other file types open in external apps
- **Search** — Substring search with match counter and up/down navigation arrows
- **Jump to date** — Date picker to quickly navigate to any point in the conversation
- **Floating date markers** — Shows the current date while scrolling, similar to WhatsApp

## Setup

### Folder Structure

Place exported WhatsApp chat folders on the Android device at:

```
/storage/emulated/0/WhatsappBackups/
├── PersonA/
│   ├── WhatsApp Chat with ContactName.txt
│   ├── IMG-20240101-WA0001.jpg
│   ├── VID-20240101-WA0001.mp4
│   └── ...
├── PersonB/
│   └── ...
```

Each subfolder should contain a WhatsApp chat export (the `.txt` file and associated media files).

### Permissions

The app requires **All Files Access** (`MANAGE_EXTERNAL_STORAGE`) to read the backup folders. It will prompt for this on first launch.

### Building

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

Install via:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Tech Stack

- Kotlin + Jetpack Compose
- Material3
- Coil 3 (image loading + video frame extraction)
- No database — chat files are parsed on the fly (~500ms for 30K+ messages)

## Chat Export Format

The app parses WhatsApp's standard text export format:

```
M/D/YY, HH:MM - Sender Name: Message content
```

Media references are detected via `(file attached)` suffix or `<Media omitted>` placeholder.

The viewer's identity is derived from the chat filename (`WhatsApp Chat with [Name].txt`) — that name's messages appear on the right side as "sent" messages.
