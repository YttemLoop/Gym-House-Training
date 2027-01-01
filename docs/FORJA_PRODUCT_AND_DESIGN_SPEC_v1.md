# FORJA — Product, UX and Visual Design Specification

- Version: 1.0
- Date: 2026-12-31
- Status: **Functional and visual baseline for the redesign; implementation not yet validated**
- Product: Gym House Training
- Product principle: **The app adapts to the person, not the person to the app.**
- Owner: Product + technical responsibility

## 0. Executive decision

FORJA is a strength-training companion, not an exercise catalogue with a timer. Its central job is to make a complete training session executable, recoverable and useful:

1. Before: decide what to do, where, with which equipment, and whether today's plan fits the user's time and state.
2. During: guide one exercise and one set at a time; make recording faster than writing in a notebook; preserve the session through interruptions.
3. After: close the record accurately, explain what happened, and make the next session better informed.

The **active workout screen is the core product surface**. It gets priority over dashboards, social, charts and decorative home content.

A compiled APK is not a release acceptance criterion by itself. A release candidate must pass the complete workout journey, persistence/recovery, accessibility and device review.

## 1. User and context of use

Primary users range from novice to experienced recreational strength trainees. The app must work:
- At home, in a residential gym, a commercial gym, hotel or temporary location.
- With dumbbells, adjustable dumbbells, bodyweight, bands, benches, machines or mixed equipment.
- With one hand, short glances, sweat, interruptions, background audio and limited attention.
- Offline, without mandatory account creation.
- For both a user following their own plan and a user faithfully recording a coach/professional plan.

Do not infer strength, ability, injury, limitations or preferred plan from age alone. Optional personal/health-related fields stay optional and local.

## 2. Information architecture

Four primary destinations only:

1. **Hoy** — next session, resume active session, plan at a glance, location/equipment context.
2. **Entrenar** — routines, session builder, exercise library and templates.
3. **Progreso** — history, exercise records, trends and training consistency.
4. **Perfil** — user preferences, locations/equipment, units, timer, accessibility, privacy/export.

The active session is a **full-screen focused mode**, not a fifth bottom-navigation destination. It hides global navigation and prevents accidental loss. Exit always offers resume, pause or finish; never silently discards.

### Global navigation rules
- Bottom navigation is visible on the four primary destinations only.
- Each destination has a meaningful title and one dominant primary action.
- No duplicate CTAs for the same task.
- No back/close button where Android system navigation already provides it, except where an explicit in-flow cancel action is required.
- Preserve scroll and draft state when changing between Entrenar subviews.
- A session in progress always has a persistent, clearly visible Resume affordance on Hoy.

## 3. Complete user journeys

### 3.1 First setup (progressive, skippable)
1. Welcome: what the app does; local/offline promise.
2. Goal: strength, muscle development, general fitness, habit, or "not sure".
3. Experience: new / some experience / experienced / not sure.
4. Availability: days usually possible and typical time range; user can mark schedule variable.
5. Training places: add a place now or skip. Default "Not configured" is explicit, never an assumed gym.
6. Equipment: configure only what is known; adjustable dumbbells support handle + plate increments + max load + one/pair. Skip if unknown.
7. Preferences and optional constraints: optional; explain why data is requested and allow "prefer not to say".
8. Summary: show what was entered, what's unknown, and how the first plan will be built.
9. Offer a starter plan only after explaining it is a proposal; preview, edit, accept or skip.

No mandatory account, age, body measurements, health disclosure or notifications permission. Profile can be edited later.

### 3.2 Before training — prepare
Hoy shows, in order:
- Date and a calm greeting.
- One clear state: "Sesión pendiente", "Sesión en curso — continuar", "Descanso / sin sesión programada", or "Plan sin configurar".
- The next session: name, focus, exercise count, estimated duration (only when estimable), and a compact exercise preview.
- Primary CTA: "Empezar sesión" or "Continuar sesión".
- Secondary choices: "Sesión corta", "Cambiar día", "Elegir otra rutina", "Descansar".
- Location selector with active location clearly named.
- Equipment readiness: available / unknown / unavailable. Do not show a false green "ready" status if inventory is incomplete.
- Optional readiness check: time available, energy/recovery and discomfort check. Never a mandatory questionnaire; never diagnose. If the user reports new pain, concerning symptoms or severe fatigue, block progression suggestions and offer stop/rest/professional assessment where appropriate.

