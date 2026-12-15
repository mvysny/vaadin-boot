---
title: Development
nav_order: 3
---

# Development

## Running your apps

Grab the sources of your app from the git repository.
To run your app quickly from command-line, without having to run your IDE:

1. Run `./gradlew run` (or `./mvnw -C exec:java` for Maven)
2. Your app will be running on [http://localhost:8080](http://localhost:8080).

To run the app from your IDE (we recommend using [Intellij IDEA](https://www.jetbrains.com/idea/download), the Community edition):

1. Import the project into your IDE
2. Run `./gradlew vaadinPrepareFrontend` in the project once (or `./mvnw -C vaadin:prepare-frontend` for Maven), to configure Vaadin paths.
3. Run/Debug the `Main` class as an application (run the `main()` method).
   The app will use npm to download all javascript libraries (may take a long time)
   and will start in development mode.
4. Your app will be running on [http://localhost:8080](http://localhost:8080).

> Gradle tip: Intellij will by default use Gradle to start up your app, which is slower and takes more memory. To
> optimize startup time, head to Intellij *Settings / Build, Execution, Deployment / Build Tools / Gradle* and change
> the "Build and run using" from *Gradle* to *Intellij IDEA*.

When deploying your app to production: see [Packaging](packaging.md#production). In short:

1. Build your app in production mode, via `./gradlew clean build -Pvaadin.productionMode` or `./mvnw -C clean package -Pproduction`.
2. The build of your app should produce a zip file; unzip the file and launch the run script.

## Shutting down

`VaadinBoot.run()` blocks until either **Enter** is pressed on stdin or the JVM
receives a shutdown signal (SIGINT/SIGTERM — Ctrl+C, `docker stop`,
`systemctl stop`). Both paths converge on `stop()`, which waits for the web
server to shut down and fires `@WebListener.contextDestroyed` on your context
listeners.

What actually works depends on how the app was launched:

- **IDE `main()`, `./mvnw exec:java`, unzipped production zip** — both Enter
  and Ctrl+C work cleanly.
- **`./gradlew run`** — no stdin, so Enter doesn't work. Ctrl+C exits the
  process, but Gradle may force-kill before the JVM shutdown hook runs, so
  `contextDestroyed` isn't guaranteed to fire. For a clean-shutdown check,
  run the unzipped production zip instead.
- **Docker / systemd / `nohup` (no TTY)** — no stdin; `run()` blocks on the
  web server. A clean `docker stop` or `systemctl stop` sends SIGTERM, the
  shutdown hook runs, and `contextDestroyed` fires normally. `SIGKILL`
  (`docker kill`, `systemctl kill -s SIGKILL`) bypasses hooks.

If you want to drive the lifecycle yourself (e.g. from a test), use
`VaadinBoot.start()` / `stop(reason)` directly instead of `run()`.

## Develop with pleasure

We recommend to develop Vaadin Boot apps using an IDE instead of just a plain text editor.
The IDE has huge advantages of providing auto-completion, documentation, access to library sources,
debugging and hot-redeployment etc.
We recommend [Intellij IDEA Community Edition](https://www.jetbrains.com/idea/download): download, install, then import this project into the IDEA.

Open the app in your IDE, and debug the `Main` class as an application (run the `main()` method in debugging mode).
Then, open your browser and hit [http://localhost:8080](http://localhost:8080).

This will activate two things:

* Contrary to what Vaadin says ("Java live reload unavailable"), Vaadin will automatically
  detect changes in your CSS/JavaScript files, will rebuild the JavaScript bundle and will
  reload the page to apply the new values.
* When you do changes in your java files and recompile (Ctrl+F9 in Intellij),
  Java will update classes in your running app. Just press F5 in your browser to reload the page and
  to see your changes. See below on tips to vastly improve the basic hot-redeployment support.

There are lots of pre-existing Vaadin components; you can check out the
[Beverage Buddy](https://github.com/mvysny/beverage-buddy-vok/) example app for more
examples of component usage. You should also read the [full Vaadin documentation](https://vaadin.com/docs/flow/Overview.html).

The browser is a very powerful IDE which can help you debug CSS- and layout-related issue. Take your time and read slowly through the following tutorials, to get acquainted with the browser
developer tools:

* [Chrome Developer Tools tutorial](https://developers.google.com/web/tools/chrome-devtools/)
* [Firefox Developer Tools tutorial](https://developer.mozilla.org/en-US/docs/Tools)

### Advanced HotSwapping

The default Java hot-redeployment is limited to Java method in-body code changes only.
The easiest way to improve is to use [JetBrainsRuntime](https://github.com/JetBrains/JetBrainsRuntime) (or JBR) which
is a Java version modified for better hot-redeployment (to be precise, contains DCEVM patches).
The easiest way to obtain and use JBR is:

* Open your Project Settings in IDEA, then locate the SDK "Edit" button and press it
* Click the upper `+` button, then "Download JDK".
* Select JDK version 21, then the "JetBrains Runtime". Both the basic version and the JCEF version
  work; we recommend the basic version since JCEF version is bigger and therefore takes longer to download, and JCEF is not used by Vaadin apps.
* When running your app from Intellij, make sure to:
  * Run via Intellij instead of via Gradle, see the "Build and run using" tip [above](#running-your-apps)
  * Add the following JVM flags: `-XX:+AllowEnhancedClassRedefinition -dcevm`

This will give you pretty awesome hot-redeployment capabilities, but Vaadin will still complain that
"Java live reload unavailable", and won't refresh the browser automatically. To achieve that, the
recommended way is to
follow the [Live Reload](https://vaadin.com/docs/latest/configuration/live-reload/hotswap-agent) documentation and add
the `hotswap-agent.jar` as directed. Alternatively:

* Install a JVM which supports DCEVM+HotswapAgent (e.g. [trava-jdk](https://github.com/TravaOpenJDK/trava-jdk-11-dcevm));
  you may then need to run the app with the following VM options: `-dcevm -XX:HotswapAgent=fatjar`.
* Use JRebel

## Initializing your apps

Simply add the following WebListener to your project:

```java
@WebListener
public class Bootstrap implements ServletContextListener {
    private static final Logger log = LoggerFactory.getLogger(Bootstrap.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // will be called exactly once, before any request is served. Initialize your JVM singletons here.
        log.info("Testapp Initialized");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // will be called exactly once, after your server stops serving http requests, but before the JVM terminates.
        log.info("Testapp shut down");
    }
}
```

## Logging

Vaadin-Boot is using the [slf4j](https://www.slf4j.org/) logging framework by default, and your
apps should use it too. We initially recommend you to use the SLF4J [SimpleLogger](https://www.slf4j.org/api/org/slf4j/simple/SimpleLogger.html)
logger (use it by adding this dependency to your project: `implementation("org.slf4j:slf4j-simple:2.0.6")`.

You can configure SimpleLogger with the following file (placed into `src/main/resources/simplelogger.properties`):
```properties
org.slf4j.simpleLogger.defaultLogLevel = info
org.slf4j.simpleLogger.showDateTime = true
org.slf4j.simpleLogger.dateTimeFormat = yyyy-MM-dd HH:mm:ss.SSS
org.slf4j.simpleLogger.log.org.atmosphere = warn
org.slf4j.simpleLogger.log.org.eclipse.jetty = warn
org.slf4j.simpleLogger.log.org.eclipse.jetty.annotations.AnnotationParser = error
```

This will suppress cluttering of stdout/logs with verbose messages from Atmosphere and Jetty.
