# Roadmap and implementation plan

This is the project plan, not a promise to implement every item. Keep the utility dependency-free, explicit, and small. Complete items only when implementation, documentation, and examples are all present. The recent single-file distribution is intentional: helpers remain package-private classes in `build.java` so projects can copy one file.

## Status and near-term priorities

1. **Configuration and everyday tasks — mostly implemented.** Finish validation and edge-case tests.
2. **Reliable dependencies and tests — in progress.** Improve dependency workflows and test source-set behavior.
3. **Incremental builds — planned.** Implement only after a reliable clean-build path and tests exist.
4. **Modules, distributions, CI — later.** Add only for concrete example use cases.

## 1. Project fundamentals and configuration

- [x] Keep the build utility in one directly executable `build.java` file.
- [x] Read optional `build.properties`; preserve useful defaults when absent.
- [x] Configure source roots (`source.dir` / `source.dirs`), output, resources, main class, test entry point, compiler flags, classpaths, and JAR name.
- [x] Configure named profiles with `profile.NAME.*` overrides and `-Dbuild.profile=NAME` selection.
- [ ] Validate property names and values before executing tools; report unknown profiles instead of silently accepting typos.
- [ ] Expand `${NAME}` environment substitutions in path-like settings, with clear errors for unset variables.
- [ ] Add `--root DIR` so invocation location is independent of project root; resolve configuration and relative paths consistently from that root.
- [ ] Add `version` and a documented compatibility policy (currently JDK 17+).
- [ ] Add license, contribution guide, and concise design principles.

**Acceptance checks:** default configuration works from a clean checkout; a bad setting reports its property name; paths with spaces work; root override does not accidentally write outside the requested project.

## 2. CLI, build workflow, and observability

- [x] Provide `help`, `build`, `run`, `test`, `verify`, `jar`, `clean`, `sources`, `plan`, `doctor`, and `exec` tasks.
- [x] Support app/test arguments after `--`, alternate main classes, and repeatable JVM options.
- [x] Print subprocess commands using argument-safe `ProcessBuilder` invocations.
- [x] Preserve application and test-runner exit codes; handle interruption with a non-zero status.
- [x] Clear class outputs before compilation to avoid stale class files.
- [ ] Add `--quiet` and `--verbose` consistently; quiet suppresses routine messages, verbose explains selected settings and commands.
- [ ] Define and test exit statuses for configuration, compile, application, test, and interruption failures.
- [ ] Add `--dry-run` for all tasks, not just the current informational `plan` task; show exact commands without starting subprocesses.
- [ ] Add clean `verify` summaries (built, tests run/skipped, failures).
- [ ] Add optional environment overrides for subprocesses without shell evaluation.

**Acceptance checks:** subprocess arguments containing spaces/metacharacters remain individual arguments; failed apps/tests produce their original status; `--dry-run` changes no files and starts no child process.

## 3. Compiler, source roots, and resource handling

- [x] Configure compiler arguments (`javac.options`) and support profiles for debug/release settings.
- [x] Compile multiple configured source roots and recursively discover Java files.
- [x] Copy one or more configured resource roots into class output.
- [ ] Replace whitespace-only compiler option splitting with repeatable properties or a documented escaping format so option values may contain spaces.
- [ ] Support include/exclude patterns with deterministic matching and clear defaults.
- [ ] Add separate main and test resource roots.
- [ ] Add generated sources as an explicit task/output directory; never execute generators implicitly.
- [ ] Support Java modules (`module-info.java`) only after classpath and module-path behavior is well defined.
- [ ] Verify duplicate resource paths and define a deterministic conflict policy.

**Acceptance checks:** nested sources/resources are found; excluded sources are not compiled; duplicate resources fail clearly or follow a documented precedence rule; clean removes generated output.

## 4. Tests and quality checks

- [x] Provide a dependency-free test task using a configured Java runner main class.
- [x] Enable assertions and forward runner JVM options/arguments.
- [x] Make `verify` build and run configured tests when available.
- [ ] Support multiple test roots and test resources.
- [ ] Define how a project with no tests differs from a missing or invalid test configuration.
- [ ] Add optional framework integration through explicit test-runner commands/classpaths; do not bundle a framework by default.
- [ ] Add optional formatting, static analysis, and lint tasks as explicit external commands.
- [ ] Provide test summaries and useful diagnostics for compilation vs assertion failures.

**Acceptance checks:** tests compile against main output and compile dependencies; runtime tests receive runtime dependencies; test failures return non-zero; no-tests behavior is documented and deterministic.

