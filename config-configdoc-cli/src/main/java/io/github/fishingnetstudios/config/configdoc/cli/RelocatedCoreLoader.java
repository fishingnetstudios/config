package io.github.fishingnetstudios.config.configdoc.cli;

import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.CodeSigner;
import java.security.CodeSource;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/** Restores references to bundled core types when loading classes from a shaded application. */
final class RelocatedCoreLoader extends URLClassLoader {
  private static final String STANDARD = CliRequest.STANDARD_PACKAGE.replace('.', '/') + "/";
  private final String relocated;

  RelocatedCoreLoader(URL[] urls, ClassLoader parent, String corePackage) {
    super(urls, parent);
    relocated = corePackage.replace('.', '/') + "/";
  }

  @Override
  protected Class<?> findClass(String name) throws ClassNotFoundException {
    String path = name.replace('.', '/') + ".class";
    URL resource = findResource(path);
    if (resource == null || path.startsWith(relocated)) return super.findClass(name);
    try {
      var connection = resource.openConnection();
      connection.setUseCaches(false);
      byte[] bytes;
      try (var stream = connection.getInputStream()) {
        bytes = stream.readAllBytes();
      }

      ClassReader reader = new ClassReader(bytes);
      ClassWriter writer = new ClassWriter(reader, 0);
      CoreRemapper mapper = new CoreRemapper();
      reader.accept(new ClassRemapper(writer, mapper), 0);
      if (!mapper.changed) return super.findClass(name);
      byte[] mapped = writer.toByteArray();
      URL source =
          connection instanceof JarURLConnection
              ? ((JarURLConnection) connection).getJarFileURL()
              : new URL(resource, "../".repeat(name.split("\\.").length - 1));
      return defineClass(
          name, mapped, 0, mapped.length, new CodeSource(source, (CodeSigner[]) null));
    } catch (IOException e) {
      throw new ClassNotFoundException("Cannot read " + name + " from " + resource, e);
    }
  }

  private final class CoreRemapper extends Remapper {
    boolean changed;

    CoreRemapper() {
      super(Opcodes.ASM9);
    }

    @Override
    public String map(String internalName) {
      if (!internalName.startsWith(relocated)) return internalName;
      String original = STANDARD + internalName.substring(relocated.length());
      if (getParent().getResource(original + ".class") == null) return internalName;
      changed = true;
      return original;
    }
  }
}
