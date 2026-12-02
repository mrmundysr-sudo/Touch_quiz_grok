# Touch Quiz

Local-first study projects for Android (and iOS in progress). Create study banks from your material, study as flashcards or quizzes. Everything stays on device.

## Status (first-pass)

Android Compose implementation with:
- Project list (root for now)
- Study bank view
- Flashcards (tap to reveal, next/prev, Got it / Review again placeholders)
- Basic quiz (open + multi-choice, all-or-nothing scoring)
- Room local storage
- Theme consistent with Touch family (deep green)

Import workflow, folder tree, full selection LEDs, swipe/box tools, sharing, progress tracking details, and polished iOS port are partially implemented or planned next. See DELIVERY.md.

## Build

Requires JDK 17 + Android SDK 35.

```bash
./gradlew :app:assembleDebug
```

APK at `app/build/outputs/apk/debug/`.

## Privacy

No cloud upload of study content. Internet only for optional webpage import (not yet wired) or share sheet.
