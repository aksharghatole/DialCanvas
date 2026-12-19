# DialCanvas

A free, ad-free, local-first customizable Android phone app.

## Roadmap

- [ ] v0.1 Native Kotlin/Compose dialer, T9 keypad, optional default dialer role, CI and debug APK
- [ ] v0.2 Telecom InCallService, incoming/outgoing calls, lock screen, audio routing, dual SIM, hold and emergency fallback
- [ ] v0.3 Contacts, favourites, call history, notes and callback reminders
- [ ] v0.4 Per-contact and group backgrounds, photos, gradients, GIF/video, theme previews and accessible controls
- [ ] v0.5 Local ringtone import, trimming, contact-specific sounds and vibration
- [ ] v0.6 Truecaller coexistence; opt-in dismissal of eligible post-call notifications without reading or storing caller data
- [ ] v0.7 Unanswered-call carrier voicemail, greetings and inbox where supported
- [ ] v0.8 Carrier-supported caller tunes
- [ ] v0.9 Optional automation, local backup and privacy controls
- [ ] v1.0 Physical-device reliability testing and release

## Constraints

No Truecaller data extraction, mandatory accounts, ads or backend initially. Carrier voicemail and caller tunes depend on carrier support. Floating overlays may not be dismissible by another app. Never dismiss unrelated notifications. Preserve emergency calling and system fallback. Do not recommend daily use until real-device call tests pass.

## Architecture

Kotlin, Jetpack Compose, Android Telecom, Room/DataStore as needed, GitHub Actions. Investigate carrier and Truecaller compatibility early. Test role loss, permission denial, process death, locked screen, simultaneous calls, Bluetooth and dual SIM. Keep media local and avoid logging phone numbers.

Current preview: the native keypad supports local appearance presets, vibration, copy and explicit paste of phone numbers (including non-ASCII decimal digits), and handoff to the system dialer. Save up to 20 ordinary numbers explicitly on the device; tap a saved number to restore it to the keypad, or remove it. No contact permission is needed. Native call handling and physical-device reliability testing remain incomplete.
