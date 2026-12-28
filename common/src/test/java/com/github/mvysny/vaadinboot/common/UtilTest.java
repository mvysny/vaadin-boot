package com.github.mvysny.vaadinboot.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {
  @Test
  public void toFileDecodesPath(@TempDir Path dir) throws Exception {
    for (String name : new String[]{"plain", "with space", "a+b", "100%", "a%20b", "příliš"}) {
      final File file = dir.resolve(name).toFile();
      assertEquals(file, Util.toFile(file.toURI().toURL()));
    }
  }

  @Test
  @SuppressWarnings("deprecation") // File.toURL() doesn't encode the path
  public void toFileAcceptsUnencodedUrl(@TempDir Path dir) throws Exception {
    final File file = dir.resolve("with space").toFile();
    assertEquals(file, Util.toFile(file.toURL()));
  }

  @Test
  public void toFileReturnsNullForNonFileUrl() throws Exception {
    assertNull(Util.toFile(URI.create("https://vaadin.com/foo").toURL()));
  }

  @Test
  public void findResourcesJarInFolderWithSpace(@TempDir Path dir) throws Exception {
    final Path jar = Files.createFile(Files.createDirectory(dir.resolve("my app")).resolve("app.jar"));
    final URL webRoot = URI.create("jar:" + jar.toUri() + "!/webapp").toURL();
    assertEquals(jar.toFile(), Env.findResourcesJarOrFolder(webRoot));
  }
}
