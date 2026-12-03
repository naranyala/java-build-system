# Roadmap and implementation plan

This roadmap records likely work, not a commitment to implement every idea. The primary constraint is to keep the tool explicit, dependency-free, and small. See [SCOPE.md](SCOPE.md) for the project's scope and non-goals.

## Simplification completed

- [x] Define the core use cases and non-goals; do not treat this project as a Gradle/Maven replacement.
- [x] Keep dependencies local and explicit; no artifact resolver, implicit downloads, or remote cache.
- [x] Defer incremental compilation, module graphs, distributions, and `jlink` until a concrete maintained example justifies them.
- [x] Keep custom work as ordinary Java and standard JDK commands; no plugin/task-registration framework.
- [x] Document that executable JARs do not bundle dependency JARs.
- [x] Document the baseline CLI task set: `build`, `run`, `test`, `verify`, `jar`, `clean`, `sources`, `plan`, `doctor`, `exec`, and `help`.

## Near-term priorities

1. Configuration validation and clear error messages.
2. Reliable dependency and configured test-runner behavior.
3. Cross-platform clean-checkout checks for the existing examples.
4. Review the project scope before accepting further features.

## External tooling and debugging

- [x] Add runnable examples for JDWP debugging and explicit Maven/Gradle delegation under `examples/`; document the ownership boundary and prerequisites.

- [x] Document opt-in JDWP debugging through `run`/`test` JVM options, including a loopback safety note.
- [x] Document direct Maven/Gradle invocation through `exec`, prerequisites, working directory, and exit-code behavior.
- [x] Clarify build ownership: when an external system is authoritative, do not duplicate its dependency/build configuration here.
- [ ] Add a focused debugger-attach example only if it can be maintained portably without requiring an IDE or opening a network-facing debug port.
- [ ] Add automated checks for external command argument forwarding, missing commands, and subprocess exit-code propagation.
- [ ] Consider a dedicated Maven/Gradle task only if real users demonstrate that `exec` is insufficient; otherwise retain generic delegation and avoid dual configuration.

## Configuration and CLI

- [ ] Validate property names/values and reject unknown profiles rather than silently accepting typos.
- [ ] Expand `${NAME}` environment substitutions only if a concrete path configuration use case needs them.
- [ ] Consider `--root DIR` only if invocation from outside the project root becomes a demonstrated use case.
- [ ] Document JDK compatibility and define useful exit statuses for configuration, compile, app, test, and interruption failures.
- [ ] Add `--dry-run` only if it can remain a small extension of the existing `plan` task and demonstrate practical value.

## Compilation, resources, and tests

- [ ] Replace whitespace-only `javac.options` splitting with a small documented format that supports option values containing spaces.
- [ ] Define and test duplicate resource-path behavior.
- [ ] Document and test the distinction between no configured tests, test sources without a runner, and a configured test runner.
- [ ] Improve test diagnostics only as needed by the dependency-free runner model.
- [ ] Add separate test resources or multiple test roots only for a maintained example that needs them.

## Safety and quality

- [x] Validate destructive build outputs: only write generated outputs under `build/`, reject symlinked output paths, and refuse clean when configured inputs overlap the build directory.
- [ ] Exercise whitespace/Unicode paths and platform path separators.
- [x] Add dependency-free smoke checks for core workflows and maintained examples (`scripts/check-examples.sh`).
- [x] Check that standalone example copies of `build.java` match the root version.
- [x] Exercise subprocess failure-status propagation in the smoke checks.
- [ ] Expand automated checks for missing-tool diagnostics, paths with spaces/Unicode, and Windows path/process behavior.
- [ ] Validate all examples on clean checkouts across supported operating systems; current smoke script is Unix-oriented and external Maven/Gradle checks are optional.

## Documentation and maintenance

- [ ] Add a license and contribution guidance.
- [ ] Keep the README configuration reference aligned with actual behavior; review documented exit statuses against subprocess launch and failure cases.
- [x] Document how to refresh standalone utility copies and check for drift.
- [ ] Keep examples focused; do not add examples for deferred capabilities until implemented and justified.
- [ ] Review the size and complexity of `build.java` before adding another subsystem.

## Deferred — not active commitments

The following are explicitly out of current scope unless a concrete maintained use case changes the decision: incremental compilation, artifact downloads/caches, annotation processors, module-path and multi-project resolution, generated-source orchestration, framework discovery, fat JARs, distribution generation, launch scripts, and `jlink` images.

## Guiding constraints

- Keep build steps explicit, inspectable, and reproducible.
- Prefer standard JDK tools and ordinary Java code; no mandatory third-party dependencies.
- Keep network access and code generation opt-in.
- Pair meaningful additions with a focused example and clean-checkout validation.
- Before adding scope, prove the existing core cannot express the use case clearly.
