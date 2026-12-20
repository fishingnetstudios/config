package io.github.fishingnetstudios.config.configdoc.cli;

import java.io.IOException;
import java.io.PrintStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.CodeSigner;
import java.security.CodeSource;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.signature.SignatureReader;
import org.objectweb.asm.signature.SignatureVisitor;

/** Loads application classes with optional core relocation and missing field type recovery. */
final class RelocatedCoreLoader extends URLClassLoader {
  private static final String STANDARD = CliRequest.STANDARD_PACKAGE.replace('.', '/') + "/";
  private final String relocated;

  private final boolean allowMissingTypes;
  private final PrintStream diagnostics;
  // URLClassLoader's non-parallel subclass serializes calls to findClass.
  private final Map<String, Integer> fieldTypes = new HashMap<>();
  private final Set<String> hierarchyTypes = new HashSet<>();
  private final Set<Class<?>> unresolvedTypes = new HashSet<>();

  RelocatedCoreLoader(
      URL[] urls,
      ClassLoader parent,
      String corePackage,
      boolean allowMissingTypes,
      PrintStream diagnostics) {
    super(urls, parent);
    this.allowMissingTypes = allowMissingTypes;
    this.diagnostics = diagnostics;
    relocated = corePackage.replace('.', '/') + "/";
  }

  synchronized boolean isUnresolved(Class<?> type) {
    return unresolvedTypes.contains(type);
  }

  @Override
  protected Class<?> findClass(String name) throws ClassNotFoundException {
    String path = name.replace('.', '/') + ".class";
    URL resource = findResource(path);
    if (resource == null) return missingClass(name);
    boolean remap = !relocated.equals(STANDARD) && !path.startsWith(relocated);
    if (!remap && !allowMissingTypes) return super.findClass(name);
    try {
      var connection = resource.openConnection();
      connection.setUseCaches(false);
      byte[] bytes;
      try (var stream = connection.getInputStream()) {
        bytes = stream.readAllBytes();
      }

      ClassReader reader = new ClassReader(bytes);
      byte[] mapped = null;
      if (remap) {
        ClassWriter writer = new ClassWriter(reader, 0);
        CoreRemapper mapper = new CoreRemapper();
        reader.accept(new ClassRemapper(writer, mapper), 0);
        if (mapper.changed) mapped = writer.toByteArray();
      }
      if (allowMissingTypes) indexFieldTypes(mapped == null ? reader : new ClassReader(mapped));
      if (mapped == null) return super.findClass(name);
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

  private Class<?> missingClass(String name) throws ClassNotFoundException {
    String internalName = name.replace('.', '/');
    Integer arity = fieldTypes.get(internalName);
    if (!allowMissingTypes
        || arity == null
        || hierarchyTypes.contains(internalName)
        || internalName.startsWith("java/")
        || internalName.startsWith("jdk/")
        || internalName.startsWith(STANDARD)
        || internalName.startsWith(relocated)) {
      return super.findClass(name);
    }

    String signature = null;
    if (arity > 0) {
      StringBuilder generic = new StringBuilder("<");
      for (int i = 0; i < arity; i++) generic.append("T").append(i).append(":Ljava/lang/Object;");
      signature = generic.append(">Ljava/lang/Object;").toString();
    }
    ClassWriter writer = new ClassWriter(0);
    writer.visit(
        Opcodes.V11,
        Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER,
        internalName,
        signature,
        "java/lang/Object",
        null);
    writer.visitEnd();
    byte[] bytes = writer.toByteArray();
    Class<?> placeholder = defineClass(name, bytes, 0, bytes.length);
    unresolvedTypes.add(placeholder);
    diagnostics.println("Warning: missing field type " + name + "; omitting its schema");
    return placeholder;
  }

  private void indexFieldTypes(ClassReader reader) {
    if (reader.getSuperName() != null) requireHierarchyType(reader.getSuperName());
    for (String type : reader.getInterfaces()) requireHierarchyType(type);
    reader.accept(
        new ClassVisitor(Opcodes.ASM9) {
          @Override
          public FieldVisitor visitField(
              int access, String name, String descriptor, String signature, Object value) {
            Type type = Type.getType(descriptor);
            if (type.getSort() == Type.ARRAY) type = type.getElementType();
            if (type.getSort() == Type.OBJECT) fieldTypes.putIfAbsent(type.getInternalName(), 0);
            if (signature != null) new SignatureReader(signature).acceptType(new FieldSignature());
            return null;
          }
        },
        ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
  }

  private void requireHierarchyType(String internalName) {
    hierarchyTypes.add(internalName);
    Class<?> loaded = findLoadedClass(internalName.replace('/', '.'));
    if (unresolvedTypes.contains(loaded)) {
      throw new NoClassDefFoundError("Missing superclass or interface " + internalName);
    }
  }

  private final class FieldSignature extends SignatureVisitor {
    private String name;
    private int arity;

    FieldSignature() {
      super(Opcodes.ASM9);
    }

    @Override
    public void visitClassType(String type) {
      name = type;
    }

    @Override
    public void visitInnerClassType(String type) {
      recordType();
      name += "$" + type;
      arity = 0;
    }

    @Override
    public void visitTypeArgument() {
      arity++;
    }

    @Override
    public SignatureVisitor visitTypeArgument(char wildcard) {
      arity++;
      return new FieldSignature();
    }

    @Override
    public SignatureVisitor visitArrayType() {
      return this;
    }

    @Override
    public void visitEnd() {
      recordType();
    }

    private void recordType() {
      fieldTypes.merge(name, arity, Math::max);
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
