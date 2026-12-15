---
title: Servlets & REST
nav_order: 4
---

# Servlets & REST

## REST via Javalin

We recommend using [Javalin](https://javalin.io) for simplicity reasons. Use Javalin 7.x —
Javalin brings its own Jetty, which the exclusions below strip so that the container Vaadin-Boot
starts is the only one on the classpath.

Add Javalin to your build script:
```kotlin
    implementation("io.javalin:javalin:7.3.0") {
        exclude(group = "org.eclipse.jetty")
        exclude(group = "org.eclipse.jetty.ee10")
        exclude(group = "org.eclipse.jetty.ee10.websocket")
        exclude(group = "org.eclipse.jetty.websocket")
        exclude(group = "com.fasterxml.jackson.core")
    }
```

Then add the following class to your project:
```java
@WebServlet(name = "MyJavalinServlet", urlPatterns = {"/rest/*"})
public class MyJavalinServlet extends HttpServlet {
    private final Servlet javalin = Javalin.create(config ->
                    config.routes.get("/rest", ctx -> ctx.result("Hello!")))
            .javalinServlet();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        javalin.service(req, resp);
    }
}
```

Vaadin-Boot will automatically discover the servlet and initialize it properly. To test, you can run

```bash
$ curl -v localhost:8080/rest
```

Testing: follow this example, to only initialize the REST servlet (no need to initialize the Vaadin servlet as well):
```kotlin
class MyJavalinServletTest {
    private var server: Server? = null

    @BeforeEach
    fun startJetty() {
        val ctx = WebAppContext()
        ctx.baseResource = EmptyResource()
        ctx.addServlet(MyJavalinServlet::class.java, "/rest/*")
        server = Server(30123)
        server!!.handler = ctx
        server!!.start()
    }

    @AfterEach
    fun stopJetty() {
        server?.stop()
    }

    @Test
    fun testRest() {
        assertEquals("Hello!", URI("http://localhost:30123/rest").toURL().readText())
    }
}

// Jetty 12 removed EmptyResource.INSTANCE; supply a minimal stand-in so WebAppContext is happy.
class EmptyResource : Resource() {
    override fun getPath(): Path? = null
    override fun isDirectory(): Boolean = true
    override fun isReadable(): Boolean = true
    override fun getURI(): URI? = null
    override fun getName(): String = "EmptyResource"
    override fun getFileName(): String? = null
    override fun resolve(subUriPath: String?): Resource? = null
}
```

A working version of this test ships with the repo at [`testapp-kotlin/src/test/kotlin/com/example/MyJavalinServletTest.kt`](https://github.com/mvysny/vaadin-boot/blob/main/testapp-kotlin/src/test/kotlin/com/example/MyJavalinServletTest.kt), including imports.
The test above starts Jetty, so it only works with `vaadin-boot`; with `vaadin-boot-tomcat`, start the REST servlet in an embedded Tomcat instead, as
[`testapp-kotlin-tomcat/src/test/kotlin/com/example/MyJavalinServletTest.kt`](https://github.com/mvysny/vaadin-boot/blob/main/testapp-kotlin-tomcat/src/test/kotlin/com/example/MyJavalinServletTest.kt) does.

## Adding more servlets

The simplest way is to add the `@WebServlet` annotation to your servlet - it will be auto-discovered
by the embedded container (both Jetty and Tomcat). Please see the [Javalin example](#rest-via-javalin) above for more details.

## Overriding Vaadin servlet

Simply introduce a class into your project which extends `VaadinServlet`, then add any necessary annotations,
for example:

```java
@WebServlet(name = "myservlet", urlPatterns = {"/*"}, initParams = @WebInitParam(name = "foo", value = "bar"))
class MyServlet extends VaadinServlet {}
```

By default, Vaadin's `ServletDeployer` will auto-register `VaadinServlet` but it will skip
this kind of registration if there's already another servlet inheriting from `VaadinServlet`.
