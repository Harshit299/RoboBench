# RoboBench — Interactive Engineering Learning & Virtual Lab Platform

RoboBench is an all-in-one Android engineering workbench that unifies interactive electronics and robotics education, verified engineering calculators, a touch-friendly circuit builder and simulation engine, embedded/robotics/control laboratories, and a context-aware AI engineering assistant in a single offline-first experience.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The plan incorporates all four choices you confirmed during clarification. One setup action remains on approval: provisioning **Firebase AI Logic** (no user sign-in or Firestore required) so the AI Engineering Assistant and in-lesson AI Tutor run on live Gemini models with App Check protection.

- **Confirmed — Build Scope**: Full multi-lab platform delivering working end-to-end functionality across all five core pillars (Learning Platform, Electronics & Embedded Workbench, Circuit Studio & Project Simulator, Robotics & Control Labs, and AI Assistant & Project Workspace) organized across all 20 sections.
- **Confirmed — Persistence & Sign-In**: Strictly offline-first local storage (Room SQLite + Preferences DataStore) with zero sign-in friction. All saved circuits, engineering projects, quiz scores, spaced-repetition flashcards, custom roadmaps, and calculator histories persist locally on device and export cleanly to JSON/PDF/CSV.
- **Confirmed — Visual Aesthetic**: **Oscilloscope Dark** as the signature default (deep obsidian slate surfaces, phosphor cyan primary telemetry accents, amber caution/signal highlights, crisp schematic grid textures), paired with an optional high-contrast Light Mode toggle in settings.
- **Confirmed — Navigation Architecture**: Bottom Navigation Bar with a persistent **Learning / Engineering Mode Switcher** and a structured **Lab Hub** drawer/grid on phones (adapting automatically to a side **Navigation Rail** on tablets and foldables), combined with a **mandatory persistent Back Arrow** in the header of every single navigable page.
- **Pending Confirmation on Approval — Firebase AI Logic Provisioning**: When you approve this plan, RoboBench will prompt you once to accept Firebase terms strictly for **AI Logic + App Check** so the 6-mode AI Engineering Assistant and in-lesson AI Tutor stream real responses without needing any user API key or account login.

---

## 1. Overview & Core Concept

- **What It Does**: RoboBench guides users seamlessly through the full engineering lifecycle—**Learn → Understand → Experiment → Design → Calculate → Simulate → Build → Debug → Document**—without losing context when switching between studying concepts and building real hardware projects.
- **Target Audience**: Electronics hobbyists, makers, engineering students, Arduino/ESP32/STM32/Raspberry Pi Pico developers, and robotics/control systems learners who want both interactive conceptual clarity and trustworthy engineering calculation and simulation tools on Android.
- **Key Value**: Every section is deeply cross-linked. Studying PWM in a lesson links directly into an interactive waveform visualizer, a DC motor project simulation, a timer/prescaler calculator, an Arduino/STM32 code generator, a custom circuit in Circuit Builder, and a saved entry inside the user's Project Workspace—with a consistent Back Arrow that always returns you to the exact screen and preserved state you came from.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Dual-Mode Home Dashboard & Lab Hub**:
   - Launches immediately (no login wall) into an engineering command dashboard displaying the active mode (**Learning Mode** vs. **Engineering Mode**), current roadmap & XP progress, quick resume cards for recent lessons/circuits/projects, and direct entry into the 4 bottom tabs (**Home**, **Learn**, **Labs**, **AI**) plus the full **Lab Hub** catalog of all 20 sections.
   - Switching between Learning Mode and Engineering Mode filters recommended quick actions and highlights relevant labs while preserving every active workspace, circuit, and calculator input in memory and local storage.
