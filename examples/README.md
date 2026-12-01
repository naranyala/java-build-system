# Build system use cases

Each directory is a standalone sample project containing one application `.java` source file and its own copy of the single-file `build.java` utility. Run commands from within that directory; the current working directory is the project root. Requires JDK 17+.

## `basic/` — compile, run, and pass arguments

```sh
cd examples/basic
java build.java                 # default task is build
java build.java sources
java build.java run -- hello "two words" --verbose
java build.java clean
```

Shows source discovery, build output, argument boundaries, and cleaning.

## `cli/` — alternate entry points and JVM flags

```sh
cd examples/cli
java build.java run --main 'Main$AlternateMain' -- hello
java build.java run --jvm -ea --main 'Main$AlternateMain' -- "two words"
java build.java exec -- java -version
java build.java doctor
```

The default and alternate entry points are nested classes in one source file. `exec` invokes a process directly without implicitly starting a shell.

## `resource-app/` — resources, assertions, configuration, and packaging

```sh
cd examples/resource-app
java build.java plan
java build.java build
java build.java run -- Ada Lovelace
java build.java test
java build.java jar
java -jar build/demo-app.jar Ada
```

Its `build.properties` configures paths, compiler flags, main/test classes, and JAR naming. The test runner is nested in the application source, so this sample demonstrates a single-source test setup. Resource files are copied into the class output and included in the JAR.

## `custom-output/` — configurable class output

```sh
cd examples/custom-output
java build.java plan
java build.java sources
java build.java build
java build.java run -- hello
```

`output.dir` changes where compiled application classes go. The application and its helper are both in one `.java` file.

## `profile-build/` — development and release profiles

```sh
cd examples/profile-build
java build.java plan
java build.java build
java -Dbuild.profile=release build.java plan
java -Dbuild.profile=release build.java run -- packaged
java -Dbuild.profile=release build.java jar
jar --list --file build/app.jar
```

The `profile` setting selects the default. Profile-prefixed properties override matching settings, such as compiler options and output directory; `-Dbuild.profile=NAME` selects a profile for one invocation. `jar.manifest` adds custom manifest attributes while retaining the configured main class.

## `test-options/` — configure the test runner invocation

```sh
cd examples/test-options
java build.java test
java build.java test --jvm -Dsample.mode=ci -- first "two words"
java build.java test --main 'Checks$TestRunner' --jvm -Xmx64m -- quick
```

The test task accepts JVM options and forwards arguments to the configured test runner. Assertions are enabled by default; failures produce a nonzero exit status.

## `local-jar/` — explicit compile/runtime dependency classpaths

First create the sample library JAR from its source (Unix-like shell):

```sh
cd examples/local-jar
mkdir -p lib/classes
javac -d lib/classes vendor-src/demo/lib/Greeter.java
jar --create --file lib/greeter.jar -C lib/classes .
java build.java plan
java build.java build
java build.java run -- Ada
java build.java verify
```

On Windows, create `lib\\classes`, then use the same `javac` and `jar` commands with Windows path separators. `compile.classpath` and `runtime.classpath` can differ; this example deliberately sets both and errors early if either configured entry is missing. The `classpath` setting remains as shorthand for using one path in both places.

## Configuration reference

Settings are optional in `build.properties`:

- `source.dir` or `source.dirs`: Java source root(s), default `src`.
- `output.dir`: application class output, default `build/classes`.
- `test.dir`, `test.main`: optional test sources and test-runner main class.
- `resources.dir` or `resources.dirs`: resource roots, default `resources`.
- `main.class`, `jar.name`, `jar.manifest`: main class, JAR path (relative to `build/`), and optional manifest file.
- `javac.options`: compiler flags separated by whitespace.
- `classpath`: platform-separated local dependency paths, used at compile and runtime.

Try `java build.java run --main` and `java build.java exec --` to see CLI validation errors. The test task can run a test runner compiled with the application or from `test.dir`; assertions are enabled. Run `java build.java clean` to remove generated files under `build/`.
