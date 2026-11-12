# Product Requirements — Ultimate Pomodoro Timer

> Single source of truth for product behavior and domain logic. Read alongside [`.ai/INSTRUCTIONS.md`](.ai/INSTRUCTIONS.md).
> Discuss and confirm changes with the project owner before implementation.

---

## 1. Overview & Platform Priorities

**Goal:** Cross-platform Pomodoro & Flowmodoro timer with real-time local P2P sync (mDNS + WebSockets).

| Priority | Platform | UI Framework | Module | Notes |
|:---:|---|---|---|---|
| 1 | Android | Compose Multiplatform | `:mobile` | Phone & tablet |
| 2 | Desktop | Compose Multiplatform | `:desktop` | macOS, Windows, Linux |
| 3 | Wear OS | Compose for Wear OS | `:wear` | Standalone watch UI |
| 4 | iOS | Compose Multiplatform | `:iosApp` | iPhone & iPad |
| 5 | watchOS | SwiftUI + KMP Bridge | `:watchosApp` | KMP logic via XCFramework; no Compose |

**Module Structure:**
- `shared/`: All business logic, timer engine, domain models, sync protocol (`commonMain`, `androidMain`, `iosMain`, `desktopMain`, `watchosMain`).
- `mobile/`, `wear/`, `desktop/`, `iosApp/`, `watchosApp/`: Platform app shells.

---

## 2. Timer Domain Logic

### 2.1 Modes (`TimerMode`)
1. **`POMODORO`:** Fixed focus countdown → short break (or long break after N sessions). Cannot extend focus once 0 is reached.
2. **`FLOWMODORO`:** Open-ended focus (counts up). Break counts down dynamically:
   $$\text{breakDuration} = \frac{\text{focusDuration}}{\text{flowmodoroBreakFactor}}$$
   *(Default factor: `5.0`, i.e., 20% of focus duration. No long break).*
3. **`HYBRID` (Pomodoro → Flowmodoro):**
   - Starts as a standard Pomodoro countdown.
   - At 0, prompts user: **"Take a break"** (Pomodoro short/long break) OR **"Keep working"**.
   - If "Keep working": seamlessly enters `OVERTIME` (counts up with no fixed end).
   - When user stops Overtime: break is dynamically computed on total focus time:
     $$\text{breakDuration} = \frac{\text{focusDurationPomodoro} + \text{elapsedOvertime}}{\text{flowmodoroBreakFactor}}$$
   - Every subsequent focus session re-starts as a fresh Pomodoro countdown.

### 2.2 Phases (`TimerPhase`)
- `FOCUS`: Active work countdown/count-up.
- `SHORT_BREAK` / `LONG_BREAK`: Pomodoro & Hybrid scheduled breaks.
- `BREAK`: Dynamic Flowmodoro/Hybrid calculated break.
- `OVERTIME`: Hybrid open-ended focus past 0.

### 2.3 State Model (`TimerState`)
- `Idle`: No active session.
- `Running(phase, remainingMs, totalMs, elapsedOvertimeMs)`: Actively ticking. For open-ended phases (`OVERTIME`), `remainingMs = -1`, `totalMs = -1`.
- `Paused(phase, remainingMs, totalMs, elapsedOvertimeMs)`: Paused mid-phase.
- `Finished(phase, completedSessionCount)`: Phase completed; awaiting auto-start or user action.

### 2.4 Default Settings (`TimerSettings`)
- Focus: 25 min | Short Break: 5 min | Long Break: 15 min | Pomodoros until Long Break: 4
- `flowmodoroBreakFactor`: `5.0f`
- `autoStartBreak`: `false` | `autoStartFocus`: `false` | Default Mode: `POMODORO`

---

## 3. Local P2P Synchronization Protocol

### 3.1 Architecture
- **Host / Client Model:** One device acts as Host (Ktor WebSocket server on a free port). Clients discover via mDNS and connect.
- **Single Source of Truth:** Host clock is authoritative. Host broadcasts `TimerStateSync` on every state change; clients send `ControlMessage` commands.
- **mDNS Service:** `_ultimatepomodoro._tcp.local.`

### 3.2 Messages (`@Serializable SyncMessage`)
- `TimerStateSync(state: TimerState, serverTimeMs: Long, sessionId: String)`: Sent Host → Clients.
- `ControlMessage(intent: TimerIntent, senderDeviceId: String)`: Sent Client → Host.

### 3.3 Discovery & Platform Handling
| Platform | Discovery Method | Platform Specifics |
|---|---|---|
| Android | `NsdManager` | Native NSD |
| iOS / macOS | `NSNetServiceBrowser` / Bonjour | Background network restricted; save state on background, resync on foreground |
| Desktop | `JmDNS` | Manual IP entry fallback required for firewalls |
| watchOS | Relay via iOS | No direct mDNS; relies on iOS companion |

### 3.4 Sync Invariants
- **Clock Drift:** Clients compute `drift = localTimeMs - serverTimeMs` on each packet to adjust displayed remaining time.
- **Connection Loss:** Client extrapolates timer locally; Host resyncs full state immediately upon reconnect.
- **Battery Optimization:** WebSocket server idles if no clients; 30s heartbeat.

---

## 4. Non-Functional & Scope Constraints

- **Offline First:** Fully functional standalone without sync partners.
- **Accuracy:** Timer drift < 500 ms / 60 min.
- **Sync Latency:** < 1 second end-to-end.
- **Out of Scope (v1):** Cloud backend/accounts, social sharing, calendar integration, cloud push notifications.
