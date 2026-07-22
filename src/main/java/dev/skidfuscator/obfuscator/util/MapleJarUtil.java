package dev.skidfuscator.obfuscator.util;

import com.esotericsoftware.asm.Type;
import com.googlecode.d2j.node.DexFileNode;
import com.googlecode.d2j.reader.DexFileReader;
import dev.skidfuscator.obfuscator.Skidfuscator;
import dev.skidfuscator.obfuscator.creator.SkidASMFactory;
import dev.skidfuscator.obfuscator.creator.SkidFlowGraphDumper;
import dev.skidfuscator.obfuscator.creator.SkidLibASMFactory;
import dev.skidfuscator.obfuscator.io.dex.DexJarDownloader;
import dev.skidfuscator.obfuscator.phantom.jphantom.PhantomJarDownloader;
import dev.skidfuscator.obfuscator.phantom.jphantom.PhantomResolvingJarDumper;
import lombok.SneakyThrows;
import org.mapleir.app.service.ClassTree;
import org.mapleir.asm.ClassNode;
import org.mapleir.deob.PassGroup;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodTooLargeException;
import org.objectweb.asm.commons.ClassRemapper;
import org.topdank.byteengineer.commons.asm.ASMFactory;
import org.topdank.byteengineer.commons.data.JarClassData;
import org.topdank.byteengineer.commons.data.JarInfo;
import org.topdank.byteio.in.MultiJarDownloader;
import org.topdank.byteio.in.SingleJarDownloader;
import org.topdank.byteio.in.SingleJmodDownloader;

import java.io.*;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

/**
 * @author Ghast
 * @since 12/12/2020
 * HideMySkewnessCheckObfuscator © 2020
 */
public class MapleJarUtil {

    public MapleJarUtil() {
    }

    public static byte[] filterEmptyTryCatch(byte[] bytes) {
        org.objectweb.asm.ClassReader cr = new org.objectweb.asm.ClassReader(bytes);
        org.objectweb.asm.tree.ClassNode cleanNode = new org.objectweb.asm.tree.ClassNode();
        cr.accept(cleanNode, 0);

        boolean modified = false;
        for (org.objectweb.asm.tree.MethodNode mn : cleanNode.methods) {
            if (mn.tryCatchBlocks != null) {
                java.util.Iterator<org.objectweb.asm.tree.TryCatchBlockNode> it = mn.tryCatchBlocks.iterator();
                while (it.hasNext()) {
                    org.objectweb.asm.tree.TryCatchBlockNode tc = it.next();
                    int startIdx = mn.instructions.indexOf(tc.start);
                    int endIdx = mn.instructions.indexOf(tc.end);
                    
                    boolean hasCode = false;
                    if (startIdx != -1 && endIdx != -1 && startIdx < endIdx) {
                        org.objectweb.asm.tree.AbstractInsnNode current = tc.start;
                        while (current != null && current != tc.end) {
                            if (current.getOpcode() >= 0) {
                                hasCode = true;
                                break;
                            }
                            current = current.getNext();
                        }
                    }

                    boolean handlerHasCode = false;
                    if (tc.handler != null) {
                        org.objectweb.asm.tree.AbstractInsnNode hCurrent = tc.handler;
                        while (hCurrent != null) {
                            if (hCurrent.getOpcode() >= 0) {
                                handlerHasCode = true;
                                break;
                            }
                            hCurrent = hCurrent.getNext();
                        }
                    }

                    if (!hasCode || !handlerHasCode) {
                        it.remove();
                        modified = true;
                    }
                }
            }
        }

        byte[] outputBytes = bytes;
        if (modified) {
            org.objectweb.asm.ClassWriter finalWriter = new org.objectweb.asm.ClassWriter(0);
            cleanNode.accept(finalWriter);
            outputBytes = finalWriter.toByteArray();
        }

        verifyBytes(outputBytes, cleanNode.name);
        return outputBytes;
    }

