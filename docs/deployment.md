---
title: Deployment
nav_order: 7
---

# Deployment

Every recipe here starts from the app built in production mode, see [Packaging](packaging.md#production).

## Docker

Packaging your apps as docker images is incredibly easy. We use [Docker Multi-stage builds](https://docs.docker.com/build/building/multi-stage/):

* We initialize the build environment and build the app in one docker image;
* We copy the result app to a new image and throw away the build environment completely, to not clutter our production image.

Example `Dockerfile` for a Gradle-based app (requires Docker BuildKit, which is default on modern Docker):
```dockerfile
# The "Build" stage. Copies the entire project into the container, into the /app/ folder, and builds it.
FROM --platform=$BUILDPLATFORM eclipse-temurin:21 AS builder
COPY . /app/
WORKDIR /app/
# Cache mounts reuse Gradle and Vaadin (node/npm) caches across builds — major rebuild speedup.
RUN --mount=type=cache,target=/root/.gradle \
    --mount=type=cache,target=/root/.vaadin \
    ./gradlew clean build -Pvaadin.productionMode --no-daemon --info --stacktrace -x test
WORKDIR /app/build/distributions/
RUN tar xvf *.tar
# At this point the unpacked app (run script + jars) sits in /app/build/distributions/<rootProject-name>-<version>/

# The "Run" stage. Start with a clean image, and copy over just the app itself, omitting gradle, npm and any intermediate build files.
FROM eclipse-temurin:21
COPY --from=builder /app/build/distributions/*/ /app/
WORKDIR /app/bin
EXPOSE 8080
# Exec form so that SIGTERM from `docker stop` reaches the JVM and graceful shutdown runs.
ENTRYPOINT ["./app"]
```

You then run the following commands from terminal: first one will build the docker image, the second one will run your app in Docker:

```bash
$ docker build --no-cache -t test/yourapp:latest .
$ docker run --rm -ti -p8080:8080 test/yourapp
```

Please find the `Dockerfile` in each of the [example apps](getting-started.md#example-apps).

### Docker + Vaadin Pro

To use paid Vaadin Pro components you'll need an [offline server key (Vaadin License key)](https://vaadin.com/docs/latest/configuration/licenses).
You can then pass the key to the `docker build` via the means of Docker build-args:

1. Add the following to your `Dockerfile`: `ARG offlinekey`; `ENV VAADIN_OFFLINE_KEY=$offlinekey`
2. Build the app with `$ docker build --no-cache -t test/yourapp:latest --build-arg offlinekey='eyJra.....the_very_long_1600_character_offline_key_text_blob' .`

## https/ssl

Vaadin Boot doesn't support https at the moment. The usual setup is to have Nginx unwrap ssl and pass it through to
a Boot app listening for http on localhost. The reason is that you can safely restart Nginx when there's a need to apply
new certificate. There are manuals on the interwebs on:

* how to have Nginx automatically poll in newest Let's Encrypt certificates and apply them automatically;
* how to unwrap https and pass it over to a http port

In short, here are brief steps to setup Nginx+[Let's Encrypt](https://letsencrypt.org/) on Ubuntu machine:

* First, make sure your Vaadin Boot project is listening on localhost only. This will ensure that all requests will go through Nginx.
* Then, remove the default site: `sudo rm /etc/nginx/sites-enabled/default`
* Then write your own `/etc/nginx/sites-enabled/yourapp`, something like this:

```nginx
server {
  location / {
    proxy_pass http://localhost:8080/;
    # proxy_cookie_path / /foo; # use this if you mount your app to `location /foo/`
    proxy_cookie_domain localhost $host;
  }
}
```

Reload nginx configuration (`sudo systemctl reload nginx.service`) and verify that you can access your app
via `http://yourserver`.

Then follow [Let's Encrypt's getting started](https://letsencrypt.org/getting-started/); the [command-line certbot
instructions for Ubuntu](https://certbot.eff.org/instructions?ws=nginx&os=ubuntufocal) worked the best for me.
`sudo certbot --nginx` will download the certificates and will modify your nginx config file to use the certificates
and to automatically redirect from http to https. It will also install itself to cron, to auto-refresh the certificate.

## Running as a systemd service in Linux

Running your Vaadin Boot app as a service in Linux under systemd is very easy. Make sure to build the app in production mode first.
Then, create a new user (for example `myappuser`) which will run the app, and unpack the app into that user home folder.
Then, create a file named `/etc/systemd/system/myapp.service` (replace `myapp` with your app name) with the following contents:

```ini
[Unit]
Description=MyApp
After=network.target
StartLimitIntervalSec=0

[Service]
Type=simple
Restart=always
RestartSec=1
User=myappuser
ExecStart=/home/myappuser/app/bin/app
# Environment=JAVA_HOME=/home/myappuser/jdks/temurin-21

[Install]
WantedBy=multi-user.target
```

* `ExecStart` points to the shell script running your app. For example, when building `vaadin-boot-example-gradle`,
  the shell script is revealed when you unzip `build/distributions/vaadin-boot-example-gradle.zip`.
* Optionally uncomment the `Environment` line and specify a different JVM for the app.

Done. Run:

* `sudo systemctl start myapp` to start the app
* `sudo systemctl status myapp` to see the app's status and log
* `sudo systemctl enable myapp` to make the app survive machine restart
* `sudo journalctl -u myapp` to see the app's log
* `sudo systemctl stop myapp` to stop the app
