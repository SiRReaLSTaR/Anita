# Local reminders — 0.4.64

Approved goal: actual on-device time-based notifications independent of Live.
- Existing Calendar remains read-only / form-draft. Preserve 0.4.63 maps and other commands.
- Pure Java ReminderCommand parses bounded explicit Turkish commands; relative minutes/hours, today/tomorrow at a clock time; list, numbered cancellation, setup, clarification; reject indirect requests and past/invalid dates. Test red/green and Live routing.
- ReminderAccess persists pending entries and stable IDs in private SharedPreferences, requests no cloud service; only claim success after exact alarm scheduled and saved. Duplicate task/time is idempotent. Require notification permission/channel and exact-alarm special access on supported Android. Setup via Activity with system buttons; user chooses permissions.
- ReminderReceiver handles explicit immutable alarm intents, boot, package updates and exact alarm permission grant; avoid repeat notification, late reminders marked; no background mic/TTS or new network. Notification title visible unlocked, private on lockscreen. List/cancel via locally routed commands.
- Wire existing floating/normal/main Live paths, guard model against false success. Native permission setup and list; no new visual system or app switch when permitted.
- Verify pure fixtures, routing source tests, previous suite, signed candidate matching 0.4.63 certificate; device test required.
