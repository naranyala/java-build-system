# Scope and non-goals

Java Build System is a small, single-file build helper for small Java projects and custom build tasks. It makes the build steps readable and editable as ordinary Java and delegates compilation, execution, and JAR creation to the JDK.

## Core use cases

- Compile a project's Java sources and copy its resources.
- Run an application or a project-configured test runner.
- Package compiled project output as a basic executable JAR.
- Inspect source files and configuration, check the JDK, and clean generated output.
- Run an explicitly requested external command with arguments passed directly, not through an implicit shell.

## Intentional boundaries

This project is not intended to grow into a replacement for Gradle or Maven. In particular, the core will not provide:

- Artifact-coordinate dependency resolution, automatic downloads, or a remote dependency cache.
- A plugin ecosystem, implicit task discovery, or a second build-language DSL.
- Implicit code generation, annotation processing, or framework/test discovery.
- A multi-project dependency resolver or implicit module graph.
- An incremental-build engine as a baseline requirement.
- Fat-JAR dependency bundling. A JAR created by the `jar` task contains this project's compiled classes and resources; configured dependency JARs remain separate and must be present on the runtime classpath.
- Distribution installers, launch-script generation, or `jlink` images without a concrete maintained example requiring them.

Local classpaths and a configured test runner are explicit by design. A project that needs richer dependency management, plugins, test discovery, modules, or distribution packaging should use a full-featured build tool rather than expanding this utility to recreate those systems.

## Change bar

Before adding a feature, identify a concrete small-project use case that the existing tasks cannot express clearly. Keep the implementation in the directly executable `build.java`, document the behavior and limitations, and add a focused example. Prefer leaving the feature out when it introduces a new subsystem or configuration model without a clear benefit.
