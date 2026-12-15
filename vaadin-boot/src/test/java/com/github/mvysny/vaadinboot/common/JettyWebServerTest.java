package com.github.mvysny.vaadinboot.common;

import com.github.mvysny.vaadinboot.VaadinBoot;
import org.eclipse.jetty.ee10.webapp.MetaInfConfiguration;
import org.eclipse.jetty.ee10.webapp.WebAppContext;
import org.eclipse.jetty.util.resource.Resource;
import org.eclipse.jetty.util.resource.URLResourceFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class JettyWebServerTest {
    @Test
    public void testFixClasspath() {
        final String cp = System.getProperty("java.class.path");
        try {
            // test crazy classpaths
            System.setProperty("java.class.path", File.pathSeparator);
            JettyWebServer.fixClasspath();
            assertEquals("", System.getProperty("java.class.path"));
            System.setProperty("java.class.path", "a" + File.pathSeparator + "b" + File.pathSeparator + "c");
            JettyWebServer.fixClasspath();
            assertEquals("", System.getProperty("java.class.path"));
            System.setProperty("java.class.path", File.pathSeparator + "a" + File.pathSeparator + "b" + File.pathSeparator + "c" + File.pathSeparator);
            JettyWebServer.fixClasspath();
            assertEquals("", System.getProperty("java.class.path"));

            // classpath with existing entry
            System.setProperty("java.class.path", File.pathSeparator + "src/main/java" + File.pathSeparator);
            JettyWebServer.fixClasspath();
            assertEquals("src/main/java", System.getProperty("java.class.path"));

            // filters out non-existing entries
            System.setProperty("java.class.path", File.pathSeparator + "src/main/java" + File.pathSeparator + "nonexisting");
            JettyWebServer.fixClasspath();
            assertEquals("src/main/java", System.getProperty("java.class.path"));
        } finally {
            System.setProperty("java.class.path", cp);
        }
    }

    @Test
    public void smokeFindWebRoot() throws Exception {
        assertNotNull(JettyWebServer.findWebRoot(new URLResourceFactory()));
    }

    private static final List<String> MAIN_OUTPUT = List.of("target/classes", "build/classes/java/main",
            "build/classes/kotlin/main", "build/resources/main", "build/classes/java/integrationTest", "bin/main",
            "out/production/classes", "out/production/mymod", "custom-output");
    private static final List<String> TEST_OUTPUT = List.of("target/test-classes", "build/classes/java/test",
            "build/classes/kotlin/test", "build/resources/test", "bin/test", "out/test/classes", "out/test/mymod");

    @Test
    public void scansEveryFolderButTestOutput(@TempDir Path project) throws Exception {
        assertEquals(new HashSet<>(MAIN_OUTPUT), scannedFolders(new VaadinBoot(), project));
    }

    @Test
    public void scanTestClasspathScansTestOutputToo(@TempDir Path project) throws Exception {
        final Set<String> expected = new HashSet<>(MAIN_OUTPUT);
        expected.addAll(TEST_OUTPUT);
        assertEquals(expected, scannedFolders(new VaadinBoot().scanTestClasspath(), project));
    }

    /**
     * Puts {@link #MAIN_OUTPUT} and {@link #TEST_OUTPUT} under {@code project} on the classpath, ahead of the real
     * one, and returns the folders Jetty selects for scanning, relative to {@code project}. Also checks that Jetty
     * still selects the jars.
     */
    private static Set<String> scannedFolders(VaadinBoot boot, Path project) throws Exception {
        final List<String> classpath = new ArrayList<>();
        for (String folder : Stream.concat(MAIN_OUTPUT.stream(), TEST_OUTPUT.stream()).toList()) {
            classpath.add(Files.createDirectories(project.resolve(folder)).toString());
        }
        final String cp = System.getProperty("java.class.path");
        try {
            System.setProperty("java.class.path", String.join(File.pathSeparator, classpath) + File.pathSeparator + cp);
            final JettyWebServer s = new JettyWebServer();
            s.configure(boot);
            final WebAppContext ctx = s.getContext();
            new MetaInfConfiguration().findAndFilterContainerPaths(ctx);
            final List<Path> scanned = ctx.getMetaData().getContainerResources().stream().map(Resource::getPath).toList();

            final Path junitJar = Path.of(Test.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            assertTrue(scanned.contains(junitJar), () -> "jars must be scanned: " + scanned);
            return scanned.stream()
                    .filter(it -> it.startsWith(project))
                    .map(it -> project.relativize(it).toString().replace(File.separatorChar, '/'))
                    .collect(Collectors.toSet());
        } finally {
            System.setProperty("java.class.path", cp);
        }
    }
}
