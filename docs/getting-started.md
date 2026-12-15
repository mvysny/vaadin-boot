---
title: Getting started
nav_order: 2
---

# Getting started

## Add the dependency

Vaadin Boot is published in Maven Central; simply add a dependency on it:

```groovy
repositories {
    mavenCentral()
}

dependencies {
    implementation("com.github.mvysny.vaadin-boot:vaadin-boot:13.8")
}
```
Or Maven:
```xml
<project>
    <dependencies>
        <dependency>
            <groupId>com.github.mvysny.vaadin-boot</groupId>
            <artifactId>vaadin-boot</artifactId>
            <version>13.8</version>
        </dependency>
    </dependencies>
</project>
```

> **Warning:** **Maven + Jetty, Vaadin 25.0 to 25.2.8 only.** Those `vaadin-bom` versions
> manage `jakarta.servlet-api` to `provided` scope, which overrides the `compile` scope Jetty
> declares, so nothing ships the servlet API and the app dies at startup with
> `NoClassDefFoundError: jakarta/servlet/ServletContext` - both under `mvn exec:java` and
> from the packaged zip. `mvn test` still passes, since Karibu-Testing pulls the servlet API
> in at test scope. Re-declare the servlet API with an explicit scope; the version keeps
> coming from `vaadin-bom`:
> ```xml
> <dependency>
>     <groupId>jakarta.servlet</groupId>
>     <artifactId>jakarta.servlet-api</artifactId>
>     <scope>compile</scope>
> </dependency>
> ```
> Vaadin 25.2.9 fixed this upstream ([vaadin/flow-components#10107](https://github.com/vaadin/flow-components/issues/10107)).
> On 25.2.9 or newer, delete the snippet: `vaadin-bom` no longer manages `jakarta.servlet-api`,
> so the version-less dependency fails the build with
> `'dependencies.dependency.version' for jakarta.servlet:jakarta.servlet-api:jar is missing`.
> `vaadin-boot-tomcat` and Gradle builds were never affected; the details are in
> [#40](https://github.com/mvysny/vaadin-boot/issues/40).

## Compatibility chart

| Vaadin-Boot version | Min Java | Servlet Spec     | Supported Vaadin | Jetty | Tomcat |
|---------------------|----------|------------------|------------------|-------|--------|
| 10.7+               | Java 11+ | javax.servlet    | Vaadin 8-23      | 10.x  | N/A    |
| 11.x (deprecated)   | Java 17+ | jakarta.servlet  | Vaadin 24+       | 11.x  | N/A    |
| 12.x (deprecated)   | Java 17+ | jakarta.servlet  | Vaadin 24+       | 12.x  | N/A    |
| 13.x                | Java 17+ | jakarta.servlet  | Vaadin 24+       | 12.x  | 11.x   |
| 13.6+               | Java 21+ | jakarta.servlet  | Vaadin 24+       | 12.1+ | 11.0+  |

Only the latest Vaadin is officially supported and tested; Vaadin 24.x is believed to work.

See the [Vaadin-Boot Git Tags](https://github.com/mvysny/vaadin-boot/tags) for the list of
released Vaadin-Boot versions.

## The `Main` class

Add the following `Main` class to your project:
```java
public class Main {
    public static void main(String[] args) throws Exception {
        new VaadinBoot().run();
    }
}
```

Then add an empty file named `src/main/resources/webapp/ROOT` to your project -
Vaadin Boot will then serve static files from this folder.

By default, VaadinBoot listens on all interfaces; call `localhostOnly()` to
only listen on localhost. The rest of the settings are in [Configuration](configuration.md).

## Preparing environment

Please install Java JDK 21 or higher (required by Vaadin-Boot 13.6+; earlier lines have lower requirements, see the [compatibility chart](#compatibility-chart) above).

Vaadin build requires node.js and npm to build the 'frontend bundle'.
However, that will happen automatically so there's nothing you need to do: Vaadin plugin will automatically download
node.js and npm for you (node.js will be downloaded and run from `$HOME/.vaadin`).

## Tomcat

To run your app with Tomcat, make sure to use Vaadin-Boot 13.0 or higher; depend on
`vaadin-boot-tomcat` instead of `vaadin-boot`:

```groovy
dependencies {
    implementation("com.github.mvysny.vaadin-boot:vaadin-boot-tomcat:13.8")
}
```

Or Maven:
```xml
<dependency>
    <groupId>com.github.mvysny.vaadin-boot</groupId>
    <artifactId>vaadin-boot-tomcat</artifactId>
    <version>13.8</version>
</dependency>
```

Just like with Jetty, `VaadinServlet` is auto-registered for you — no servlet class
of your own is required. You still define one if you need a custom servlet name or
init parameters, or additional servlets (e.g. a Javalin REST servlet):

```java
@WebServlet(urlPatterns = "/*")
class MyServlet extends VaadinServlet {}
```

### API differences vs. Jetty

`vaadin-boot-tomcat`'s `VaadinBoot` class only exposes the shared `VaadinBootBase`
methods — port, host, context root, `localhostOnly`, `openBrowserInDevMode`, `scanTestClasspath`,
plus the `run()` / `start()` / `stop()` lifecycle methods. The Jetty-only methods aren't
available on Tomcat:

- `disableClasspathScanning()` — Tomcat always scans.
- `useVirtualThreadsIfAvailable()` — Tomcat manages its own threads.

Env-variable / system-property configuration and servlet auto-discovery work
identically on both containers.

### Jetty vs Tomcat

Both are excellent choices, battle-tested in production. If you have no opinion on this,
just go with Jetty.

## Missing `/src/main/webapp`?

Since we're not packaging to WAR, the `src/main/webapp` folder is ignored. We need to package the `webapp` folder
in a way so that it's served from the jar itself. Indeed, the directory is located at `src/main/resources/webapp`.
Make sure to add an empty file named `src/main/resources/webapp/ROOT` - that will allow Vaadin Boot
to quickly figure out the precise location of your webapp directory in the class loader.

Packaging `webapp` folder to jar file indeed slows down the retrieval of static resources a bit.
However, this is not really a big performance problem since the browsers will cache the static resources;
this also simplifies and hardens Vaadin Boot itself since we don't have to figure out
the webapp folder location based on the app zip file structure or your dev env file system structure.

`webapp` location also doesn't depend on a CWD (current working directory) which is important for Intellij IDEA: in multi-module projects,
IDEA is dumb to insist to setting CWD to the root of the project, not to the module.

## PWA icon

The PWA icon is the one static file that does *not* go to `webapp/`. Put it to
`src/main/resources/META-INF/resources/` instead: the default `@PWA(iconPath = "icons/icon.png")`
means `src/main/resources/META-INF/resources/icons/icon.png`.

The production build (`-Pvaadin.productionMode` in Gradle, the `build-frontend` goal in Maven)
generates all icon sizes from that file ahead of time, and it looks for the file on the classpath only,
never in `webapp/`. When it can't find the file, it generates the icons from Vaadin's logo instead, without
a warning, and your app then shows Vaadin's logo in the favicons, the web manifest and the iOS splash screens.
Dev mode generates no icons ahead of time and shows your own icon, which hides the problem until production.
`META-INF/resources/` is the one folder that both the production build and the running app search.

Everything else, `favicon.ico` included, stays in `webapp/`.

## Example apps

Very basic example apps using Vaadin Boot:

* Latest Vaadin, Gradle: [vaadin-boot-example-gradle](https://github.com/mvysny/vaadin-boot-example-gradle)
* Latest Vaadin, Maven: [vaadin-boot-example-maven](https://github.com/mvysny/vaadin-boot-example-maven)
* Latest Vaadin, Maven, Tomcat: [vaadin-boot-example-maven-tomcat](https://github.com/mvysny/vaadin-boot-example-maven-tomcat)
* Vaadin 23, Gradle: [vaadin-boot-example-gradle](https://github.com/mvysny/vaadin-boot-example-gradle), the v23 branch.
* Vaadin 23, Maven: [vaadin-boot-example-maven](https://github.com/mvysny/vaadin-boot-example-maven), the v23 branch.
* Vaadin 14, Gradle: [vaadin14-boot-example-gradle](https://github.com/mvysny/vaadin14-boot-example-gradle)
* Vaadin 14, Maven: [vaadin14-boot-example-maven](https://github.com/mvysny/vaadin14-boot-example-maven)
* Vaadin 8, Maven: [vaadin8-sampler](https://github.com/mvysny/vaadin8-sampler)

More advanced examples, demoing both security and SQL access:

* Latest Vaadin, Gradle: [vaadin-simple-security-example](https://github.com/mvysny/vaadin-simple-security-example)
* All [Karibu-DSL](https://github.com/mvysny/karibu-dsl) example apps run on Vaadin-Boot, too.

The "Creating Vaadin App from scratch" video series walks you through building an app:

* [Part 1](https://www.youtube.com/watch?v=vl8Dnh6FIYA)
* [Part 2](https://www.youtube.com/watch?v=0g_kfqECDvk)

## Scaffolding with AI agents

New Vaadin-Boot apps can be scaffolded quickly by AI agents (such as Claude Code) using
the `vaadin-boot-app` skill from [mvysny/claude-skills](https://codeberg.org/mvysny/claude-skills).
Once the skill is installed, ask your agent to create a new Vaadin-Boot app and it will set up the
Gradle project, `Main` class, `webapp/ROOT` marker and a starter view for you.