    private static void verifyBytes(byte[] bytes, String className) {
        org.objectweb.asm.ClassReader verifyCr = new org.objectweb.asm.ClassReader(bytes);
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        org.objectweb.asm.util.CheckClassAdapter.verify(verifyCr, false, pw);
        
        String result = sw.toString();
        if (result != null && result.length() > 0) {
            try {
                java.nio.file.Files.write(
                        java.nio.file.Paths.get("debug_verify_errors.log"), 
                        ("Verification failed for class " + className + ":\n" + result + "\n====================\n").getBytes(),
                        java.nio.file.StandardOpenOption.CREATE, 
                        java.nio.file.StandardOpenOption.APPEND
                );
                
                // Dump the bytecode to failing_class_dump.txt
                java.io.StringWriter traceSw = new java.io.StringWriter();
                org.objectweb.asm.ClassReader cr = new org.objectweb.asm.ClassReader(bytes);
                cr.accept(new org.objectweb.asm.util.TraceClassVisitor(new java.io.PrintWriter(traceSw)), 0);
                java.nio.file.Files.write(
                        java.nio.file.Paths.get("failing_class_dump.txt"),
                        ("Class " + className + "\n" + traceSw.toString() + "\n\n").getBytes(),
                        java.nio.file.StandardOpenOption.CREATE,
                        java.nio.file.StandardOpenOption.APPEND
                );
            } catch (Exception e) {}
            
            System.err.println("[WARNING] Verification failed for class " + className + ". Check debug_verify_errors.log for details.");
        }
    }

    public static void dumpJar(Skidfuscator skidfuscator, PassGroup masterGroup, String outputFile) throws IOException {
        (new PhantomResolvingJarDumper(skidfuscator, skidfuscator.getJarContents(), skidfuscator.getClassSource()) {

            private Map<String, JarClassData> jarClassDataMap = skidfuscator
                    .getJarContents()
                    .getClassContents()
                    .namedMap();

            private ASMFactory<ClassNode> factory = new SkidASMFactory(skidfuscator);

            @Override
            public int dumpClass(JarOutputStream out, JarClassData classData) throws IOException {
                ClassNode cn = classData.getClassNode();
                for (org.objectweb.asm.tree.MethodNode method : cn.node.methods) {
                    method.localVariables = null;
                }

                String path = classData.getName();
                if (skidfuscator.getConfig().getBoolean("fileCrasher.enabled", false)) {
                    path += "/";
                }

                JarEntry entry = new JarEntry(path);
                ClassTree tree = skidfuscator.getClassSource().getClassTree();

                //Skidfuscator.LOGGER.post("Writing " + entry.getName());

                if (!cn.isVirtual() && skidfuscator.getExemptAnalysis().isExempt(cn)) {
                    final JarClassData resource = jarClassDataMap.get(classData.getName());

                    if (resource == null) {
                        throw new IllegalStateException("Failed to find class source for " + cn.getName());
                    }
                    out.putNextEntry(entry);

                    ClassWriter writer = this.buildClassWriter(
                            tree,
                            0
                    );
                    ClassRemapper remapper = new ClassRemapper(
                            writer,
                            skidfuscator.getClassRemapper()
                    );
                    cn.node.accept(remapper);
                    out.write(filterEmptyTryCatch(writer.toByteArray()));

                    //out.write(resource.getData());
                    return 1;
                }


                /*for (MethodNode m : cn.getMethods()) {
                    if (m.node.instructions.size() > 10000) {
                        Skidfuscator.LOGGER.warn("large method: " + m + " @" + m.node.instructions.size() + "\n");
                    }
                }*/

                try {
                    final String name = skidfuscator.getClassRemapper()
                            .mapOrDefault(Type.getObjectType(classData.getName()
                                    .replace(".class", "")
                                    .replace(".", "/")).getInternalName());

                    path = name.replace(".", "/") + ".class";

                    if (skidfuscator.getConfig().getBoolean("fileCrasher.enabled", false)) {
                        path += "/";
                    }

                    entry = new JarEntry(path);
                    out.putNextEntry(entry);
                    //Skidfuscator.LOGGER.post("Wrote " + entry.getName());
                    try {
                        ClassWriter writer = this.buildClassWriter(
                                tree,
                                SkidFlowGraphDumper.TEST_COMPUTE
                                    ? ClassWriter.COMPUTE_MAXS
                                    : ClassWriter.COMPUTE_FRAMES
                        );
                        ClassRemapper remapper = new ClassRemapper(writer, skidfuscator.getClassRemapper());
                        cn.node.accept(remapper);
                        cn.node = factory.create(filterEmptyTryCatch(writer.toByteArray()), cn.getName()).node;
                        out.write(filterEmptyTryCatch(writer.toByteArray()));
                    } catch (MethodTooLargeException e) {
                        // [Failsafe] Try to output but still remap
                        // TODO: make prettier
                        final JarClassData resource = jarClassDataMap.get(classData.getName());

                        if (resource == null) {
                            throw new IllegalStateException("Failed to find class source for " + cn.getName());
                        }

                        ClassWriter writer = this.buildClassWriter(
                                tree,
                                0
                        );
                        ClassRemapper remapper = new ClassRemapper(
                                writer,
                                skidfuscator.getClassRemapper()
                        );
                        cn.node.accept(remapper);

                        try {
                            out.write(filterEmptyTryCatch(writer.toByteArray()));
                            Skidfuscator.LOGGER.warn(
                                    "\r❗ Failed to write " + cn.getName() + " because the computed method was too large! Skipping class...\n"
                            );
                        } catch (Exception ex) {
                            // [Failsafe] Everything else failed, just write the resource
                            out.write(resource.getData());
                            Skidfuscator.LOGGER.warn(
                                    "\r❗ Failed to write " + cn.getName() + "! Input method already exceeded max size. This MAY cause issues!\n"
                            );
                        }
                    } catch (Exception var8) {
                        ClassWriter writer = this.buildClassWriter(tree, ClassWriter.COMPUTE_MAXS);
                        cn.node.accept(writer);
                        out.write(filterEmptyTryCatch(writer.toByteArray()));
                        var8.printStackTrace();

                        Skidfuscator.LOGGER.error(
                                "\rFailed to write " + cn.getName() + "! Writing with COMPUTE_MAXS, which may cause runtime abnormalities\n",
                                var8
                        );
                    }
                } catch (Exception var9) {
                    Skidfuscator.LOGGER.error(
                            "\rFailed to write " + cn.getName() + "! Skipping class and writing fallback...\n",
                            var9
                    );
                    try {
                        final JarClassData resource = jarClassDataMap.get(classData.getName());
                        if (resource != null) {
                            out.write(resource.getData());
                        } else {
                            // If it's a generated dummy class, write a valid dummy instead of 0 bytes
                            ClassWriter cw = new ClassWriter(0);
                            cw.visit(org.objectweb.asm.Opcodes.V1_8, org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_SUPER, cn.getName(), null, "java/lang/Object", null);
                            org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
                            mv.visitCode();
                            mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                            mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
                            mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
                            mv.visitMaxs(1, 1);
                            mv.visitEnd();
                            cw.visitEnd();
                            out.write(cw.toByteArray());
                        }
                    } catch (Exception eFallback) {
                        eFallback.printStackTrace();
                    }
                }
                return 1;
            }
        }).dump(new File(outputFile));
    }

