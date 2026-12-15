<img src="docs/assets/images/vaadin-boot-icon.svg" alt="Vaadin Boot icon" width="96">

# Vaadin Boot

[![Maven Central](https://img.shields.io/maven-central/v/com.github.mvysny.vaadin-boot/vaadin-boot?label=vaadin-boot)](https://central.sonatype.com/artifact/com.github.mvysny.vaadin-boot/vaadin-boot)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.mvysny.vaadin-boot/vaadin-boot-tomcat?label=vaadin-boot-tomcat)](https://central.sonatype.com/artifact/com.github.mvysny.vaadin-boot/vaadin-boot-tomcat)

Boots your Vaadin app in embedded Jetty or Tomcat from your `main()` method quickly and easily, **without Spring**.

Tired of complexity of running your app as WAR from your IDE? Tired of using Spring Boot just to start your app in a simple way?
Tired of constant debugging issues? Then this project is for you. From now on, you
can use the free [Intellij Community](https://www.jetbrains.com/idea/download) to develop your projects.

Vaadin Boot is for developers that [prefer to create their own solution, DIY](https://mvysny.github.io/frameworkless-diy/)
exactly to fit their needs. You don't like to start by including a pre-fabricated application framework,
complex and abstract enough to handle hundreds of use-cases.
You don't have hundreds of use-cases: you only have one. You only use what you need.
There lies maximum simplicity which you own, understand and can rely on.

First Principles: you only need a servlet container to run Vaadin apps.

## Built for AI

Straight from Claude's mouth: my main charge against Spring Boot was that locality of reasoning is destroyed by design — classpath-conditional autoconfiguration, property precedence, runtime proxies, `@Transactional` silently no-oping on self-invocation. Vaadin-Boot's entire thesis is deleting that layer. Its stated first principle is that you only need a servlet container to run Vaadin apps, and the API is `new VaadinBoot().run()` plus about eight configuration methods. Initialization is a plain `@WebListener`. Services are a class of static getters, on the reasoning that IDE autocompletion works perfectly, lookup is simple and fast, and you control instantiation — which for an agent means a call chain you can follow by reading, with no container in between.

<a name="using-in-your-apps"></a>
## Quick start

Add the dependency (Gradle shown; Maven, Tomcat and the one Maven pitfall are in
[Getting started](https://mvysny.github.io/vaadin-boot/getting-started/)):

```groovy
dependencies {
    implementation("com.github.mvysny.vaadin-boot:vaadin-boot:13.9")
}
```

Add a `Main` class:

```java
public class Main {
    public static void main(String[] args) throws Exception {
        new VaadinBoot().run();
    }
}
```

Add an empty file named `src/main/resources/webapp/ROOT`, run `Main`, and open [http://localhost:8080](http://localhost:8080).

## Documentation

The manual lives at **[mvysny.github.io/vaadin-boot](https://mvysny.github.io/vaadin-boot/)**; its sources are in [`docs/`](docs/).

- <a name="tomcat"></a><a name="example-apps"></a><a name="preparing-environment"></a>[Getting started](https://mvysny.github.io/vaadin-boot/getting-started/) — Gradle and Maven dependencies, the compatibility chart, Tomcat, the `webapp/` folder, the PWA icon, example apps and walkthrough videos
- <a name="running-your-apps"></a><a name="shutting-down"></a><a name="develop-with-pleasure"></a>[Development](https://mvysny.github.io/vaadin-boot/development/) — running from the IDE and the command line, shutting down, hot-swapping, initializing your app, logging
- <a name="rest-via-javalin"></a>[Servlets & REST](https://mvysny.github.io/vaadin-boot/servlets/) — REST via Javalin, more servlets, overriding the Vaadin servlet
- <a name="configuration"></a>[Configuration](https://mvysny.github.io/vaadin-boot/configuration/) — port, listen interface, context root, classpath scanning, lifecycle methods, Vaadin properties, session timeout
- <a name="packaging-your-apps"></a><a name="production"></a>[Packaging](https://mvysny.github.io/vaadin-boot/packaging/) — building the app zip with Gradle or Maven, production mode
- <a name="docker"></a><a name="httpsssl"></a><a name="running-as-a-systemd-service-in-linux"></a>[Deployment](https://mvysny.github.io/vaadin-boot/deployment/) — Docker, https behind Nginx, running as a systemd service
- <a name="testing"></a>[Testing](https://mvysny.github.io/vaadin-boot/testing/) — browserless UI tests with Karibu-Testing
- <a name="architectural-tips"></a>[Architecture tips](https://mvysny.github.io/vaadin-boot/app-architecture/) — SQL databases, services, security, localization, app configuration
- <a name="kotlin"></a>[Kotlin](https://mvysny.github.io/vaadin-boot/kotlin/) — Kotlin libraries and example apps

# Developing Vaadin-Boot

See [CONTRIBUTING](CONTRIBUTING.md)
