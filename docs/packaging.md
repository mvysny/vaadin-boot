---
title: Packaging
nav_order: 6
---

# Packaging your apps

This page documents hints for buildscripts (`pom.xml`/`build.gradle`) of your app. When in doubt, take a look
at the [example apps](getting-started.md#example-apps).

## Gradle

Vaadin-Boot runs embedded Jetty itself. Therefore, Vaadin-Boot-based apps do not use the Gretty Gradle plugin
and do not package themselves as WAR files - instead the apps are packaged as a Java application:
a zip file with all jar dependencies and a run script.

Simply use the [Gradle Application Plugin](https://docs.gradle.org/current/userguide/application_plugin.html)
to build your app:
```groovy
plugins {
    id 'java'
    id 'application'
    id 'com.vaadin' version '25.1.1' // latest: https://plugins.gradle.org/plugin/com.vaadin
}
application {
    mainClass = "com.yourapp.Main"
}
```

This will cause Gradle to build your app as a zip file with all dependencies and a run script.
Please see the example apps for more details.

The [Vaadin Gradle Plugin](https://vaadin.com/docs/latest/flow/guide/start/gradle)
is used to package all JavaScript stuff into a JavaScript bundle. See the Plugin
home page for more details.

> **Info:** Running `main()` from **Eclipse** or **Visual Studio Code** (both import Gradle
> projects through Buildship) needs Vaadin Boot 13.9 or newer: older versions don't scan
> Buildship's `bin/main` folder and find no routes, see [#42](https://github.com/mvysny/vaadin-boot/issues/42).

## Maven

> **Warning:** With `vaadin-boot` (Jetty) on Vaadin 25.0 to 25.2.8, make sure you have
> re-declared `jakarta.servlet:jakarta.servlet-api` with an explicit `compile` scope, as described in
> [Getting started](getting-started.md#add-the-dependency). Otherwise the assembly plugin resolves runtime
> scope, `jakarta.servlet-api.jar` is missing from `lib/` in the zip (and from any Docker
> image built on it), and the app fails to start. Vaadin 25.2.9 and newer need no workaround.

The [maven-assembly-plugin](https://maven.apache.org/plugins/maven-assembly-plugin/) packages the app the way
Gradle does: a zip file with all jar dependencies in `lib/` and a run script in `bin/`. The
`appassembler-maven-plugin`, which used to generate the run script, is archived; the script is short enough
to keep in your project.

Create the run script, `src/main/scripts/app` (for bash; there is no Windows `.bat` counterpart):
```bash
#!/bin/bash
# The quotes leave lib/* for java to expand: the shell would pass the jars as separate arguments.
# exec: java replaces bash and so receives SIGTERM itself, e.g. from `docker stop`, and shuts down cleanly
exec java -cp "$(dirname "$0")/../lib/*" com.yourapp.Main "$@"
```

Then create the `src/main/assembly/zip.xml` file with the following contents:
```xml
<assembly xmlns="http://maven.apache.org/ASSEMBLY/2.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/ASSEMBLY/2.0.0 http://maven.apache.org/xsd/assembly-2.0.0.xsd">
    <id>zip</id>
    <formats>
        <format>zip</format>
    </formats>
    <includeBaseDirectory>false</includeBaseDirectory>
    <!-- The run script goes to bin/, executable -->
    <fileSets>
        <fileSet>
            <directory>${project.basedir}/src/main/scripts</directory>
            <outputDirectory>bin</outputDirectory>
            <fileMode>0755</fileMode>
        </fileSet>
    </fileSets>
    <!-- The app's jar and its runtime dependencies go to lib/, without Vaadin's development-mode tooling -->
    <dependencySets>
        <dependencySet>
            <outputDirectory>lib</outputDirectory>
            <unpack>false</unpack>
            <useTransitiveFiltering>true</useTransitiveFiltering>
            <excludes>
                <exclude>com.vaadin:vaadin-dev</exclude>
            </excludes>
        </dependencySet>
    </dependencySets>
</assembly>
```

Then configure the plugins in your `pom.xml`:
```xml
<plugins>
    <!-- builds the production JavaScript bundle -->
    <plugin>
        <groupId>com.vaadin</groupId>
        <artifactId>vaadin-maven-plugin</artifactId>
        <version>${vaadin.version}</version>
        <executions>
            <execution>
                <goals>
                    <goal>build-frontend</goal>
                </goals>
            </execution>
        </executions>
    </plugin>
    <!-- creates the "zip" distribution -->
    <plugin>
        <artifactId>maven-assembly-plugin</artifactId>
        <version>3.8.0</version>
        <configuration>
            <descriptors>
                <descriptor>src/main/assembly/zip.xml</descriptor>
            </descriptors>
        </configuration>
        <executions>
            <execution>
                <id>make-assembly</id> <!-- this is used for inheritance merges -->
                <phase>package</phase> <!-- append to the packaging phase. -->
                <goals>
                    <goal>single</goal> <!-- goals == mojos -->
                </goals>
            </execution>
        </executions>
    </plugin>
</plugins>
```

If you start the app from `lib/` without the run script, quote the classpath there too:
`java -cp 'path/to/lib/*' com.yourapp.Main`. Without the quotes the shell expands `lib/*`, and java
takes the second jar for the main class: `Could not find or load main class`.

In a Heroku `Procfile`, start the run script instead: herokuish, which runs the `Procfile` on self-hosted platforms,
evaluates the line twice and expands `lib/*` even in quotes. Add `<format>dir</format>` to the formats in `zip.xml`, which
leaves the unpacked app in `target/`, and pass the JVM options via `JDK_JAVA_OPTIONS`:
```
web: env SERVER_PORT=$PORT JDK_JAVA_OPTIONS=-Xmx200m target/yourapp-1.0-SNAPSHOT-zip/bin/app
```

> **Warning:** Don't run a Jetty-based app via `java -jar` with a `Class-Path` in the jar's manifest: Jetty starts and
> even answers with HTTP 200, but Vaadin's servlet is not deployed and you get a directory listing instead of your app.

You can also use the `exec-maven-plugin` to run your app easily from Maven:
```xml
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.8.0</version>
                <configuration>
                    <mainClass>com.yourapp.Main</mainClass>
                </configuration>
            </plugin>
```
Afterwards you can run your app via `mvn -C exec:java`.

## Production

By default, Vaadin is running in development mode. Vaadin will start a DevServer which detects
changes done in your CSS and JavaScript files and rebuilds the JavaScript bundle automatically.
This is great for development but not fit for production. Please read [Deploying to Production](https://vaadin.com/docs/latest/production)
for more details.

All Vaadin apps follow the following convention when building for production:

* Gradle: build your app with `./gradlew clean build -Pvaadin.productionMode`. Vaadin Gradle Plugin
  will automatically build your app in production mode and package the
  `META-INF/VAADIN/config/flow-build-info.json` token with `"productionMode":true`.
* Maven: build your app with `mvn -C clean package`. The `build-frontend` goal [configured above](#maven) runs in every
  build and packages the same token, so no `production` profile is needed. If your `pom.xml` configures the goal in
  such a profile, as older projects do, add `-Pproduction`.

In both cases, the JavaScript bundle is built at build time as opposed at runtime with devmode.
You can easily verify that your app has been built in production mode:

* When you run the app, Vaadin will log to stdout that it's running in production mode
* The `yourapp.jar/META-INF/VAADIN/config/flow-build-info.json` will say `"productionMode":true`
* There are JavaScript files in `yourapp.jar/META-INF/VAADIN/webapp/VAADIN/build/` (this applies to Vaadin 23+; for Vaadin 14 the file structure is a bit different)
    * Read more at [Vaadin: The missing guide](https://mvysny.github.io/Vaadin-the-missing-guide/), the "production" mode.

[Jetty is perfectly capable](https://www.eclipse.org/jetty/) of running in production as documented
on the Jetty web page. How to run the built app — Docker, systemd, https — is in [Deployment](deployment.md).

### Always-on production mode

If the dev mode isn't working in your dev env, you can enable the 'always-on' production mode:

```java
public class Main {
    public static void main(String[] args) throws Exception {
        System.setProperty("vaadin.productionMode", "true");
        new VaadinBoot().run();
    }
}
```

Make sure to build your app in production mode first, before starting it.