    @SneakyThrows
    public static MultiJarDownloader<ClassNode> importJars(File... file) {
        final JarInfo[] jarInfos = new JarInfo[file.length];

        for (int i = 0; i < file.length; i++) {
            jarInfos[i] = new JarInfo(file[i]);
        }

        MultiJarDownloader<ClassNode> dl = new MultiJarDownloader<>(jarInfos);
        dl.download();

        return dl;
    }

    @SneakyThrows
    public static SingleJarDownloader<ClassNode> importJar(File file, Skidfuscator skidfuscator) {
        SingleJarDownloader<ClassNode> dl = new SingleJarDownloader<>(
                new SkidLibASMFactory(skidfuscator),
                new JarInfo(file)
        );
        dl.download();

        return dl;
    }

    @SneakyThrows
    public static SingleJmodDownloader<ClassNode> importJmod(File file) {
        SingleJmodDownloader<ClassNode> dl = new SingleJmodDownloader<>(new JarInfo(file));
        dl.download();

        return dl;
    }

    @SneakyThrows
    public static PhantomJarDownloader<ClassNode> importPhantomJar(File file, Skidfuscator skidfuscator) {
        PhantomJarDownloader<ClassNode> dl = new PhantomJarDownloader<>(
                skidfuscator,
                new SkidASMFactory(skidfuscator),
                new JarInfo(file)
        );

        dl.download();

        return dl;
    }

    @SneakyThrows
    public static DexJarDownloader<ClassNode> importDex(File file, Skidfuscator skidfuscator) {
        DexFileReader reader = new DexFileReader(file);
        DexFileNode node = new DexFileNode();
        reader.accept(node);

        DexJarDownloader<ClassNode> dl = new DexJarDownloader<>(
                skidfuscator,
                new SkidASMFactory(skidfuscator),
                new JarInfo(file)
        );

        dl.download();

        return dl;
    }

}