Before starting, show a concise review sheet:
- Routine and session name.
- Location and equipment compatibility.
- Planned exercise order, sets and rep targets.
- Rest targets and any supersets/circuits.
- Known missing information and warnings.
- Start / edit / choose another / cancel.

Do not generate an elaborate dashboard that pushes the Start action below the fold.

### 3.3 During training — focused execution
The session screen has a stable hierarchy:

**Header**
- Session name + routine name.
- Elapsed time.
- Progress: completed exercises and completed sets / planned sets (only if plan defines them).
- Pause and session menu.

**Current exercise hero**
- Exercise name, movement pattern and equipment.
- Validated illustration/video or clear technique entry point.
- One-line cue; "Ver técnica" opens detailed steps, breathing, common errors and precautions.
- Current exercise position (e.g. 2 of 6).
- Planned sets/reps/rest; distinguish targets from actual values.

**Previous performance**
- Last comparable session date and result per set.
- Clearly labelled "Última vez", never visually confused with today's values.
- No comparison across non-equivalent variants without an explicit warning.

**Set logger**
- One row per set with status: warm-up, planned, completed, skipped.
- Large editable load and reps fields, units always visible.
- Minus / plus controls and direct numeric keyboard entry.
- Reasonable increment configurable per exercise/equipment; never assume a fixed 2.5 kg increment for adjustable dumbbells.
- RPE/RIR optional unless a plan explicitly requires it.
- Primary action: "Registrar serie" (or "Guardar serie"), only after the user completes it.
- After save: clear confirmation, Undo and Edit on the same record; do not create duplicate sets on rapid double tap.
- Reuse last values as editable suggestions; do not auto-mark as complete.

**Rest**
- Starts after a set is explicitly saved, according to the exercise/session setting.
- Large remaining time and state; pause, +15/+30/+60 s, skip, postpone alert, sound/vibration controls.
- Overtime state after zero; never auto-start the next set.
- Timer remains available when the user scrolls or changes exercise.
- Timer uses a monotonic time source and persisted end-time/state; survives background, Activity recreation and process restart as far as Android allows.
- Notifications are optional. Denying them must not break in-app timing.

**Exercise/session controls**
- Next/previous exercise.
- Add set, add exercise, reorder, substitute, skip, notes.
- Substitution records original exercise, replacement and reason; preserves completed work.
- Supersets/circuits are shown as linked blocks with explicit next movement; never hidden in a generic list.
- Pause/resume; interruption recovery; finish session.
- A routine snapshot and performed session are separate records. Editing a plan never rewrites history.

During the session, hide charts, onboarding, profile editing, social features and unrelated settings. Keep all essential controls reachable with one thumb and no deep navigation.

### 3.4 After training — close and learn
Finish flow:
1. Confirm finish; distinguish finish now from discard (discard is not the normal action).
2. Persist session transactionally.
3. Summary: duration, exercises completed/partial/skipped, sets completed, reps and external-load volume only when mathematically meaningful.
4. Personal records only when comparison rules and data quality support them.
5. Optional notes, perceived effort, energy and discomfort. No mandatory health diary.
6. Show what changed from plan and why (substitutions, omissions, load/reps differences).
7. Save and return to Hoy.

Afterwards:
- History contains the exact performed record, date, location and routine snapshot.
- Exercise history shows comparable sessions and clear units.
- Trends require enough observations; missing values remain missing.
- The next workout may show a suggestion with rationale, never apply a load increase automatically.
- Rest days and missed sessions have neutral language; no streak punishment or guilt.

## 4. Screen inventory and purpose

