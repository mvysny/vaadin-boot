---
title: Configuration
nav_order: 5
---

# Configuration

Configuration is exposed three ways on the `VaadinBoot` class: fluent methods, environment variables, and Java system properties. Precedence at construction time is **system property → environment variable → default**; fluent methods called afterward override whichever was read.

```java
new VaadinBoot().localhostOnly().setPort(8081).run();
```

## Common configuration (Jetty and Tomcat)

| Setting                  | Fluent method                                                  | Env variable                  | Java system property          | Default        |
|--------------------------|----------------------------------------------------------------|-------------------------------|-------------------------------|----------------|
| Port                     | `setPort(int)` / `withPort(int)`                               | `SERVER_PORT`                 | `server.port`                 | `8080`         |
| Listen interface         | `setListenOn(String)` / `listenOn(String)` / `localhostOnly()` | `SERVER_ADDRESS`              | `server.address`              | all interfaces |
| Context root             | `setContextRoot(String)` / `withContextRoot(String)`           | `SERVER_SERVLET_CONTEXT_PATH` | `server.servlet.context-path` | `""` (root)    |
| Open browser in dev mode | `openBrowserInDevMode(boolean)`                                | —                             | —                             | `true`         |
| Also scan test output    | `scanTestClasspath()`                                          | —                             | —                             | `false`        |

> Note: Vaadin Boot 13.1 and older honored `SERVER_SERVLET_CONTEXT-PATH` instead of `SERVER_SERVLET_CONTEXT_PATH`.

In development, Vaadin Boot scans every folder on the classpath for routes, servlets and listeners,
except test output — `target/test-classes`, Gradle's `test` source set, and their IDE counterparts —
unless you call `scanTestClasspath()`, e.g. for an add-on whose demo routes live in `src/test/java`.

> Note: Vaadin Boot 13.8 and older scanned only folders with `/classes/` in their path: Gradle's test
> classes even without `scanTestClasspath()`, but not Eclipse's or VS Code's `bin/main`, and
> `scanTestClasspath()` was Jetty-only.

You can not pass Java system properties to your app run scripts directly, since they will be treated as program parameters. Instead, pass them via the `JAVA_OPTS` env variable (only works with scripts created by Gradle):

* Linux: `JAVA_OPTS=-Dserver.port=8082 ./my-app`

## Jetty-only configuration

These methods live on `vaadin-boot`'s `VaadinBoot` (not on the shared `VaadinBootBase`); `vaadin-boot-tomcat` has no equivalents.

| Setting                        | Fluent method                                                      | Default |
|--------------------------------|--------------------------------------------------------------------|---------|
| Disable classpath scanning     | `disableClasspathScanning()` / `disableClasspathScanning(boolean)` | `false` |
| Use virtual threads on JDK 21+ | `useVirtualThreadsIfAvailable(boolean)`                            | `true`  |

## Lifecycle methods

- `run()` — start and block until Enter or a shutdown signal; see [Shutting down](development.md#shutting-down).
- `start()` — start without blocking (useful for tests).
- `stop(String reason)` — stop a running server.
- `getServerURL()` — returns the URL the app is running on, e.g. `http://localhost:8080`.

## Command-line args

At the moment it's "Do it yourself". Good start
is to use [Apache commons-cli](https://commons.apache.org/proper/commons-cli/) or
[picocli](https://picocli.info).

However, the settings above can be configured via env variables / jvm args.

## Vaadin configuration

The easiest way to pass in [Vaadin Configuration Properties](https://vaadin.com/docs/latest/flow/configuration/properties)
is to set them as Java system properties from your `main()` function, for example:
```java
public static void main(@NotNull String[] args) throws Exception {
    System.setProperty("vaadin.heartbeatInterval", "10");
    new VaadinBoot().run();
}
```
Alternatively you can create a Servlet for your app and pass the parameters
via `@WebInitParam`.

## Session timeout configuration

Call `VaadinSession.getCurrent().getSession().setMaxInactiveInterval(10 * 60)`
to set the servlet container session timeout to 10 minutes. The best place for this
is from [Vaadin's session initialization listener](https://mvysny.github.io/vaadin-sessioninitlistener/).

Beware: I've seen Jetty not closing the sessions regardless of the setting.
Also, if the HTTP session is invalidated and closed,
the `VaadinSession.addSessionDestroyListener()` aren't called (this is a known Vaadin limitation).
You may need to set Vaadin's `closeIdleSessions` to true; see [Vaadin Session Timeout](https://mvysny.github.io/vaadin-session-timeout/)
for more details.