2. **Mandatory Global Back Navigation (Every Page)**:
   - Every navigable screen—from top-level sections down to nested lessons, individual calculators, component details, circuit studio, project simulator, PID tuner, and user settings—renders a consistent left-pointing **Back Arrow** (48dp minimum touch target, `"Go back"` accessibility label & tooltip) in the exact same top-left header slot alongside optional breadcrumbs for deep paths.
   - Tapping Back (or using Android system back / gesture back) pops the true chronological navigation stack while preserving scroll positions, calculator inputs, simulation state, and unsaved circuit edits. If any screen is entered without prior stack history, the Back Arrow cleanly navigates to its logical parent section or the Home Dashboard rather than becoming inactive.
3. **Interactive Learning Flow (Learn → Experiment → Quiz → Flashcards → AI Tutor)**:
   - Users browse 13 structured engineering subjects (Electrical Fundamentals through Signal Processing & Edge AI), select a course and lesson, read concise visual explanations with optional on-device **Text-to-Speech narration** (play/pause/speed), manipulate inline **Concept Visualizers** (e.g., RC charge curve, PWM duty cycle, op-amp gain), solve multi-format quizzes with hints and step-by-step explanations, save formulas to **Spaced-Repetition Flashcards**, or open the context-aware **AI Tutor** sheet right inside the lesson.
4. **Circuit Builder, Project Simulator & How It Works Flow**:
   - Users either launch a ready-made project from the categorized **Project Simulator** (Basic, Analog, Digital, Arduino, ESP32, STM32, Sensors/Actuators, Robotics) or assemble a custom circuit from scratch in **Circuit Builder** across switchable **Schematic**, **Breadboard**, and **Module** views.
   - Connecting component pins triggers real-time **Electrical Rule Checking (ERC)** warnings (missing power/GND, short circuits, logic-level mismatches, current limits). Running simulation executes mathematical DC/transient analysis or digital logic evaluation and streams live readings to virtual **Multimeter**, **Oscilloscope**, and **Logic Analyzer** instruments.
   - Tapping **How It Works** plays a step-by-step animated signal-flow walkthrough (highlighting active wires, distinguishing conventional current vs. electron flow) and lets users toggle **"What Happens If Removed?"** fault experiments (e.g., disconnecting ground or removing an LED resistor).
5. **Embedded, Robotics, Control & Workspace Flow**:
   - Engineers inspect real pinouts (Arduino Uno/Mega, ESP32 DevKit, STM32 Blue Pill, Raspberry Pi Pico) with peripheral search filters, animate UART/I2C/SPI/CAN protocol frames, plot multi-channel CSV sensor telemetry, solve 2-link/3-link robot arm kinematics & A\*/Dijkstra/RRT path planning on an editable 2D obstacle grid, tune live **PID controllers** with step-response metrics, generate microcontroller code in **Programming Studio**, and save all artifacts together inside **Project Workspace** with JSON/PDF export.

### Visual Identity & Theme

- **Aesthetic Direction**: **Oscilloscope Dark** — precision laboratory instrumentation aesthetic inspired by modern benchtop oscilloscopes, logic analyzers, and CAD tools. Crisp 1dp hairline borders, subtle oscilloscope graticule grids on interactive canvases, high-legibility numeric readouts, and zero generic decorative gradients.
- **Color Palette & Semantic Tokens**:
  - *Dark Theme (Default)*:
    - Background / Bench Canvas: Deep Obsidian Slate (`#0B1017`)
    - Surface / Elevated Instrument Panels: Carbon Slate (`#121A24` / `#182230`)
    - Primary Accent (Live Signals / Active Focus): Phosphor Cyan (`#22D3EE`)
    - Secondary Accent (Telemetry / Caution / Analog Wave): Bench Amber (`#F59E0B`)
    - Tertiary Accent (Verified / Logic HIGH / Nominal): Signal Emerald (`#10B981`)
    - Error / Fault / Short-Circuit Alert: Probe Crimson (`#F43F5E`)
    - Primary Text / Secondary Metadata: Crisp Ice (`#F1F5F9`) / Cool Steel (`#94A3B8`)
  - *Optional Light Theme (Daylight Schematic Mode)*:
    - Drafting Paper Surface (`#F8FAFC`), crisp Slate Ink (`#0F172A`), Deep Oscilloscope Teal (`#0891B2`), and Warm Copper Amber (`#D97706`) with WCAG AA+ contrast across all charts and controls.
