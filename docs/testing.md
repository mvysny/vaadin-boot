---
title: Testing
nav_order: 8
---

# Testing

It is very easy to test Vaadin-based apps. We will test using [Karibu-Testing](https://github.com/mvysny/karibu-testing/).
The browserless testing technique has numerous advantages over testing in a browser: you don't have to start the browser,
and you don't have to start Jetty to test your app:

```java
public class MainViewTest {
    @NotNull
    private static final Routes routes = new Routes().autoDiscoverViews("com.example");

    @BeforeAll
    public static void setupApp() {
        // initializes your services
        new Bootstrap().contextInitialized(null);
    }

    @AfterAll
    public static void tearDownApp() {
        // stops your services
        new Bootstrap().contextDestroyed(null);
    }

    @BeforeEach
    public void setupVaadin() {
        // Fakes Vaadin so that you can navigate in your app straight from your test code
        MockVaadin.setup(routes);
    }

    @AfterEach
    public void tearDownVaadin() {
        // Removes all Vaadin fake objects
        MockVaadin.tearDown();
    }

    @Test
    public void smoke() {
        UI.getCurrent().navigate(MainView.class);
        _assertOne(MainView.class);
        assertTrue(Bootstrap.initialized);
        _click(_get(Button.class, spec -> spec.withCaption("Click Me")));
    }
}
```

`Bootstrap` is the `@WebListener` from [Initializing your apps](development.md#initializing-your-apps).
To test a REST servlet, see [Servlets & REST](servlets.md#rest-via-javalin).

Please see [Karibu-Testing](https://github.com/mvysny/karibu-testing/) documentation for
further details.