| Screen | User question | Primary action | Required content |
|---|---|---|---|
| Splash | What app is opening? | None | App mark, short transition |
| Welcome/setup | How will this help me? | Continue | Promise, privacy, skip |
| Goal/experience | What am I aiming for? | Save choice | Options, uncertainty option |
| Availability | When can I train? | Continue | Days, duration, variable schedule |
| Places/equipment | What do I have here? | Add/skip | Location, equipment, unknown states |
| Hoy | What should I do today? | Start/resume | Next session, location, preview |
| Session review | Am I ready to start this plan? | Start | Plan, equipment, warnings |
| Active session | What do I do now? | Register set | Current exercise, target, previous, logger, rest |
| Technique detail | How is this movement performed? | Return to session | Steps, breathing, errors, precautions, media |
| Exercise library | Which movement fits? | Add to routine | Search, filters, details, favourites |
| Routine list | Which plan do I use? | Open routine | Name, type, sessions, version |
| Routine editor | How do I build/edit this? | Save version | Days/sessions, exercise order, set prescriptions |
| Templates | Which starting structure fits? | Preview/use | Contents before applying |
| Session summary | What did I actually do? | Save/close | Actuals, omissions, duration, notes |
| Progress | What is changing? | Explore metric | History, comparable trends, records |
| Profile/settings | How does the app adapt? | Save setting | Personal data, units, accessibility, timer, privacy |
| Locations/equipment | What is available here? | Save inventory | Location-specific physical inventory |
| Data/privacy | How do I own my data? | Export/delete | Export, restore, delete, offline status |

Every screen requires initial, loading, empty, error, offline and permission-denied states where relevant. No decorative placeholder that implies a feature exists.

## 5. Visual identity and design system

### 5.1 Brand and logo
- Product name: **Gym House Training**.
- Product experience name: **FORJA**.
- Use the existing app icon/adaptive icon as source material only after checking its actual vector and small-size rendering. Do not use the Yttem corporate logo as the app logo; the products have separate identities.
- Logo direction: a compact, unmistakable forged-mark/anvil or abstract monogram that reads at launcher size; pair with a clean "FORJA" wordmark in app identity areas. Avoid dumbbell clip-art, flames, bodybuilding silhouettes and generic shield motifs.
- No 3D bevel, glow, metallic texture or AI-generated lettering. A flat vector symbol, strong negative space and a single deliberate cut are preferred.
- Until a new mark is drawn and reviewed, retain the current verified adaptive icon rather than shipping an unapproved substitute.

### 5.2 Colour
The existing Temple thermal metaphor is retained as a semantic layer, not a rainbow decoration. The old implementation must be audited for contrast and meaning.

| Token | Dark | Light | Meaning |
|---|---|---|---|
| Background | #0E1013 | #F3EFE6 | Main canvas |
| Surface | #181B20 | #FAF7F0 | Main content |
| Raised surface | #22262D | #EBE5D9 | Dialog/secondary plane |
| Text primary | #F2EEE6 | #181B20 | Main text |
| Text secondary | #A8AFB8 | #525862 | Supporting text |
| Border | #323741 | #D0C5B2 | Structure |
| Action / primary | #E8C468 | #755B02 | Main action |
| Work / effective | #C8813F | #9A5724 | Work classification, only with label |
| High effort | #8B5A9E | #754487 | Effort classification, only with label |
| Record / peak | #3F6FD1 | #3159A7 | Record state, only with label |
| Cooling / rest | #6C7684 | #58616D | Rest/timer |
| Error | #E5604D | #B83E31 | Error/destructive warning |

Rules:
- Never encode meaning with colour alone; include label, icon or numeric value.
- The thermal sequence is only used for explicit effort/phase context. It is not a generic progress gradient and never decorates backgrounds.
- Magenta/violet brand accents from Yttem are not automatically imported into FORJA.
- Validate text and control contrast in both themes and disabled/selected/error states before release.

### 5.3 Typography
- Primary: Archivo (already bundled/offline), fallback Android sans-serif.
- Numeric values: tabular numerals; high legibility for kg, reps, seconds and elapsed time.
- Scale: display 32/36sp; screen title 24/30sp; section 18/24sp; body 16/24sp; supporting 14/20sp; labels 12/16sp.
- Weight: 700–800 for display/important values; 600 for titles and controls; 400–500 body.
- Never shrink body text to fit. Support Android font scaling to 200% without clipping or hiding essential controls.

### 5.4 Layout, spacing and shape
- 4dp spacing base; common values 4, 8, 12, 16, 24, 32.
- Main screen horizontal padding 16dp on compact phones, 20–24dp on wider devices.
- Minimum interactive target 48×48dp; active-session controls 56–64dp where they are primary; leave separation to prevent adjacent mis-taps.
- Use a small set of surface shapes: 4dp utility controls, 12dp nested surfaces, 20dp hero surfaces, pill for chips.
- FORJA corner signature may be used on one focal surface per screen, not every card.
- Avoid nested-card overload, heavy shadows, glassmorphism and decorative gradients.
- Sticky bottom primary action only where a long form/scroll makes it useful; never cover content or Android gesture navigation.

