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

The first invocation compiles the build-tool sources in `tools/`, then launches the build tool. `run` compiles project sources from `src/` and launches the default main class, `Main`, passing it `hello` and `world`.

## Tasks

| Command | Description |
| --- | --- |
| `java build.java` or `java build.java build` | Compile Java sources under `src/` to `build/classes/`. |
| `java build.java run` | Build and run the default main class (`Main`). |
| `java build.java run -- hello world` | Build and pass `hello world` to the application. |
| `java build.java run --main app.Main -- hello` | Run a different fully qualified main class. |
| `java build.java run --jvm -ea -- test` | Pass a JVM option (`-ea`) before the main class. Repeat `--jvm OPT` for additional options. |
| `java build.java sources` | List Java source files discovered under `src/`. |
| `java build.java doctor` | Print the project root and check `java`/`javac` availability. |
| `java build.java exec -- COMMAND [ARGS...]` | Run an external command with the project root as its working directory. |
| `java build.java clean` | Remove generated files under `build/`. |
| `java build.java help` | Show command-line help. |

Arguments after `--` are application arguments. For example:

```sh
java build.java run --main app.Main -- --verbose "file with spaces.txt"
```

`exec` passes arguments directly to the process without invoking a shell. Shell features such as pipes and redirection are therefore not interpreted; run a shell explicitly if needed, for example `java build.java exec -- sh -c 'echo hello | sort'`.

## Project layout

```text
build.java          Bootstrap: compiles and launches the build tool
src/                Application Java source files
  Main.java         Example application
 tools/             Build tool implementation
  BuildTool.java    CLI and task orchestration
  BuildHelp.java    Help text
  BuildUtils.java   General build helpers
  CommandRunner.java Safe external process execution
  FileUtils.java    Source discovery and filesystem helpers
  RunOptions.java   Run-task option parsing
build/              Generated classes (ignored by Git)
```

The build currently recompiles all application sources on every `build` or `run`, and clears the previous application class output first so removed classes do not linger. The bootstrap also compiles the build-tool sources on each invocation. This favors straightforward behavior over incremental-build performance.

## Extending the build

Build tasks are implemented in `tools/BuildTool.java`; small reusable helpers live in separate files under `tools/`. Add a task to the command dispatch and keep process invocation in `CommandRunner` (which uses `ProcessBuilder` argument lists rather than shell-concatenated commands). Edit compiler flags, source roots, output paths, and the default main class in `BuildTool.java`.

See [TODOS.md](TODOS.md) for possible future directions. The roadmap is exploratory, not a promise to implement every item.