## 5. Dependency and classpath behavior

- [x] Support local explicit classpaths and validate configured entries.
- [x] Separate `compile.classpath` from `runtime.classpath`; keep `classpath` as a compatibility shorthand.
- [ ] Add a clear dependency declaration format supporting multiple JARs and directories on Windows and Unix-like systems.
- [ ] Support annotation processor paths and processor options separately from ordinary dependencies.
- [ ] Add an optional local dependency cache and checksum-verified downloads only after offline behavior and network opt-in are specified.
- [ ] Never download dependencies or execute processors without explicit project configuration.
- [ ] Document JARs-within-JARs behavior: plain executable JARs do not automatically bundle dependencies.

**Acceptance checks:** missing local entries fail before invoking `javac`/`java`; compile-only dependencies are not accidentally on runtime classpath; offline builds make no network requests.

## 6. Incremental and interrupted builds

- [ ] Add a `--force` switch and a clean full-build fallback.
- [ ] Store build metadata atomically under `build/`; tolerate malformed or absent metadata by rebuilding.
- [ ] Fingerprint source contents, resources, compiler options, JDK/compiler identity, classpaths, and relevant settings.
- [ ] Skip compile only when the full fingerprint matches.
- [ ] Detect removed/renamed sources and resources; remove stale outputs safely.
- [ ] Recover from interrupted compilation without treating partial output as valid.
- [ ] Make timestamps an optimization only, not the sole correctness check.

**Acceptance checks:** tests cover unchanged builds, edited/deleted/renamed files, changed flags/dependencies, failed compiler runs, and interruption; `clean` always returns to a known state.

## 7. Packaging and runtime distribution

- [x] Create executable JARs with configured main class, resources, and optional custom manifest.
- [x] Configure artifact name and output path under build output.
- [ ] Add a `dist` task for a reproducible directory containing app JAR, dependency JARs, and launch scripts.
- [ ] Add an explicit classpath-aware launch task for packaged distributions.
- [ ] Make JAR timestamps/order deterministic where supported and document remaining JDK variation.
- [ ] Add optional `jlink` runtime images only as an explicitly configured task with clear platform constraints.

**Acceptance checks:** packaged output runs from a directory without relying on the source tree; manifest and resource behavior is verified; clean removes generated artifacts.

## 8. Multi-project and extensibility

- [ ] Add a tiny optional task registration API only if custom tasks become awkward in one file.
- [ ] Support multi-module projects using explicit module descriptors and dependency order; avoid implicit directory conventions.
- [ ] Cache module outputs separately and pass module dependencies via classpath/module-path as appropriate.
- [ ] Add a project initialization task for a small set of documented layouts.
- [ ] Keep the direct `java build.java` bootstrap and no-dependency path first-class.

**Acceptance checks:** a sample library/app multi-module project builds in dependency order, module failures stop dependents, and custom tasks remain ordinary readable Java code.

## 9. Portability, security, and quality

- [ ] Test Linux, macOS, and Windows with supported JDKs in CI.
- [x] Use argument lists rather than shell-concatenated commands.
- [ ] Test Unicode and whitespace paths, Windows path separators, and unusual project roots.
- [ ] Avoid recursive deletion outside configured build output; validate destructive paths.
- [ ] Keep downloads, generators, and external commands opt-in and visible.
- [ ] Add automated tests for CLI parsing, filesystem helpers, failure statuses, clean builds, and examples.
- [ ] Verify every example from a clean checkout in CI.

## 10. Documentation, examples, and release

- [x] Document current commands, configuration, profiles, classpaths, packaging, and single-file usage.
- [x] Keep focused examples for basic CLI use, resources/tests, profiles, custom output, and local JAR dependencies.
- [ ] Document every setting, option, task exit status, and platform caveat in one reference.
- [ ] Add examples for generated sources, modules, test frameworks, and distributions when those capabilities exist.
- [ ] Add troubleshooting for JDK selection, classpaths, module paths, and failed subprocesses.
- [ ] Add CI clean-checkout verification and release notes/checklist.
- [ ] Track startup/build time so added capabilities do not undermine the lightweight goal.

## Guiding constraints

- Keep build steps explicit, inspectable, and reproducible.
- Prefer standard JDK tools and ordinary Java code; no mandatory third-party dependencies.
- Make network access and code generation opt-in.
- Favor small composable additions over recreating Gradle/Maven.
- Pair each meaningful feature with a focused runnable example and clean-checkout validation.