### 5.5 Iconography
- One coherent vector family, 24dp viewBox, 2dp stroke, rounded joins/caps.
- Use familiar symbols for navigation and standard actions; bespoke mark only for brand.
- Each icon-only control has TalkBack label and visible tooltip/label where ambiguity exists.
- No emoji as functional icon. No mixing filled, outline and unrelated icon families.
- Icons communicate: home, training, progress, profile, location, equipment, timer, pause, play, add, remove, edit, skip, swap, note, finish, history, warning, help.

### 5.6 Photography and exercise media
- No stock photos as generic decoration.
- Every exercise illustration/video must depict the exact named variation, equipment and body position; show start/end positions and direction of movement.
- Use consistent neutral background, camera angle, clothing and framing; crop to keep joints and equipment visible.
- Prefer short silent looping demonstration plus step-by-step text and static key frames; include a text-only fallback.
- Media is downloaded/bundled or cached for offline use; include source/licence and review status.
- Never use an unrelated picture just to fill a card. Missing media gets a deliberate vector placeholder with "Sin imagen todavía", not misleading imagery.

### 5.7 Components
- Primary button: one per screen, verb + result ("Empezar sesión", "Registrar serie", "Guardar rutina").
- Secondary button: lower emphasis ("Ver técnica", "Editar", "Cambiar").
- Destructive: separated and confirmation required ("Eliminar rutina", "Descartar sesión").
- Numeric stepper: large minus/value/plus; keyboard direct edit; unit fixed adjacent; clamp/validate and show increment.
- Set row: set index/type, planned target, actual inputs, status and edit action; avoid horizontal overflow.
- Timer: high-contrast large digits, remaining time and explicit status; buttons Pause, +30 s, Skip, alert snooze.
- Chips: filters and short states only; selected state includes more than colour.
- Exercise tile: name, muscle/pattern, equipment, favourite, availability status; one clear selection affordance.
- Dialogs: short, task-focused, clear cancel/confirm; use bottom sheet for contextual selection where appropriate.
- Feedback: inline success/error, Undo after destructive or record action; avoid transient-only feedback for important writes.
- Form fields: labels always visible; numeric keyboard appropriate; validation next to field.

### 5.8 Motion and feedback
- Press acknowledgement immediate; transitions 120–240ms; reduced-motion mode respected.
- Animation never delays input or carries essential meaning.
- No confetti for routine logging, no fake streaks, no motivational nagging.

## 6. Functional domain model

Minimum concepts:
- UserProfile and UserPreferences.
- TrainingLocation and EquipmentItem / AdjustableDumbbellConfiguration.
- ExerciseDefinition and ExerciseVariant.
- Routine, RoutineVersion, WorkoutDay, PlannedExercise, SetPrescription.
- WorkoutSession and SessionExerciseSnapshot.
- SetRecord (planned vs actual, warm-up/effective, completed/skipped, load, unit, reps/time/distance, RPE/RIR, note).
- RestTimerState.
- ExerciseSubstitution (original, replacement, reason, user approval).
- ProgressObservation / PersonalRecord with comparison provenance.

Every record has stable ID, timestamps and explicit units. Session snapshots are immutable. Planned, suggested and performed values are distinct. Missing information is null/unknown, never silently defaulted to a false fact.

## 7. Technical architecture

- Native Android, Kotlin, Jetpack Compose, Material 3 foundations with FORJA design tokens.
- Unidirectional data flow: UI events → ViewModel → use cases/repositories → Room/DataStore.
- Room is source of truth for routines, versions, sessions, sets, locations and equipment.
- DataStore for simple preferences (units, theme, timer defaults, sound/vibration, accessibility).
- ViewModels expose immutable StateFlow; composables do not call DAOs.
- Domain logic pure Kotlin where possible; deterministic fake-clock tests for timer.
- Transactional writes for completing sets and finishing sessions; stable IDs and duplicate-submit protection.
- Offline-first. No network requirement for session execution, history or routine editing.
- Explicit Room migrations only; no destructive migration.
- Keep routine version and session snapshot immutable.
- Export/restore uses a versioned schema; deletion is testable.
- No AI-generated exercise load, diagnosis or automatic progression.

