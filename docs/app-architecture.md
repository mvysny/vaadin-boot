---
title: Architecture tips
nav_order: 9
---

# Architecture tips

The ideas here are taken from [My Favorite Vaadin Architecture](https://mvysny.github.io/my-favorite-vaadin-architecture/)
article.

## Accessing SQL database

The easiest way to access a SQL database is to use [jdbi-orm](https://gitlab.com/mvysny/jdbi-orm)
which provides a full-blown CRUD (Create/Update/Delete) bean editing and to-database mapping.
For a working example please take a look at [jdbi-orm-vaadin-crud-demo](https://github.com/mvysny/jdbi-orm-vaadin-crud-demo).

To initialize the library and use an in-memory database for quick prototyping, create a `Bootstrap` class
as described in [Initializing your apps](development.md#initializing-your-apps), then initialize JDBI there:
```java
@WebListener
public class Bootstrap implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent servletContextEvent) {
        final HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        hikariConfig.setMinimumIdle(0);
        JdbiOrm.setDataSource(new HikariDataSource(hikariConfig));

        jdbi().useHandle(handle -> handle.createUpdate("create table if not exists Person (\n" +
                "                id bigint primary key auto_increment,\n" +
                "                name varchar not null,\n" +
                "                age integer not null,\n" +
                "                dateOfBirth date,\n" +
                "                created timestamp,\n" +
                "                modified timestamp,\n" +
                "                alive boolean,\n" +
                "                maritalStatus varchar" +
                ")").execute());

        System.out.println(Person.dao.findAll());
    }

    @Override
    public void contextDestroyed(ServletContextEvent servletContextEvent) {
        JdbiOrm.destroy();
    }
}
```

To create more tables and entities, please see [jdbi-orm](https://gitlab.com/mvysny/jdbi-orm) documentation.

When the database grows bigger, it's much better to use [flyway](https://flywaydb.org/) database
migration tool to update your database schema automatically on every app startup. Please
see [jdbi-orm-vaadin-crud-demo](https://github.com/mvysny/jdbi-orm-vaadin-crud-demo) for an example.
Generally you should run Flyway on app startup from your `Bootstrap` class, to automatically upgrade the database.
Then, place the migration scripts to the `src/main/resources/db/migration` folder.

Note that the tests will also bootstrap the database. This way you don't have to waste
your time mocking/faking data loading code - instead you can test the application as-is since
you'll have everything up-and-running, including services and the database.

## Services

The Entity DAO should only contain code which makes database queries easier - it should not
contain any business code. For that it's best to create a service layer in the SOA (Service Oriented Architecture) fashion,
thus creating a three-tiered application:

* First tier, the web browser
* Second tier, the server-side business logic
* Third tier, the database, entities, DAOs

The simplest way is to create a `Services` class with a bunch of static getters, each returning
the service instance. The advantages are that the IDE autocompletion works perfectly, the lookup is simple and fast,
and are in full control how the services are instantiated - e.g. you can add a special flag for testing and
then create a different set of services for testing if need be. It's really simple to also create stateful services:

```java
public class MyService {
    public String sayHello() {
        return "Hello, " + Person.dao.findFirst();
    }
}

public class MyStatefulService implements Serializable {
    private Person loggedInUser;
    public void login(String username, String password) {
        final Person person = Person.dao.findByName(username);
        person.verifyPassword(password);
        loggedInUser = person;
    }
}

public class Services {
    public static MyService getMyService() {
        return new MyService();
    }

    public static MyStatefulService getMyStatefulService() {
        MyStatefulService service = VaadinSession.getCurrent().getAttribute(MyStatefulService.class);
        if (service == null) {
            service = new MyStatefulService();
            VaadinSession.getCurrent().setAttribute(MyStatefulService.class, service);
        }
        return service;
    }
}
```

## Security/Authentication/Authorization

See [Vaadin Simple Security](https://github.com/mvysny/vaadin-simple-security) for guides
and example projects on how to add security simply to your Vaadin-Boot-based app.

## Localization/Internationalization (l10n/i18n)

Simply use a Java ResourceBundle-based localization and the static `tr()` function
to localize your apps. Please find more at [Vaadin Localization](https://mvysny.github.io/vaadin-localization/).

## Application configuration

To configure your app, simply read a config file from the filesystem, e.g. `/etc/your-app/config.toml`.
We recommend to use [TOML](https://toml.io) file via the [tomlj](https://github.com/tomlj/tomlj) parser,
but any of the following will do as well:

* JSON file from `/etc/your-app/config.json` via [Gson](https://github.com/google/gson)
* YAML file via [SnakeYAML](https://github.com/snakeyaml/snakeyaml)

You read the config file directly to a Java bean. If the file doesn't exist, you can notify the user and use a default
config file, or you may throw an exception if the configuration file is required.

You can also use a standard Java validation (or your own `validate()` methods) to validate the values in
the beans. You probably already have Hibernate Validator on your classpath since you're probably using
`BeanValidationBinder` (or validation in jdbi-orm): you can reuse Hibernate Validator to validate your config classes as well:

```java
Validation.buildDefaultValidatorFactory().getValidator().validate(yourConfigBean);
```

You can load the configuration either in your Bootstrap `@WebListener`, or in your `main()`
function, before vaadin-boot runs your app. If you use the latter way, you can configure Vaadin Boot
itself - the port it's running, the context root, etc. Vaadin Boot will never introduce
config loading itself - every app has different needs, and one unifying solution would lead to terrible complexity.
