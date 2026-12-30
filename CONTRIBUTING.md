# Contributing

Thank you so much for making the library better.
Please feel free to open bug reports to discuss new features; PRs are welcome as well :)

## Tests

Uses JUnit. Simply run `./gradlew test` to run all tests.

There are system tests which run all apps and test that:
1. The app is up and responds 200 OK on localhost:8080 with Vaadin index page
2. The REST endpoints work correctly.
3. The app shuts down cleanly via Enter.

To run the tests:

```bash
$ ./test/system.rb
```

If port 8080 is taken, pick another one: `SERVER_PORT=18080 ./test/system.rb`.

### Manual Tests

Make sure to test the Boot with all example apps, especially the Enter/CTRL+C handling:

1. Run `./gradlew` to clean up any Vaadin production build leftovers
2. Run the `Main` class as a traditional `main()` from Intellij and test that Enter shuts down the app correctly.
3. Run `./gradlew clean build testapp:run -Pvaadin.productionMode` and test that CTRL+C kills the app
4. Run `./gradlew clean build testapp-kotlin:run -Pvaadin.productionMode` and test that CTRL+C kills the app
   * Test both Vaadin UI by opening [http://localhost:8080](http://localhost:8080) in your browser, and also REST via `curl http://localhost:8080/rest`
5. Unzip `testapp/build/distributions/testapp-*.zip`, then run it and test that both CTRL+C and Enter correctly shuts down the app.

## Documentation

The user manual is in `docs/`, published to [mvysny.github.io/vaadin-boot](https://mvysny.github.io/vaadin-boot/)
by `.github/workflows/pages.yml` on every push to `main` that touches `docs/`. It's plain Markdown built by
Jekyll with the [Just the Docs](https://just-the-docs.com/) theme; link between pages as `configuration.md#anchor`,
which works both on GitHub and on the site. To preview it locally (needs Ruby 3.3+):

```bash
$ cd docs
$ bundle install
$ bundle exec jekyll serve
```

then open [http://localhost:4000/vaadin-boot/](http://localhost:4000/vaadin-boot/).

The project icon lives in `docs/assets/images/`: `vaadin-boot-icon.svg`, plus `vaadin-boot-icon-16.svg`, the same
mark redrawn on the 16 px pixel grid. `docs/favicon.ico` holds three PNG frames rendered from them: the 16 px one
from `vaadin-boot-icon-16.svg`, the 32 and 48 px ones from `vaadin-boot-icon.svg`.

# Releasing

To release the library to Maven Central:

1. Run system tests: `./test/system.rb`
2. Edit `build.gradle.kts` and remove `-SNAPSHOT` in the `version=` stanza, e.g. "1.2.13"
3. Bump the version in the install snippets to match the release: the quick start in `README.md`, and the Gradle and Maven snippets in `docs/getting-started.md`
4. Run `./gradlew clean build publish closeAndReleaseStagingRepositories`
5. (Optional) watch [Maven Central Publishing Deployments](https://central.sonatype.com/publishing/deployments) as the deployment is published.
6. Commit with the commit message of simply being the version being released, e.g. "1.2.13"
7. git tag the commit with the same tag name as the commit message above, e.g. `1.2.13`
8. `git push`, `git push --tags`
9. Add the `-SNAPSHOT` back to the `version=` while increasing the version to something which will be released in the future,
   e.g. 1.2.14-SNAPSHOT, then commit with the commit message "1.2.14-SNAPSHOT" and push.