## 8. Training logic and evidence boundaries

- Exercise prescriptions depend on goal, experience, schedule, equipment, preferences and explicit restrictions; no one-size-fits-all plan.
- The 2026 ACSM position stand supports regular progressive resistance training and individualisation. It does not justify hard-coding one universal set/rep/rest prescription.
- A plan is an editable proposal. A professional-authored plan is faithfully recorded by default; alternatives require explicit authorisation.
- Progression suggestion requires valid comparable data and user confirmation. Time elapsed alone is never a reason to increase load.
- Missed sessions are rescheduled, skipped or rested; never compensated automatically with extra volume.
- Pain or concerning symptoms stop progression and prompt a neutral stop/assessment path; the app does not diagnose or prescribe rehabilitation.

## 9. Release acceptance — mandatory end-to-end gates

### Before
- Fresh install can complete or skip setup; unknown equipment stays unknown.
- User can create/select a location and see actual equipment status.
- User can preview a routine and start it without losing plan or settings.
- Routine, location and equipment snapshot are recorded.

### During
- Start a routine with at least 3 exercises and multiple sets.
- See last comparable performance and today's targets separately.
- Edit load/reps by stepper and keyboard.
- Register a completed set once; edit and undo without duplicates.
- Rest starts only after explicit set registration; pause, extend, postpone alert, skip and overtime all work.
- Switch exercises; skip/substitute/add exercise without losing completed work.
- Pause, background app, recreate Activity and kill/reopen process; recover session and timer correctly.
- Work offline.

### After
- Finish partial and complete sessions.
- Persist exact performed values and immutable plan snapshot.
- Summary shows only real metrics and distinguishes external-load volume.
- History reflects the finished session; next suggestion is explainable and not automatic.

### Visual/accessibility
- Test 360dp compact phone, tablet/expanded layout and landscape.
- Test 100%, 150% and 200% font scale.
- TalkBack all primary journeys; touch target checks; contrast all component states.
- Dark/light theme, keyboard open, edge-to-edge and system bars.
- No clipped controls, hidden CTA, overlapping hit targets or placeholder metrics.

### Quality gate
- Unit tests for domain rules.
- DAO and migration tests.
- Compose tests for every P0 journey.
- Timer fake-clock tests, process recovery tests and offline tests.
- CI build + unit + instrumented all green on the exact release commit.
- Physical-device smoke test and screenshot review before APK is called a candidate.
- Release notes include commit, version, CI run, test evidence, known issues and exact APK URL.

## 10. Redesign implementation sequence

1. **Freeze feature expansion.** Audit current screens and code against this spec; identify dead controls, placeholders and duplicate navigation.
2. **Design system pass.** Consolidate tokens, typography, icon family, controls and responsive layout; remove generic/duplicated cards.
3. **Hoy + preparation journey.** Make today's action and session review coherent, with real location/equipment state.
4. **Active workout vertical slice.** One routine with multiple exercises, multi-set logging, previous performance, timer and robust recovery.
5. **Finish + summary + history.** Persist and display actual results.
6. **Routine editor + exercise library.** Integrate templates, equipment inventory, validated media and technique detail.
7. **Profile/settings/progress.** Persist preferences and real analytics.
8. **Accessibility and physical-device validation.**
9. Only then add advanced training methods, social, wearables or cloud sync.

## 11. Research and design references

- ACSM, 2026 Position Stand, overview of reviews: https://pubmed.ncbi.nlm.nih.gov/41843416/
- ACSM 2026 summary: https://acsm.org/resistance-training-guidelines-update-2026/
- Android accessibility guidance: https://developer.android.com/guide/topics/ui/accessibility/apps
- Google Android touch targets: https://support.google.com/accessibility/android/answer/7101858
- Workout logging UX case study (previous vs actual values and explicit save): https://rayhanson.tech/projects/gymlog/
- Workout tracker design analysis (planned/previous/actual separation, session adjustment and summary): https://screensdesign.com/articles/workout-tracker-app-design-examples/

Research limitations: design case studies are illustrative, not representative user studies. Validate with real users before claiming usability.