- **Typography & Hierarchy** (Bundled locally as static `.ttf` fonts):
  - *Display & Section Headers*: **Space Grotesk** (geometric engineering precision, tight tracking for headers and metric callouts).
  - *Body & Explanations*: **Inter** (clean readability at all Android font scales).
  - *Telemetry, Equations, Pin Labels & Code*: **JetBrains Mono** (tabular numerals so live oscilloscope, voltage, RPM, and PID numbers never jitter while updating).
- **Component Styling & Adaptive Layout**:
  - Material 3 components customized with crisp 8dp/12dp technical corners, tonal surface layering, and purpose-built workspaces: learning screens prioritize visual diagrams and scannable cards; Circuit Builder and Robotics Lab maximize canvas area with collapsible inspector sheets; calculators prioritize input sliders/fields, live formula substitution, and SI unit selectors.
  - Responsive layout using Window Size Classes: `NavigationBar` with edge-to-edge system bar insets on phones; `NavigationRail` and two-pane list-detail layouts (e.g., component list + inspector, course outline + lesson) on tablets and foldables.
- **Interactive Feedback & Motion**:
  - Smooth spring transitions (`< 300ms`) for mode switching, panel reveals, and step-by-step walkthrough highlights; ripple feedback on every tappable control; clear loading shimmer/streaming states for AI responses; explicit empty states with quick-start templates for custom circuits and projects; non-blocking snackbars for saves, copies, and exports.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Offline-First Room + DataStore Persistence**
  - *Chosen Approach*: Store all user projects, custom circuits (serialized netlists & coordinates), lesson completion, quiz attempts, XP/streaks, spaced-repetition flashcards, custom roadmaps, and calculator presets in local **Room SQLite** with **Preferences DataStore** for theme, mode, TTS speed, and UI preferences.
  - *Why*: Matches your requirement for instant offline usability with zero sign-in friction while keeping full relational querying and reactive `Flow` updates across screens.
  - *Alternatives Considered*: Firebase Firestore + Google Sign-In (requires account creation and network connectivity for cloud sync; deferred per your preference).

- **Decision 2: Live AI Engineering Assistant & Tutor via Firebase AI Logic**
  - *Chosen Approach*: Power the 6-mode AI Engineering Assistant (Learning, Circuit, Embedded, Robotics, Code Debugger, Project) and inline Lesson Tutor via **Firebase AI Logic** (`Firebase.ai`) using `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic split-timeout failover (`25s` → `35s`) to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`), protected by App Check with streaming responses and context injection.
  - *Why*: Delivers genuine, low-latency, context-aware engineering assistance with zero API keys embedded in the app and zero user login required. All errors (e.g., offline network state) surface transparently with retry controls rather than fake hardcoded answers.
  - *Alternatives Considered*: Direct REST API keys (insecure on client devices and requires manual key entry) or offline mock replies (violates real engineering utility).

- **Decision 3: Honest Separation of Simulation Fidelity (No Fake Simulations)**
  - *Chosen Approach*: Build real, unit-tested Kotlin mathematical and electrical engines:
    1. **DC Operating Point & Transient Circuit Solver** (Modified Nodal Analysis linear solver for resistive, voltage-divider, RC/RL/RLC transient, diode threshold, BJT/MOSFET switching, and op-amp gain models) + **Digital Logic Gate/Sequential Evaluator** + **ERC Electrical Validator**.
    2. **Control & Robotics Physics Engines** (RK4/Euler discrete-time PID & 1st/2nd-order plant integrator, analytical 2-link/3-link FK/IK & Jacobian solver, grid-based A\*/Dijkstra/RRT path planners, differential-drive kinematics).
    3. **Explicit Fidelity Badges** on every simulator screen clearly distinguishing *Mathematical Simulation*, *Educational Behavioral Model* (for MCU firmware projects like Arduino/ESP32/STM32 where full cycle-accurate silicon emulation is outside mobile scope), and *Animated Visual Explanation* (How It Works & Module Explorer).
  - *Why*: Ensures technical integrity—every plotted curve, voltage, current, rise time, and angle comes from real engineering equations rather than canned animations.

