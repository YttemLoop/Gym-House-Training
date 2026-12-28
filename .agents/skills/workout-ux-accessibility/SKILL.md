---
name: workout-ux-accessibility
description: Design and audit accessible, low-friction workout interfaces in Jetpack Compose, including fast set logging, timers, TalkBack and responsive layouts.
---

# Workout UX and Accessibility

1. Observe the task in its real context: one hand, short attention, sweat/gloves and time pressure.
2. Make the next action obvious; keep logging faster than taking notes.
3. Show previous performance where it helps the current set.
4. Use progressive disclosure; never hide safety-critical information.
5. Provide initial, empty, loading, success, error, offline and permission-denied states.
6. Use meaningful TalkBack semantics, labels, roles and state descriptions.
7. Target at least 48dp touch areas; support 200% font scaling without clipping.
8. Check contrast for all states, including disabled and selected controls.
9. Respect reduced-motion settings; animations never block input.
10. Test compact phones, large text, landscape and expanded layouts.

Keep active exercise, set, reps, load and rest visible. Allow undo/edit. Never auto-start a set at timer zero. Do not shame users for missed sessions or rest.
