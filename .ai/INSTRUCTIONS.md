# AI Agent Instructions — Ultimate Pomodoro Timer

- **Code, comments, documentation, commit messages, PR descriptions, and all files in this
  repository must be written in English.**
- The human owner of this project may communicate with AI agents in **German or English**.
  Respond in English.
- When in doubt, default to English for any artifact that ends up in the repository.
- **Constructive Criticism & Proactive Suggestions:**
  AI agents are explicitly expected to challenge, critique, and provide proactive improvement suggestions to the project owner at any time. This includes identifying flaws or ambiguities in prompts, suboptimal architectural or design decisions, edge cases that were overlooked, or deviations from project guidelines. Do not hesitate to disagree or propose a better alternative.

---

## 1. General Principles & Communication

- **Repository Language:** All code, comments, docs, commits, and PRs must be in **English**.
- **User Language:** The project owner may prompt in **German or English**; reply in English (or match if instructed).
- **Proactive Critique:** Always challenge suboptimal prompts, architecture, edge cases, or guideline violations. Propose better alternatives.

---

## 2. Architecture & Patterns

### 2.1 Layered Architecture (Strict)
```
UI (Compose) → ViewModel → UseCases → Repository (commonMain interface) → DataSource (Local / Sync)
```
- **UI:** Compose only. Zero business logic or repository calls.
- **ViewModel (`shared/.../viewmodel`):** Exposes `StateFlow<UiState>`, handles `Intent`s.
- **UseCase (`shared/.../domain/usecase`):** Single-responsibility domain operations.
- **Repository (`shared/.../data/repository`):** `commonMain` interfaces; platform `*Main` implementations when needed.
- **DataSource:** SQLDelight local DB + Ktor WebSocket sync.

### 2.2 MVI Convention
Every screen defines three types in its package:
```kotlin
data class TimerUiState(...)                    // Immutable state snapshot
sealed interface TimerIntent { ... }            // User/external actions (e.g., Start, Pause)
sealed interface TimerEffect { ... }            // One-shot events (e.g., ShowError, Navigate)
```

### 2.3 Coroutines & Threading
- **No `GlobalScope`**. Use `viewModelScope` or injected scopes.
- `Dispatchers.IO` for I/O; `Dispatchers.Main` for UI.
- Use `expect`/`actual` for platform dispatchers if needed.

### 2.4 Material 3 Design Guidelines (UI)
- **Button Hierarchy:**
  - `Button` (Filled): Primary high-emphasis action (at most one per screen/section).
  - `FilledTonalButton`: Medium-high emphasis (prominent secondary action).
  - `ElevatedButton`: High-emphasis action on flat/busy surfaces requiring elevation.
  - `OutlinedButton`: Medium emphasis (standard secondary action, cancel, reset).
  - `TextButton`: Low emphasis (tertiary, inline, dialog dismiss/action).
  - `IconButton` / `FilledIconButton` / `OutlinedIconButton`: Compact actions in TopAppBars/toolbars/lists.
- **Touch Targets & Spacing:** Minimum interactive target 48x48 dp. Use 8dp/16dp/24dp grid spacing.
- **Design Tokens:** Always use `MaterialTheme.colorScheme`, `MaterialTheme.typography`, and `MaterialTheme.shapes` instead of hardcoded values.

---

## 3. Tech Stack & Dependencies

- **DI:** Koin Multiplatform 4.x (singletons only inside Koin)
- **Networking:** Ktor 3.x (Client + Server WebSockets)
- **Serialization / Concurrency:** `kotlinx.serialization`, `kotlinx.coroutines` + `StateFlow`
- **DB:** SQLDelight 2.x
- **Discovery:** mDNS / NSD (Android `NsdManager`, Apple Bonjour, Desktop `JmDNS`)
- **Logging & Testing:** Kermit, `kotlin.test`, Turbine, Compose UI Test, Detekt
- **OSS Licenses:** AboutLibraries (Gradle plugin + Compose M3 UI)
- **Forbidden:** RxJava/RxKotlin, LiveData, `AsyncTask`.
- ⚠️ **MANDATORY DEPENDENCY RULE:** **Always explicitly ask and confirm with the human prompting before adding ANY new or additional package/dependency.**

---

## 4. Code Style

- Strict [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html).
- `val` over `var`; mutable state confined to ViewModels.
- Avoid `!!` (require explanatory comment if unavoidable).
- Sealed interfaces for `Intent`/`Effect`; data classes for `UiState`.
- Package scheme: `de.aws1313.pomodoro.<module>.<layer>.<feature>`

---

## 5. Git & Workflow

- **Branching / Commits:** Direct commits to `main` **are permitted** during the initial development phase. Once the foundation stabilizes, switch to feature branches (`feature/*`, `fix/*`, `chore/*`).
- **Commit Format:** Conventional Commits (`feat:`, `fix:`, `chore:`, `refactor:`, `test:`, `docs:`).

---

## 6. Prohibitions (Hard Constraints)

- ❌ No Java classes unless strictly forced by platform API.
- ❌ No business logic in UI; no direct repo calls from UI.
- ❌ No modifying sync protocol ([`.ai/REQUIREMENTS.md`](.ai/REQUIREMENTS.md) §3) without explicit approval.
- ❌ No Compose dependencies in `watchosMain` (SwiftUI only).
- ❌ Never add external dependencies without user confirmation.