- **Decision 4: Unified State-Preserving Navigation Stack with Persistent Back Arrow**
  - *Chosen Approach*: Use type-safe Jetpack Navigation Compose with a shared top-level `NavigationScaffold` that enforces a consistent Back Arrow header across all 20 sections and every nested destination, paired with a `ScreenStateRegistry` in the app's root ViewModel layer to retain calculator inputs, active circuit canvases, simulation sliders, and scroll states across back/forward navigation and mode switches.
  - *Why*: Guarantees the mandatory Back Arrow contract across the entire app without accidental state loss or forced redirects to Home.

- **Decision 5: Zero-Permission File Export/Import (Play Policy Compliant)**
  - *Chosen Approach*: Use Android Storage Access Framework (`OpenDocument` / `CreateDocument`) for importing/exporting CSV files in the Sensor Data Playground and exporting JSON/PDF deliverables from Project Workspace and Circuit Builder.
  - *Why*: Requires zero broad storage permissions, complies strictly with Google Play policies, and works reliably on Android 14–16+.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### System Architecture & Component Hierarchy

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                         ROBOBENCH ANDROID APP (MVVM)                         │
│  ┌────────────────────────────────────────────────────────────────────────┐  │
│  │  Adaptive Shell: Edge-to-Edge Scaffold + Mode Switcher + Global TopBar │  │
│  │  [Persistent Back Arrow on Every Screen] + BottomBar / NavigationRail  │  │
│  └───────────────────────────────────┬────────────────────────────────────┘  │
│                                      │ Type-Safe NavHost + State Registry    │
│      ┌───────────────────────────────┼───────────────────────────────┐       │
│      ▼                               ▼                               ▼       │
│  ┌──────────────────────┐   ┌──────────────────────┐   ┌──────────────────┐  │
│  │  LEARNING PILLAR     │   │  LABS & SIMULATORS   │   │  AI & WORKSPACE  │  │
│  │  • Home Dashboard    │   │  • Electronics Lab   │   │  • AI Assistant  │  │
│  │  • Course Library    │   │    (4 Calc Suites)   │   │    (6 Modes +    │  │
│  │  • Interactive       │   │  • Circuit Builder   │   │     Lesson Tutor)│  │
│  │    Lessons + TTS     │   │    & Studio (ERC)    │   │  • Project       │  │
│  │  • Concept Visuals   │   │  • Project Simulator │   │    Workspace     │  │
│  │  • Quizzes & SM-2    │   │  • How It Works &    │   │    (JSON/PDF)    │  │
│  │    Flashcards        │   │    Fault Demos       │   │  • Programming   │  │
│  │  • Learning Roadmaps │   │  • Module Explorer   │   │    Studio        │  │
│  │  • Progress & XP     │   │  • Component Library │   │  • PCB Design    │  │
│  │                      │   │    & Compat Checker  │   │    Lab           │  │
│  │                      │   │  • Embedded Lab      │   │                  │  │
│  │                      │   │    (Pinouts/Proto)   │   │                  │  │
│  │                      │   │  • Sensors/Actuators │   │                  │  │
│  │                      │   │    & CSV Playground  │   │                  │  │
│  │                      │   │  • Robotics Lab      │   │                  │  │
│  │                      │   │    (FK/IK/A*/RRT)    │   │                  │  │
│  │                      │   │  • Control Lab (PID) │   │                  │  │
│  └──────────┬───────────┘   └──────────┬───────────┘   └────────┬─────────┘  │
│             │                          │                        │            │
│             ▼                          ▼                        ▼            │
│  ┌────────────────────────────────────────────────────────────────────────┐  │
│  │               DOMAIN & COMPUTATION ENGINES (Pure Kotlin)               │  │
│  │  • EngineeringCalculators (SI Units + Step-by-Step Formula Engine)     │  │
│  │  • CircuitEngine (MNA DC/Transient Solver + Digital Logic + ERC)       │  │
│  │  • RoboticsEngine (2D/3D FK/IK, DH Matrices, Jacobian, A*/Dijkstra/RRT)│  │
│  │  • ControlEngine (PID RK4 Integrator, Step Metrics, Bode, Kalman)      │  │
│  │  • ProtocolEngine (UART/I2C/SPI/CAN Bit-Level Timing Generator)        │  │
│  │  • CompatibilityEngine (Voltage/Current/Bus Constraint Verifier)       │  │
│  └──────────────────┬───────────────────────────────────┬─────────────────┘  │
│                     │                                   │                    │
│                     ▼                                   ▼                    │
│  ┌────────────────────────────────────┐  ┌────────────────────────────────┐  │
│  │     LOCAL PERSISTENCE LAYER        │  │     CLOUD AI SERVICE LAYER     │  │
│  │  • Room SQLite (Projects, Circuits,│  │  • Firebase AI Logic           │  │
│  │    Progress, Quizzes, Flashcards,  │  │    Primary: gemini-4-hydrogen  │  │
│  │    Roadmaps, Code Snippets)        │  │    Fallback: gemini-3.5-flash- │  │
│  │  • Preferences DataStore (Theme,   │  │    lite (Split Timeout)        │  │
│  │    Active Mode, TTS Speed)         │  │  • Firebase App Check          │  │
│  │  • SAF Document Export/Import      │  │    (Debug + Release Attest.)   │  │
│  └────────────────────────────────────┘  └────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State Strategy

