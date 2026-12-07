# AGENTS.md — Fritz2 Client Architecture Rules

## Core Stack & Tooling

- **Framework**: Fritz2 `1.0-RC21` on Kotlin/JS (`js {}` IR target) + `kotlinx.coroutines` + `kotlinx.serialization`.
- **Styling**: Tailwind CSS v4 (`@import "tailwindcss";` in `src/jsMain/css/input.css`, compiled via `@tailwindcss/cli` to `src/jsMain/resources/styles.css`).
- **Node/TS Config**: Strict TypeScript (`tsconfig.json`, no `baseUrl`) in `src/config/env.ts` (Zod v4), `src/utils/cn.ts`, and `scripts/*.mjs`.
- **JDK Requirement**: Gradle runs via `scripts/gradle.mjs`, which auto-detects JDK 21+ (`JAVA_HOME`) even when JDK 8 is on `PATH`.

## Modern Fritz2 API Rules (STRICT)

- Use `render("#target") { ... }` in `src/jsMain/kotlin/Main.kt` as a thin bootstrap only.
- Use `RootStore<T>` (`storeOf(...)`), `ValidatingStore`, `lensOf(...)`, and reactive `Flow` bindings (`handledBy`, `render`, `renderEach`).
- Use `validation<T, M, Msg> { inspector -> ... }` for form/domain validation; surface errors reactively via `store.messages`.
- Use Fritz2 type-safe HTML tag DSL (`div`, `form`, `input`, `select`, `button`, `span`, `p`) and reusable helpers in `components/ui/`.
- **Forbidden**: Fritz2 0.x legacy APIs (`mountPoint`, `renderElement`, `store.syncBy`), manual DOM manipulation (`document.getElementById`, `innerHTML`), or untyped `dynamic` casts outside `config/Env.kt`.

## Project Structure & Boundaries

- `src/jsMain/kotlin/Main.kt`: thin mount entry point only.
- `src/jsMain/kotlin/config/Env.kt`: typed bridge for `__FRITZ2_APP_URL__` and `__FRITZ2_API_BASE_URL__` injected by `webpack.config.d/config.js`.
- `src/jsMain/kotlin/components/ui/`: stateless, reusable Tailwind-styled UI primitives (`uiButton`, `uiCard`, `uiBadge`, `fieldErrors`).
- `src/jsMain/kotlin/features/<name>/`: vertical feature slices (`api/`, `components/`, `schemas/`, `stores/`, `types/`).
- `src/config/env.ts` & `scripts/env.mjs`: Zod-validated runtime/build environment (`process.env.PORT > .env PORT > 5000`).

## Environment & Quality Gates

- Never hardcode ports in `package.json` or Kotlin code; `PORT=5000` is the default, overridden via `PORT=...`.
- Run `npm run type-check`, `npm run lint` (ESLint + `ktlintCheck`), `npm run format` (Prettier + `ktlintFormat`), and `npm run build` before committing.
- Follow Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`) enforced by Husky v9 + commitlint.
