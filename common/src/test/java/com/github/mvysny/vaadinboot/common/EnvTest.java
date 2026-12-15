package com.github.mvysny.vaadinboot.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class EnvTest {

  @Test
  public void flowBuildInfoJsonParsing() {
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\": true}"));
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":true}"));
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":\ntrue}"));
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\": true,\"foo\":\"bar\"}"));
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":true,\"foo\":\"bar\"}"));
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":\ntrue,\"foo\":\"bar\"}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\": false}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":false}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":\nfalse}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\": false, \"foo\":true}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":false, \"foo\":true}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{\"productionMode\":\nfalse, \"foo\":true}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("{}"));
    assertFalse(Env.flowBuildInfoJsonContainsProductionModeTrue("invalid json"));
    assertTrue(Env.flowBuildInfoJsonContainsProductionModeTrue(
        "{ \"productionMode\" : true, \n\"eagerServerLoad\" : false, \n\"react.enable\" : true, \n\"applicationIdentifier\" : \"app-744cac70c6fae7de4d924e4d434cc3a64c190ddc3ad2fdaa7f7fd2465ea8a08d\" \n}"));
  }

  @Test
  public void smokeFindWebRoot() throws Exception {
    assertNotNull(Env.findWebRoot());
  }

  private static final List<String> MAIN_OUTPUT = List.of("target/classes", "build/classes/java/main",
      "build/classes/kotlin/main", "build/resources/main", "build/classes/java/integrationTest", "bin/main",
      "out/production/classes", "out/production/mymod", "custom-output");
  private static final List<String> TEST_OUTPUT = List.of("target/test-classes", "build/classes/java/test",
      "build/classes/kotlin/test", "build/resources/test", "bin/test", "out/test/classes", "out/test/mymod");

  @Test
  public void findClassesJarOrFolderSkipsTestOutput(@TempDir Path project) throws Exception {
    assertEquals(new HashSet<>(MAIN_OUTPUT), findClassesJarOrFolder(project, false));
  }

  @Test
  public void findClassesJarOrFolderWithTestOutput(@TempDir Path project) throws Exception {
    final Set<String> expected = new HashSet<>(MAIN_OUTPUT);
    expected.addAll(TEST_OUTPUT);
    assertEquals(expected, findClassesJarOrFolder(project, true));
  }

  /**
   * Puts {@link #MAIN_OUTPUT} and {@link #TEST_OUTPUT} under {@code project} on the classpath and returns what
   * {@link Env#findClassesJarOrFolder} finds, relative to {@code project}.
   */
  private static Set<String> findClassesJarOrFolder(Path project, boolean includeTestOutput) throws IOException {
    assertTrue(Env.isDevelopmentEnvironment, "run the test from a folder with build.gradle.kts");
    final List<String> classpath = new ArrayList<>();
    for (String folder : Stream.concat(MAIN_OUTPUT.stream(), TEST_OUTPUT.stream()).toList()) {
      classpath.add(Files.createDirectories(project.resolve(folder)).toString());
    }
    final String cp = System.getProperty("java.class.path");
    try {
      System.setProperty("java.class.path", String.join(File.pathSeparator, classpath));
      return Env.findClassesJarOrFolder(Env.findWebRoot(), includeTestOutput).stream()
          .map(it -> project.relativize(it.toPath()).toString().replace(File.separatorChar, '/'))
          .collect(Collectors.toSet());
    } finally {
      System.setProperty("java.class.path", cp);
    }
  }
}