- **Static Curated Engineering Catalogs (In-App Structured Repositories)**:
  - **Courses & Lessons**: 13 subjects with structured difficulty levels, prerequisites, learning objectives, equations, interactive visualizer bindings, quiz banks (multiple choice, true/false, numerical, fault-detection, waveform, code debugging), and deep links to calculators/simulators.
  - **Component & Module Knowledge Base**: Verified specs, pin tables, electrical limits, working principles, internal animation configs, common mistakes, and official datasheet references for passives, semiconductors, 555/op-amps, sensors (HC-SR04, MPU6050, IR, LDR, DHT11/22, LM35, Rotary Encoder), actuators (DC, Servo, Stepper, Relay, Buzzer), motor drivers (L298N, L293D, TB6612FNG, A4988, DRV8825), and 5 MCU boards (Arduino Uno, Mega, ESP32 DevKit, STM32 Blue Pill, Raspberry Pi Pico).
  - **Prebuilt Project Library & How-It-Works Scripts**: Categorized simulation templates with netlists, editable parameters, step-by-step signal-flow frames, fault-injection toggles, and code templates.
- **Persistent Room Database Entities (Offline-First User Data)**:
  - `ProjectEntity`: Title, description, objectives, BOM JSON, estimated cost, pin map JSON, linked circuit ID, saved code snippets, calculation logs, notes, task checklist, milestones, version counter, timestamps.
  - `SavedCircuitEntity`: Name, active view mode (Schematic/Breadboard/Module), serialized nodes/components/wires/properties, last validation summary, updated timestamp.
  - `LessonProgressEntity`: Lesson ID, subject ID, completion status, best quiz score, time spent, last visited timestamp.
  - `FlashcardEntity`: Deck category, front/back content, formula tag, SM-2 ease factor, interval days, repetition count, next review due date.
  - `RoadmapEntity`: Goal title, ordered milestone items referencing lessons/calculators/projects, completion progress.
  - `UserStatsEntity`: Total XP, active study streak (non-punitive), daily goal minutes, unlocked achievements, weekly activity minutes.
