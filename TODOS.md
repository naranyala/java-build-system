# TODOs — Long-term project trajectory

This is a brainstorming roadmap, not a commitment to implement every item. Keep the build system small, transparent, and hackable; prefer explicit Java code over recreating a large declarative build framework.

## 1. Project fundamentals

- [ ] Make project settings configurable in `build.java` (source roots, output directory, main class, compiler options).
- [x] Add command-line help and consistent error messages.
- [x] Report actionable diagnostics when required tools (`java`, `javac`) cannot be started.
- [ ] Support a configurable project root, independent of the caller's working directory.
- [ ] Add a version command and document supported JDK versions.
- [ ] Add license, contribution notes, and project principles.

## 2. Build workflow

- [ ] Separate compile, run, clean, and test operations into clear functions.
- [x] Support `--` to pass all remaining arguments directly to the application.
- [x] Allow selecting a main class with `--main`; JVM options remain a future improvement.
- [ ] Add compiler options such as `--release`, debug info, warnings, and lint controls.
- [ ] Support environment variables and a small, optional project settings file.
- [ ] Add build profiles (for example, development and release) without hiding build behavior.
- [ ] Print commands in a readable, reproducible form; support quiet and verbose modes.
- [ ] Return subprocess exit codes faithfully and handle interruption cleanly.
- [x] Ensure builds remove stale class files before compilation.
- [ ] Add a `check` or `verify` command for project-wide validation.

## 3. Incremental and reliable builds

- [ ] Skip compilation when inputs and relevant options have not changed.
- [ ] Track source, resource, classpath, compiler-version, and configuration changes.
- [ ] Write build metadata atomically and recover safely from interrupted builds.
- [ ] Detect deleted or renamed sources and remove stale outputs.
- [ ] Add a `--force` option to always rebuild.
- [ ] Add a build plan or dry-run mode that shows what would execute.
- [ ] Make generated output deterministic where practical.
- [ ] Add tests for clean, incremental, failed, and interrupted builds.

## 4. Source sets and project layouts

- [ ] Support separate `src/main/java` and `src/test/java` source roots.
- [ ] Support multiple source roots and configurable include/exclude patterns.
- [ ] Copy resources into the output directory and package them into JARs.
- [ ] Support generated sources with explicit generation steps.
- [ ] Support modules and `module-info.java` where useful.
- [ ] Provide a project initialization command for common layouts.

## 5. Dependencies and classpaths

- [ ] Support local JAR files and explicit classpaths.
- [ ] Add a simple, documented dependency declaration mechanism.
- [ ] Optionally download dependencies with checksums and a local cache.
- [ ] Make dependency resolution opt-in; keep the dependency-free workflow first-class.
- [ ] Support annotation processors and processor paths.
- [ ] Handle runtime classpaths separately from compile classpaths.
- [ ] Document offline and reproducible dependency workflows.

## 6. Testing and quality checks

- [ ] Add a test command and a minimal test discovery strategy.
- [ ] Decide whether to provide a tiny built-in test harness or integrate with an external test framework.
- [ ] Support formatting, static analysis, and lint tools as optional explicit tasks.
- [ ] Add examples showing how to define custom checks in ordinary Java code.
- [ ] Produce useful summaries and non-zero exit codes when checks fail.

## 7. Packaging and running

- [ ] Build executable JARs with a configurable main class.
- [ ] Support manifests and resource inclusion.
- [ ] Add a `dist` or `package` command for release artifacts.
- [ ] Support launching from the build output without rebuilding when inputs are unchanged.
- [ ] Optionally create runtime images with `jlink`.
- [ ] Add artifact naming, versioning, and output-directory conventions.

## 8. Developer experience

- [ ] Add structured logging levels and color-aware terminal output.
- [ ] Improve errors for missing files, invalid options, compiler failures, and failed commands.
- [ ] Add shell completion or command documentation if the CLI grows.
- [ ] Keep a small example project demonstrating custom build logic.
- [ ] Document how to extend the build script with arbitrary tasks and subprocesses.
- [ ] Keep the bootstrap path simple: ideally, users can run the build script directly with the JDK.

## 9. Portability and security

- [ ] Test on Linux, macOS, and Windows.
- [ ] Avoid shell-specific command construction; continue using argument lists with `ProcessBuilder`.
- [ ] Handle paths with spaces and non-ASCII characters.
- [ ] Define minimum JDK compatibility and test it in CI.
- [ ] Avoid executing downloaded or generated code implicitly.
- [ ] Verify downloaded artifacts and make network access explicit.

## 10. Documentation and examples

- [ ] Explain the design principles and how this differs from Gradle/Maven.
- [ ] Document every command, option, setting, and exit status.
- [ ] Add examples for multiple main classes, tests, resources, and JAR packaging.
- [ ] Add troubleshooting guidance for JDK and classpath issues.
- [ ] Record design decisions and tradeoffs as the project evolves.

## 11. CI and release process

- [ ] Add automated tests for the build tool itself and a sample application.
- [ ] Add CI jobs for supported JDK versions and operating systems.
- [ ] Verify a clean checkout can build and run without pre-existing generated files.
- [ ] Add release notes and a repeatable release checklist.
- [ ] Track build-tool startup time and keep the implementation lightweight.

## Guiding constraints

- Keep the build script readable enough to understand and modify.
- Make build steps explicit; avoid surprising conventions and hidden work.
- Add features only when they solve a demonstrated need.
- Prefer a small composable task model over a large plugin ecosystem.
- Preserve a useful no-dependencies path and keep generated files out of source control.
