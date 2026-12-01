# Java Build System

A small, hand-written Java build system inspired by [tsoding/nob.h](https://github.com/tsoding/nob.h). The build logic is ordinary Java code you can read, change, and extend—without Gradle, Maven, plugins, or third-party dependencies.

The goal is not to replace full-featured build tools. It is to make the steps for compiling and running a Java project explicit, while providing a useful starting point for custom build tasks.

## Requirements

- JDK 17 or newer
- `java` and `javac` available on `PATH`
- Run commands from the project root (the directory containing `build.java`)

Check your setup with:

```sh
java -version
javac -version
```

## Quick start

```sh
java build.java help
java build.java build
java build.java run -- hello world
```

`build.java` contains the complete build utility and is launched directly in Java source-file mode. `run` compiles project sources from `src/` and launches the default main class, `Main`, passing it `hello` and `world`.

## Tasks

| Command | Description |
| --- | --- |
| `java build.java` or `java build.java build` | Compile configured Java sources and copy resources. |
| `java build.java run` | Build and run the default main class (`Main`). |
| `java build.java run -- hello world` | Build and pass `hello world` to the application. |
| `java build.java run --main app.Main -- hello` | Run a different fully qualified main class. |
| `java build.java run --jvm -ea -- test` | Pass a JVM option (`-ea`) before the main class. Repeat `--jvm OPT` for additional options. |
| `java build.java sources` | List Java source files discovered under configured source roots. |
| `java build.java plan` | Show configured build inputs without executing commands. |
| `java build.java doctor` | Print the project root and check `java`/`javac` availability. |
| `java build.java exec -- COMMAND [ARGS...]` | Run an external command with the project root as its working directory. |
| `java build.java test [--main CLASS] [--jvm OPT] [-- ARGS...]` | Run the configured test runner with assertions enabled and forward options/arguments. |
| `java build.java verify` | Build and run configured tests, when a test runner is configured. |
| `java build.java jar` | Build an executable JAR under `build/`. |
| `java build.java clean` | Remove generated files under `build/`. |
| `java build.java help` | Show command-line help. |

Arguments after `--` are application arguments. For example:

```sh
java build.java run --main app.Main -- --verbose "file with spaces.txt"
```

`exec` passes arguments directly to the process without invoking a shell. Shell features such as pipes and redirection are therefore not interpreted; run a shell explicitly if needed, for example `java build.java exec -- sh -c 'echo hello | sort'`.

## Project layout

```text
build.java          Complete single-file build utility
src/                Application Java source files
  Main.java         Example application
build.properties    Optional project settings
build/              Generated classes and artifacts (ignored by Git)
```

The build recompiles all application sources on every `build` or `run`, and clears previous class output first so removed classes do not linger. Optional settings in `build.properties` configure source roots (`source.dir` or platform-separated `source.dirs`), `output.dir`, test and resource directories, main classes, compiler options, dependencies, JAR naming, and profiles. Select a profile with `-Dbuild.profile=NAME`; `profile.NAME.*` settings override base settings. `compile.classpath` and `runtime.classpath` configure dependency paths separately; legacy `classpath` supplies both defaults, and configured entries are validated. `plan` displays configured inputs without running commands. `build` copies resources; `test` runs a configured test-runner main class (from either the application or test output); `jar` packages an executable JAR. The utility is distributed as one Java source file. See [examples/README.md](examples/README.md) for complete runnable examples.

## Extending the build

All build tasks and helpers live in `build.java`. Add tasks to `BuildTool` and keep process invocation in `CommandRunner`, which uses `ProcessBuilder` argument lists rather than shell-concatenated commands. Since this is a single file, helper classes are package-private top-level classes.

See [TODOS.md](TODOS.md) for possible future directions. The roadmap is exploratory, not a promise to implement every item.