- **Transient UI & State Preservation Registry**:
  - `AppSessionState` (`StateFlow`): Holds active mode (`LEARNING` / `ENGINEERING`), theme posture (`DARK` / `LIGHT`), calculator input snapshots keyed by calculator ID, active simulation playback states, and current AI context payload (so opening AI Assistant from a lesson, circuit, or code editor automatically attaches context).

### Interactive Component & State Mapping

- **Global Header & Navigation**: Every screen receives `onNavigateBack`, `canNavigateBack`, and `breadcrumbPath`. Clicking Back executes `navController.popBackStack()` if history exists, or routes to the screen's declared parent route / Home Dashboard as fallback.
- **Calculators (Electronics, Circuit Analysis, Analog, Digital, Embedded, Sensors)**: User edits input field or unit dropdown → ViewModel validates bounds (preventing divide-by-zero, negative resistance, NaN) → pure Kotlin engine returns typed `CalculationResult` containing SI value, formatted display value, exact formula, step-by-step substitution text, and optional visual waveform/graph points → state persists in session registry and can be pinned to any Project Workspace.
- **Circuit Builder & Virtual Workbench**: User taps component palette to add onto grid → drag gestures update canvas coordinates with snap-to-grid → tapping pin A then pin B creates a typed wire → tapping a component opens the bottom-sheet Properties Inspector → tapping **Validate** runs the ERC checker highlighting faulty nodes/wires → tapping **Simulate** runs the MNA DC/transient or logic evaluator and feeds virtual Multimeter/Oscilloscope readouts → tapping **Save** writes `SavedCircuitEntity` to Room.
- **Project Simulator & How It Works**: User adjusts project parameter sliders (e.g., supply voltage, ambient lux, ultrasonic object distance, PWM duty cycle) → simulation loop recalculates live outputs at 30–60fps → in **How It Works**, step scrubber highlights active components/wires and animates signal packets; toggling **Remove Component Fault** injects an open/short condition into the circuit model and updates warnings & live explanation immediately.
- **Robotics & Control Simulators**:
  - *Arm Kinematics*: Joint angle sliders or target `(x, y)` drag update FK/IK solver → live Canvas renders links, coordinate frames, Jacobian manipulability ellipse, and singularity warning.
  - *Mobile Path Planning*: Tap grid cells to draw/erase obstacles, place start/goal, pick A\*/Dijkstra/RRT → coroutine step loop animates explored frontier, final path, and LiDAR rays with play/pause/reset.
  - *PID Simulator*: Moving $K_p, K_i, K_d$ sliders or switching plant model immediately recomputes the discrete-time step response curve (Setpoint, Output, Error, Control Effort) and updates Rise Time, Overshoot, Settling Time, and Steady-State Error metrics.
- **AI Engineering Assistant & Lesson Tutor**: User selects one of 6 modes (or opens Tutor inside a lesson) and submits a question → ViewModel builds a grounded prompt with active lesson/circuit/project metadata → calls `Firebase.ai` streaming API via `runWithFallback` (`gemini-4-hydrogen` → `gemini-3.5-flash-lite`) → streams Markdown/code chunks directly into chat bubbles, with explicit error banner & retry button on offline or timeout failures.

### Key Sequences & Integrations

- **App Startup & App Check**: `MainActivity.onCreate()` calls `configureAppCheck(this, intent)` synchronously before Compose `setContent` and ViewModel creation, initializing Room database and Preferences DataStore lazily off the main thread.
- **Narration Engine**: Android native `TextToSpeech` wrapped in a lifecycle-aware controller supporting Play, Pause/Stop, and `0.75x / 1.0x / 1.25x / 1.5x` speed adjustment inside lessons.
- **Verification Plan**: Unit tests (JUnit) covering core electronics calculators, MNA circuit solver, PID step-response metrics, 2-link FK/IK math, A\* pathfinding, and compatibility checker edge cases (zero/negative/extreme inputs), plus full build verification via `compile_applet`.
