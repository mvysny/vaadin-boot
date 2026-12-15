---
title: Home
nav_order: 1
permalink: /
---

# Vaadin Boot

Boots your Vaadin app in embedded Jetty or Tomcat from your `main()` method quickly and easily, **without Spring**.

First Principles: you only need a servlet container to run Vaadin apps.

Why it exists, and why it suits AI coding agents: see the [README on GitHub](https://github.com/mvysny/vaadin-boot#readme).

## Quick start

1. Add the `vaadin-boot` dependency to your Gradle or Maven build: the snippets are in
   [Getting started](getting-started.md#add-the-dependency).
2. Add a `Main` class:
   ```java
   public class Main {
       public static void main(String[] args) throws Exception {
           new VaadinBoot().run();
       }
   }
   ```
3. Add an empty file named `src/main/resources/webapp/ROOT`.

Run `Main` from your IDE, or `./gradlew run`, and open [http://localhost:8080](http://localhost:8080).

## The manual

| Page | What's in it |
|------|--------------|
| [Getting started](getting-started.md) | Gradle and Maven dependencies, the compatibility chart, Tomcat, the `webapp/` folder, the PWA icon, example apps |
| [Development](development.md) | running from the IDE and the command line, shutting down, hot-swapping, initializing your app, logging |
| [Servlets & REST](servlets.md) | REST via Javalin, more servlets, overriding the Vaadin servlet |
| [Configuration](configuration.md) | port, listen interface, context root, classpath scanning, lifecycle methods, Vaadin properties, session timeout |
| [Packaging](packaging.md) | building the app zip with Gradle or Maven, production mode |
| [Deployment](deployment.md) | Docker, https behind Nginx, running as a systemd service |
| [Testing](testing.md) | browserless UI tests with Karibu-Testing |
| [Architecture tips](app-architecture.md) | SQL databases, services, security, localization, app configuration |
| [Kotlin](kotlin.md) | Kotlin libraries and example apps |
