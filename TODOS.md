# Roadmap and implementation plan

This is the project plan, not a promise to implement every item. Keep the utility dependency-free, explicit, and small. Complete items only when implementation, documentation, and examples are all present. The recent single-file distribution is intentional: helpers remain package-private classes in `build.java` so projects can copy one file.

## Scope simplification

Keep the project deliberately lightweight. The following work prevents the codebase from becoming a second build framework.

- [ ] Establish a small public baseline: build, run, test, verify, jar, clean, sources, plan, doctor, and exec.
- [ ] Add new features only when a concrete small-project or custom-task use case is documented.
- [ ] Keep the primary implementation in one directly executable `build.java`; do not add a plugin or module system for task registration.
- [ ] Avoid copied or parallel implementations of the build utility. Use a single maintained template and have examples refer to or copy it through a documented process.
- [ ] Remove or defer roadmap features that would duplicate Gradle/Maven, including implicit dependency resolution and broad framework discovery.
- [ ] Keep configuration limited to source, resource, output, test, classpath, JAR, and profile settings unless a requested use case requires more.
- [ ] Document a non-goals section: no dependency resolver, plugin ecosystem, implicit code generation, multi-project resolver, or incremental build engine unless separately designed.
- [ ] Treat incremental compilation as an optional future experiment, not a required core feature.
- [ ] Avoid adding annotation processors, module-path handling, distributions, or `jlink` support until there is a runnable example that cannot be expressed with existing features.
- [ ] Add a size and complexity check for `build.java`: review the file size and feature count before adding another subsystem.
- [ ] Prefer deleting or deferring speculative classes and options before introducing abstractions.

**Acceptance checks:** a clean checkout can build and run the basic example without third-party dependencies; adding a feature requires a short documented use case and example; `build.java` remains an inspectable single file; the README explicitly states what the project intentionally does not do.

## Status and near-term priorities

1. **Scope simplification — new.** Define the smallest useful core and defer framework-scale features.
2. **Configuration and everyday tasks — mostly implemented.** Finish validation and edge-case tests.
3. **Reliable dependencies and tests — in progress.** Improve dependency workflows and test source-set behavior.
4. **Incremental builds — defer until scope and tests are stable.** Do not implement opportunistically.
5. **Modules, distributions, CI — later, only with concrete examples.**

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
- [ ] Add an explicit non-goals and scope section to README, keeping the tool below a Gradle/Maven-style feature boundary.

**Acceptance checks:** default configuration works from a clean checkout; a bad setting reports its property name; paths with spaces work; root override does not accidentally write outside the requested project.

## 2. CLI, build workflow, and observability

- [x] Provide `help`, `build`, `run`, `test`, `verify`, `jar`, `clean`, `sources`, `plan`, `doctor`, and `exec` tasks.
- [x] Support app/test arguments after `--`, alternate main classes, and repeatable JVM options.
- [x] Print subprocess commands using argument-safe `ProcessBuilder` invocations.
- [x] Preserve application and test-runner exit codes; handle interruption with a non-zero status.
- [x] Clear class outputs before compilation to avoid stale class files.
- [ ] Prefer existing tasks and flags; reject convenience options that add another configuration model without a concrete use case.
- [ ] Add `--quiet` and `--verbose` only if baseline examples demonstrate a real need.
- [ ] Define and test exit statuses for configuration, compile, application, test, and interruption failures.
- [ ] Add `--dry-run` for all tasks, not just the current informational `plan` task; show exact commands without starting subprocesses.
- [ ] Add clean `verify` summaries (built, tests run/skipped, failures).
- [ ] Add optional environment overrides for subprocesses without shell evaluation.

**Acceptance checks:** subprocess arguments containing spaces/metacharacters remain individual arguments; failed apps/tests produce their original status; `--dry-run` changes no files and starts no child processes.

## 3. Compiler, source roots, and resource handling

- [x] Configure compiler arguments (`javac.options`) and support profiles for debug/release settings.
- [x] Compile multiple configured source roots and recursively discover Java files.
- [x] Copy one or more configured resource roots into class output.
- [ ] Replace whitespace-only compiler option splitting with repeatable properties or a documented escaping format so option values may contain spaces.
- [ ] Support include/exclude patterns only if they solve a demonstrated need; keep deterministic matching and clear defaults.
- [ ] Add separate main and test resource roots only if existing resources and test runners cannot cover a concrete example.
- [ ] Defer generated sources until explicit opt-in source generation is needed by a maintained example.
- [ ] Defer Java module support until classpath/module-path behavior is concrete and well tested.
- [ ] Verify duplicate resource paths and define a deterministic conflict policy.

