# Build system use cases

Each example is a small, runnable project. The standalone helper examples contain a local copy of `build.java`; run commands from that example directory. The external Maven/Gradle samples demonstrate an explicit handoff: their native build files own compilation and execution. JDK 17+ is required; Maven or Gradle must also be installed for the corresponding sample.

## Lightweight helper workflows

### `basic/` — compile, run, pass arguments, clean

```sh
cd examples/basic
java build.java
java build.java sources
java build.java run -- hello "two words"
java build.java clean
```

### `cli/` — alternate entry points and JVM flags

```sh
cd examples/cli
java build.java run --main 'Main$AlternateMain' --jvm -ea -- hello
java build.java exec -- java -version
```

### `resource-app/` — resources, test runner, and executable JAR

```sh
cd examples/resource-app
java build.java plan
java build.java test
java build.java jar
java -jar build/demo-app.jar
```

### `custom-output/` and `profile-build/` — configuration and profiles

```sh
cd examples/custom-output && java build.java plan && java build.java build
cd ../profile-build && java -Dbuild.profile=release build.java jar
```

### `test-options/` and `local-jar/` — runner options and local dependencies

See their `build.properties` and sources. `test-options` shows JVM/runner argument forwarding. `local-jar` uses explicit local compile/runtime classpaths and requires creating its sample library JAR as described in its properties/sample files.

## Debugging with JDWP

`debugging/` is a minimal app with a breakpoint-ready line. Start a suspended debug JVM on loopback:

```sh
cd examples/debugging
java build.java run --jvm '-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=localhost:5005'
```

Attach your IDE's remote Java debugger to `localhost:5005`; execution resumes after attaching. `suspend=y` makes the process wait for the debugger. Stop it with Ctrl-C. The listener is opt-in; keep it bound to loopback rather than exposing a debug port on an untrusted network.

## Handing off to full build systems

These projects demonstrate delegation, not a hybrid build. In each case, the external system is authoritative; `build.java exec` merely starts its CLI from the sample root and propagates its exit status. Configure dependencies and build behavior in the native build file, not in `build.properties`.

### `external-maven/`

```sh
cd examples/external-maven
java build.java exec -- mvn package
java build.java exec -- java -cp target/classes ExternalMavenDemo hello world
```

The second command launches the packaged classes directly with the JDK.

### `external-gradle/`

```sh
cd examples/external-gradle
java build.java exec -- gradle run --args="hello world"
java build.java exec -- gradle build
```

Use `gradlew`/`gradlew.bat` instead of `gradle` when the project has a Gradle wrapper. The sample intentionally does not commit a wrapper JAR or download Gradle automatically.

## Choosing the boundary

Use the helper for small projects where explicit local classpaths and direct JDK commands are enough. If artifact resolution, plugins, incremental builds, or larger project coordination become necessary, let Maven or Gradle own the build rather than maintaining duplicate configurations. The helper does not translate its settings into Maven/Gradle settings.
