# LifeCanvas OS Android — 30 native task screens

These are native Android task-preparation forms, not fabricated live provider results. Each screen has its own title, purpose, three domain-specific editable fields, explicit local draft save and clear, and a handoff to the relevant existing responsive web workspace. Drafts are not automatically submitted, synchronized, or transferred. Search the screen directory, navigate backward/forward, or open the connected workspace. Use only non-sensitive draft text; drafts are stored in app-private preferences, not encrypted independently. Uninstall or clear app storage to remove all local drafts. The existing server remains authoritative for authentication, access, live data, media, generation and approvals.

| # | Native screen | Workspace section |
|---|---|---|
| 1 | Today dashboard | `today` |
| 2 | AI concierge | `assistant` |
| 3 | Concerts and festivals | `events` |
| 4 | Sports fixtures | `events` |
| 5 | Movie discovery | `events` |
| 6 | TV shows | `events` |
| 7 | Music discovery | `events` |
| 8 | Artist discovery | `events` |
| 9 | Restaurant finder | `dining` |
| 10 | Cafe finder | `dining` |
| 11 | Dietary preferences | `dining` |
| 12 | Budget planner | `planner` |
| 13 | Saved plans | `planner` |
| 14 | Travel explorer | `travel` |
| 15 | Trip itinerary | `travel` |
| 16 | Weather planning | `today` |
| 17 | Books | `culture` |
| 18 | Art and museums | `culture` |
| 19 | Movement and wellness | `culture` |
| 20 | Interest circles | `circles` |
| 21 | Meetup planner | `circles` |
| 22 | Video rooms | `circles` |
| 23 | Creator studio | `studio` |
| 24 | Publishing drafts | `studio` |
| 25 | Multi-agent workflows | `orchestra` |
| 26 | Deep research | `orchestra` |
| 27 | Action approvals | `actions` |
| 28 | Memory preferences | `memory` |
| 29 | Provider connections | `connections` |
| 30 | Developer console | `developer` |

## Build
JDK 17, Gradle 8.9, Android SDK 35: `gradle -p android :app:assembleDebug`. Install using `adb install -r android/app/build/outputs/apk/debug/app-debug.apk`. Open **Screens** in the toolbar. Connect to your own trusted HTTPS workspace. Debug emulators may use `http://10.0.2.2:8000`. Start the existing backend using `uvicorn app.main:app --port 8000` after installing repository requirements; create or sign in to your account in the web workspace. If a section is not visible because sign-in or rendering is pending, navigate manually after login.

## Emulator gallery
The instrumented test asserts unique titles and opens all 30 native screens before capturing actual Android screenshots. CI uploads captures and the debug APK; files in the screenshot directory only represent actual emulator output if the workflow succeeds. Native form screenshots demonstrate the preparation UI, not end-to-end server functionality. No live device validation or release signing is implied.