**Acceptance checks:** nested sources/resources are found; excluded sources are not compiled; duplicate resources fail clearly or follow a documented precedence rule; clean removes generated output.

## 4. Tests and quality checks

- [x] Provide a dependency-free test task using a configured Java runner main class.
- [x] Enable assertions and forward runner JVM options/arguments.
- [x] Make `verify` build and run configured tests when available.
- [ ] Support multiple test roots and test resources only for a documented source-set use case.
- [ ] Define how a project with no tests differs from a missing or invalid test configuration.
- [ ] Add optional framework integration through explicit test-runner commands/classpaths; do not bundle a framework by default.
- [ ] Keep formatting, static analysis, and lint tasks as explicit external commands rather than built-in subsystems.
- [ ] Provide concise test summaries and useful diagnostics for compilation versus assertion failures.

**Acceptance checks:** tests compile against main output and compile dependencies; runtime tests receive runtime dependencies; test failures return non-zero; no-tests behavior is documented and deterministic.

## 5. Dependency and classpath behavior

- [x] Support local explicit classpaths and validate configured entries.
- [x] Separate `compile.classpath` from `runtime.classpath`; keep `classpath` as a compatibility shorthand.
- [ ] Keep dependency declarations local and explicit; do not add artifact coordinates or a Maven-style resolver.
- [ ] Support annotation processor paths only as a separate opt-in feature, not in the baseline configuration model.
- [ ] Do not add downloads or a dependency cache unless offline behavior and explicit network opt-in are fully specified.
- [ ] Never download dependencies or execute processors without explicit project configuration.
- [ ] Document JARs-within-JARs behavior: plain executable JARs do not automatically bundle dependencies.

**Acceptance checks:** missing local entries fail before invoking `javac`/`java`; compile-only dependencies are not accidentally on runtime classpath; offline builds make no network requests.

## 6. Incremental and interrupted builds

- [ ] Do not implement incremental compilation until clean builds and tests are reliable.
- [ ] Add a `--force` switch and a clean full-build fallback only if incremental builds are approved for the core scope.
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
- [ ] Defer `dist`, launch scripts, and runtime distributions until plain JAR packaging is proven insufficient.
- [ ] If a distribution task is added, keep it explicit and avoid dependency resolution or framework-level behavior.
- [ ] Make JAR timestamps/order deterministic where supported and document remaining JDK variation.
- [ ] Add optional `jlink` runtime images only as an explicitly configured task with clear platform constraints.

**Acceptance checks:** packaged output runs from a directory without relying on the source tree; manifest and resource behavior are verified; clean removes generated artifacts.

## 8. Multi-project and extensibility

- [ ] Do not add a task-registration API unless custom tasks become awkward despite ordinary readable Java functions.
- [ ] Defer multi-module support; prefer separate project directories and explicit commands for now.
- [ ] Do not add module dependency caching or implicit module discovery.
- [ ] Add an initialization task only if a small set of layouts becomes a recurring maintenance burden.
- [ ] Keep the direct `java build.java` bootstrap and no-dependency path first-class.

**Acceptance checks:** custom tasks remain ordinary readable Java code; multi-project use remains explicit rather than convention-driven; the no-dependency bootstrap stays primary.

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
- [ ] Document every baseline setting, option, task exit status, and platform caveat in one reference.
- [ ] Add examples for advanced features only after those capabilities exist and solve a concrete use case.
- [ ] Add troubleshooting for JDK selection, classpaths, module paths, and failed subprocesses.
- [ ] Add CI clean-checkout verification and release notes/checklist.
- [ ] Track startup/build time so added capabilities do not undermine the lightweight goal.

## Guiding constraints

- Keep build steps explicit, inspectable, and reproducible.
- Prefer standard JDK tools and ordinary Java code; no mandatory third-party dependencies.
- Make network access and code generation opt-in.
- Favor small composable additions over recreating Gradle/Maven.
- Pair each meaningful feature with a focused runnable example and clean-checkout validation.
- Before adding scope, prove that the existing core cannot express the use case clearly.
