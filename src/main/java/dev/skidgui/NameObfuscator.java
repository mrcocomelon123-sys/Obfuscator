package dev.skidgui;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

import java.io.*;
import java.util.*;
import java.util.jar.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.lang.reflect.Modifier;

public class NameObfuscator {

    public enum Style {
        ALPHABET, BARCODE, KEYWORDS, CHINESE, ZERO_O, GIBBERISH,
        HEBREW, RUSSIAN, GREEK, ARABIC, JAPANESE, KOREAN, THAI,
        HINDI, GEORGIAN, ARMENIAN, RUNIC, INVISIBLE, MIXED_ASIAN,
        MIXED_EURO, MATH_LIKE
    }

    private static final String[] KEYWORDS = {
        "int", "goto", "null", "try", "catch", "if", "for", "while", "class", 
        "boolean", "byte", "char", "double", "float", "long", "short", "void", 
        "true", "false", "new", "this", "super", "return", "switch", "case", "break"
    };
    private static final char[] BARCODE_CHARS = {'l', 'I', '1'};
    private static final char[] ZERO_O_CHARS = {'0', 'O', 'o'};
    private static final char[] GIBBERISH_CHARS = {'a', 'A', 'b', 'B', 'c', 'C', 'X', 'x', 'Z', 'z'};
    private static final char[] CHINESE_CHARS = "汉字语文字符串数组对象方法抽象接口继承多态实现静态私有保护公共真假空整数浮点双精度布尔字节短整长整返回继续中断抛出捕获尝试最终".toCharArray();
    private static final char[] HEBREW_CHARS = "אבגדהוזחטיכלמנסעפצקרשת".toCharArray();
    private static final char[] RUSSIAN_CHARS = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдежзийклмнопрстуфхцчшщъыьэюя".toCharArray();
    private static final char[] GREEK_CHARS = "ΑΒΓΔΕΖΗΘΙΚΛΜΝΞΟΠΡΣΤΥΦΧΨΩαβγδεζηθικλμνξοπρστυφχψω".toCharArray();
    private static final char[] ARABIC_CHARS = "ابتثجحخدذرزسشصضطظعغفقكلمنهوي".toCharArray();
    private static final char[] JAPANESE_CHARS = "あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをん".toCharArray();
    private static final char[] KOREAN_CHARS = "가각간갇갈갉갊감갑값갓갔강갖갗갘같갚갛나낙난낟날낡낢남납낫낭낮낯낰낱낲낳다닥단닫달닭닮담답닷당닺닻닼닽닾닿".toCharArray();
    private static final char[] THAI_CHARS = "กขฃคฅฆงจฉชซฌญฎฏฐฑฒณดตถทธนบปผฝพฟภมยรลวศษสหฬอฮ".toCharArray();
    private static final char[] HINDI_CHARS = "अआइईउऊऋएऐओऔकखगघङचछजझञटठडढणतथदधनपफबभमयरलवशषसह".toCharArray();
    private static final char[] GEORGIAN_CHARS = "აბგდევზთიკლმნოპჟრსტუფქღყშჩცძწჭხჯჰ".toCharArray();
    private static final char[] ARMENIAN_CHARS = "ԱԲԳԴԵԶԷԸԹԺԻԼԽԾԿՀՁՂՃՄՅՆՇՈՉՊՋՌՍՎՏՐՑՒՓՔՕՖաբգդեզէըթժիլխծկհձղճմյնշոչպջռսվտրցւփքօֆ".toCharArray();
    private static final char[] RUNIC_CHARS = "ᚠᚡᚢᚣᚤᚥᚦᚧᚨᚩᚪᚫᚬᚭᚮᚯᚰᚱᚲᚳᚴᚵᚶᚷᚸᚹᚺᚻᚼᚽᚾᚿᛀᛁᛂᛃᛄᛅᛆᛇᛈᛉᛊᛋᛌᛍᛎᛏᛐᛑᛒᛓᛔᛕᛖᛗᛘᛙᛚᛛᛜᛝᛞᛟᛠᛡᛢᛣᛤᛥᛦᛧᛨᛩᛪ".toCharArray();
    private static final char[] INVISIBLE_CHARS = {'ı', 'ɩ', 'ɪ', 'Ɩ', 'ӏ', 'l', 'I', '1', '|'};
    private static final char[] MIXED_ASIAN_CHARS = "あいうえお가나다라마汉字语文字符".toCharArray();
    private static final char[] MIXED_EURO_CHARS = "ΑΒΓΔΕАБВГДABCDE".toCharArray();
    private static final char[] MATH_LIKE_CHARS = {'Ʃ', '∆', 'Π', 'Ω', 'μ', 'π', 'δ', 'γ', 'β', 'α'};

    private static String generateName(Style style, int index) {
        if (style == Style.ALPHABET) {
            StringBuilder sb = new StringBuilder();
            int temp = index;
            while (temp >= 0) {
                sb.insert(0, (char)('A' + (temp % 26)));
                temp = (temp / 26) - 1;
            }
            return sb.toString();
        } else if (style == Style.KEYWORDS) {
            if (index < KEYWORDS.length) return KEYWORDS[index];
            return KEYWORDS[index % KEYWORDS.length] + "_" + index;
        } else if (style == Style.BARCODE) {
            return generateCombinations(BARCODE_CHARS, index + 27); // start with length 3
        } else if (style == Style.ZERO_O) {
            return generateCombinations(ZERO_O_CHARS, index + 27);
        } else if (style == Style.GIBBERISH) {
            return generateCombinations(GIBBERISH_CHARS, index + 100);
        } else if (style == Style.CHINESE) {
            return generateCombinations(CHINESE_CHARS, index + CHINESE_CHARS.length);
        } else if (style == Style.HEBREW) {
            return generateCombinations(HEBREW_CHARS, index + HEBREW_CHARS.length);
        } else if (style == Style.RUSSIAN) {
            return generateCombinations(RUSSIAN_CHARS, index + RUSSIAN_CHARS.length);
        } else if (style == Style.GREEK) {
            return generateCombinations(GREEK_CHARS, index + GREEK_CHARS.length);
        } else if (style == Style.ARABIC) {
            return generateCombinations(ARABIC_CHARS, index + ARABIC_CHARS.length);
        } else if (style == Style.JAPANESE) {
            return generateCombinations(JAPANESE_CHARS, index + JAPANESE_CHARS.length);
        } else if (style == Style.KOREAN) {
            return generateCombinations(KOREAN_CHARS, index + KOREAN_CHARS.length);
        } else if (style == Style.THAI) {
            return generateCombinations(THAI_CHARS, index + THAI_CHARS.length);
        } else if (style == Style.HINDI) {
            return generateCombinations(HINDI_CHARS, index + HINDI_CHARS.length);
        } else if (style == Style.GEORGIAN) {
            return generateCombinations(GEORGIAN_CHARS, index + GEORGIAN_CHARS.length);
        } else if (style == Style.ARMENIAN) {
            return generateCombinations(ARMENIAN_CHARS, index + ARMENIAN_CHARS.length);
        } else if (style == Style.RUNIC) {
            return generateCombinations(RUNIC_CHARS, index + RUNIC_CHARS.length);
        } else if (style == Style.INVISIBLE) {
            return generateCombinations(INVISIBLE_CHARS, index + 20);
        } else if (style == Style.MIXED_ASIAN) {
            return generateCombinations(MIXED_ASIAN_CHARS, index + 15);
        } else if (style == Style.MIXED_EURO) {
            return generateCombinations(MIXED_EURO_CHARS, index + 15);
        } else if (style == Style.MATH_LIKE) {
            return generateCombinations(MATH_LIKE_CHARS, index + 15);
        }
        return "Obf" + index;
    }

    private static String generateCombinations(char[] chars, int index) {
        if (index == 0) return String.valueOf(chars[0]);
        StringBuilder sb = new StringBuilder();
        int base = chars.length;
        int current = index;
        while (current > 0) {
            sb.append(chars[current % base]);
            current /= base;
        }
        return sb.toString();
    }

    public static void obfuscate(File inputFile, File outputFile, boolean renameNames, String styleStr, List<String> targetPackages, List<String> trollsToInject, boolean encryptLinks) throws IOException {
        Style style = Style.ALPHABET;
        try { style = Style.valueOf(styleStr); } catch (Exception ignored) {}

        String mainClass = findMainClass(inputFile);
        String mainClassInternal = mainClass != null ? mainClass.replace('.', '/') : null;
        String mainPkg = mainClassInternal != null && mainClassInternal.lastIndexOf('/') != -1 
                ? mainClassInternal.substring(0, mainClassInternal.lastIndexOf('/')) : null;

        List<String> allClasses = new ArrayList<>();
        if (renameNames) {
            try (JarFile jar = new JarFile(inputFile)) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (entry.getName().endsWith(".class")) {
                        String className = entry.getName().substring(0, entry.getName().length() - 6);
                        if (!className.equals(mainClassInternal) && !className.equals("module-info")) {
                            if (targetPackages != null && !targetPackages.isEmpty()) {
                                boolean match = false;
                                for (String tp : targetPackages) {
                                    if (className.startsWith(tp)) {
                                        match = true;
                                        break;
                                    }
                                }
                                if (match) allClasses.add(className);
                            } else if (mainPkg == null || className.startsWith(mainPkg + "/")) {
                                allClasses.add(className);
                            }
                        }
                    }
                }
            }
        }

        Map<String, String> mapping = new HashMap<>();
        Map<String, String> packageMapping = new HashMap<>();
        Map<String, String> folderMap = new HashMap<>();
        Map<String, Set<String>> packageToUsedNames = new HashMap<>();
        int currentIndex = 0;
        int pkgIndex = 0;
        
        for (String oldName : allClasses) {
            String newSimpleName = generateName(style, currentIndex++);
            
            int lastSlash = oldName.lastIndexOf('/');
            if (lastSlash != -1) {
                String pkg = oldName.substring(0, lastSlash);
                
                String newPkg = packageMapping.get(pkg);
                if (newPkg == null) {
                    if (mainPkg != null && pkg.equals(mainPkg)) {
                        newPkg = pkg; // Preserve main class package
                    } else if (mainPkg != null && pkg.startsWith(mainPkg + "/")) {
                        String suffix = pkg.substring(mainPkg.length() + 1);
                        String[] parts = suffix.split("/");
                        StringBuilder newPkgBuilder = new StringBuilder(mainPkg);
                        for (String part : parts) {
                            newPkgBuilder.append("/");
                            String renamedFolder = folderMap.get(part);
                            if (renamedFolder == null) {
                                renamedFolder = generateName(style, pkgIndex++);
                                folderMap.put(part, renamedFolder);
                            }
                            newPkgBuilder.append(renamedFolder);
                        }
                        newPkg = newPkgBuilder.toString();
                    } else {
                        String[] parts = pkg.split("/");
                        StringBuilder newPkgBuilder = new StringBuilder();
                        for (int i = 0; i < parts.length; i++) {
                            if (i > 0) newPkgBuilder.append("/");
                            String renamedFolder = folderMap.get(parts[i]);
                            if (renamedFolder == null) {
                                renamedFolder = generateName(style, pkgIndex++);
                                folderMap.put(parts[i], renamedFolder);
                            }
                            newPkgBuilder.append(renamedFolder);
                        }
                        newPkg = newPkgBuilder.toString();
                    }
                    packageMapping.put(pkg, newPkg);
                }
                
                mapping.put(oldName, newPkg + "/" + newSimpleName);
                packageToUsedNames.computeIfAbsent(newPkg, k -> new HashSet<>()).add(newSimpleName);
            } else {
                mapping.put(oldName, newSimpleName);
            }
        }

        boolean hasMapping = renameNames && !mapping.isEmpty();
        SimpleRemapper remapper = hasMapping ? new SimpleRemapper(mapping) : null;

        try (JarFile jar = new JarFile(inputFile);
             JarOutputStream jos = new JarOutputStream(new FileOutputStream(outputFile))) {

            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                InputStream is = jar.getInputStream(entry);

                if (entry.getName().endsWith(".class")) {
                    String className = entry.getName().substring(0, entry.getName().length() - 6);
                    
                    if (className.equals(mainClassInternal)) {
                        jos.putNextEntry(new JarEntry(entry.getName()));
                        byte[] remapped = remapAndInjectTrolls(is, remapper, hasMapping, null, encryptLinks);
                        jos.write(remapped);
                    } else {
                        String newName = mapping.get(className);
                        if (newName != null) {
                            jos.putNextEntry(new JarEntry(newName + ".class"));
                            byte[] remapped = remapClass(is, remapper, hasMapping, encryptLinks);
                            jos.write(remapped);
                        } else {
                            jos.putNextEntry(new JarEntry(entry.getName()));
                            if (encryptLinks) {
                                jos.write(remapClass(is, null, false, true));
                            } else {
                                jos.write(readAllBytes(is));
                            }
                        }
                    }
                } else if (entry.getName().equals("plugin.yml")) {
                    jos.putNextEntry(new JarEntry(entry.getName()));
                    jos.write(readAllBytes(is));
                } else if (!entry.isDirectory()) {
                    jos.putNextEntry(new JarEntry(entry.getName()));
                    jos.write(readAllBytes(is));
                }
                jos.closeEntry();
            }

            // Generate dummy classes inside mapped code packages
            for (Map.Entry<String, Set<String>> entry : packageToUsedNames.entrySet()) {
                String mappedPkg = entry.getKey();
                Set<String> used = entry.getValue();
                
                for (int i = 0; i < 26; i++) {
                    String dummyName = generateName(style, i);
                    if (!used.contains(dummyName)) {
                        jos.putNextEntry(new JarEntry(mappedPkg + "/" + dummyName + ".class"));
                        jos.write(createDummyClass(mappedPkg + "/" + dummyName));
                        jos.closeEntry();
                    }
                }
            }
        }
    }

    private static byte[] createDummyClass(String name) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, name, null, "java/lang/Object", null);
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    private static ClassVisitor createLinkEncryptor(ClassVisitor next, boolean encryptLinks) {
        if (!encryptLinks) return next;
        return new ClassVisitor(Opcodes.ASM9, next) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof String) {
                            String str = (String) value;
                            if (str.startsWith("http://") || str.startsWith("https://")) {
                                String b64 = java.util.Base64.getEncoder().encodeToString(str.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                                super.visitTypeInsn(Opcodes.NEW, "java/lang/String");
                                super.visitInsn(Opcodes.DUP);
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, "java/util/Base64", "getDecoder", "()Ljava/util/Base64$Decoder;", false);
                                super.visitLdcInsn(b64);
                                super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/util/Base64$Decoder", "decode", "(Ljava/lang/String;)[B", false);
                                super.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/String", "<init>", "([B)V", false);
                                return;
                            }
                        }
                        super.visitLdcInsn(value);
                    }
                };
            }
        };
    }

    private static byte[] remapClass(InputStream is, SimpleRemapper remapper, boolean hasMapping, boolean encryptLinks) throws IOException {
        if (!hasMapping && !encryptLinks) {
            return readAllBytes(is);
        }
        ClassReader cr = new ClassReader(is);
        ClassWriter cw = new ClassWriter(0);
        ClassVisitor cv = createLinkEncryptor(cw, encryptLinks);
        
        if (hasMapping) {
            ClassRemapper classRemapper = new ClassRemapper(cv, remapper);
            cr.accept(classRemapper, ClassReader.EXPAND_FRAMES);
        } else {
            cr.accept(cv, ClassReader.EXPAND_FRAMES);
        }
        
        if (encryptLinks) {
            ClassReader cr2 = new ClassReader(cw.toByteArray());
            ClassWriter cw2 = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cr2.accept(cw2, 0);
            return cw2.toByteArray();
        }
        return cw.toByteArray();
    }

    private static byte[] remapAndInjectTrolls(InputStream is, SimpleRemapper remapper, boolean hasMapping, List<String> trolls, boolean encryptLinks) throws IOException {
        if (trolls == null || trolls.isEmpty()) {
            return remapClass(is, remapper, hasMapping, encryptLinks);
        }
        
        ClassReader cr = new ClassReader(is);
        ClassWriter cw = new ClassWriter(0);
        
        ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, createLinkEncryptor(cw, encryptLinks)) {
            private String className;
            private boolean hasClinit = false;

            @Override
            public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                this.className = name;
                super.visit(version, access, name, signature, superName, interfaces);
            }

            @Override
            public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                org.objectweb.asm.MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (name.equals("<clinit>")) {
                    hasClinit = true;
                    return new org.objectweb.asm.MethodVisitor(Opcodes.ASM9, mv) {
                        @Override
                        public void visitCode() {
                            super.visitCode();
                            injectTrolls(this, className, trolls);
                        }
                    };
                }
                return mv;
            }

            @Override
            public void visitEnd() {
                if (!hasClinit) {
                    org.objectweb.asm.MethodVisitor mv = super.visitMethod(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
                    mv.visitCode();
                    injectTrolls(mv, className, trolls);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(0, 0); // Maxs are computed later if COMPUTE_MAXS is used, but we use ClassWriter(0) so we might need COMPUTE_MAXS
                    mv.visitEnd();
                }
                super.visitField(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "troll_watermark", "[Ljava/lang/String;", null, null).visitEnd();
                super.visitEnd();
            }
        };

        if (hasMapping) {
            ClassRemapper classRemapper = new ClassRemapper(cv, remapper);
            cr.accept(classRemapper, ClassReader.EXPAND_FRAMES);
        } else {
            cr.accept(cv, ClassReader.EXPAND_FRAMES);
        }
        
        // Since we modified code without computing maxs natively, we must re-read to compute frames properly to avoid VerifyError
        ClassReader cr2 = new ClassReader(cw.toByteArray());
        ClassWriter cw2 = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cr2.accept(cw2, 0);
        return cw2.toByteArray();
    }

    private static void injectTrolls(org.objectweb.asm.MethodVisitor mv, String className, List<String> trolls) {
        int totalLines = 0;
        for (String troll : trolls) {
            totalLines += troll.split("\n").length;
        }

        mv.visitLdcInsn(totalLines);
        mv.visitTypeInsn(Opcodes.ANEWARRAY, "java/lang/String");
        mv.visitFieldInsn(Opcodes.PUTSTATIC, className, "troll_watermark", "[Ljava/lang/String;");

        int index = 0;
        for (String troll : trolls) {
            for (String line : troll.split("\n")) {
                mv.visitFieldInsn(Opcodes.GETSTATIC, className, "troll_watermark", "[Ljava/lang/String;");
                mv.visitLdcInsn(index++);
                mv.visitLdcInsn(line.replace("\r", ""));
                mv.visitInsn(Opcodes.AASTORE);
            }
        }
    }

    public static void injectTrollsPost(File jarFile, List<String> trollsToInject) {
        if (trollsToInject == null || trollsToInject.isEmpty()) return;
        try {
            File temp = new File(jarFile.getAbsolutePath() + ".trolls");
            String mainClass = findMainClass(jarFile);
            String mainClassInternal = mainClass != null ? mainClass.replace('.', '/') : null;
            if (mainClassInternal == null) return;

            try (JarFile jar = new JarFile(jarFile);
                 JarOutputStream jos = new JarOutputStream(new FileOutputStream(temp))) {

                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    InputStream is = jar.getInputStream(entry);

                    jos.putNextEntry(new JarEntry(entry.getName()));
                    if (entry.getName().equals(mainClassInternal + ".class")) {
                        jos.write(injectTrollsIntoClass(is, trollsToInject));
                    } else {
                        jos.write(readAllBytes(is));
                    }
                    jos.closeEntry();
                }
            }
            java.nio.file.Files.move(temp.toPath(), jarFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static byte[] injectTrollsIntoClass(InputStream is, List<String> trolls) throws IOException {
        ClassReader cr = new ClassReader(is);
        ClassWriter cw = new ClassWriter(0);
        ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
            private String className;
            private boolean hasClinit = false;

            @Override
            public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                this.className = name;
                super.visit(version, access, name, signature, superName, interfaces);
            }

            @Override
            public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                org.objectweb.asm.MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (name.equals("<clinit>")) {
                    hasClinit = true;
                    return new org.objectweb.asm.MethodVisitor(Opcodes.ASM9, mv) {
                        @Override
                        public void visitCode() {
                            super.visitCode();
                            injectTrolls(this, className, trolls);
                        }
                    };
                }
                return mv;
            }

            @Override
            public void visitEnd() {
                if (!hasClinit) {
                    org.objectweb.asm.MethodVisitor mv = super.visitMethod(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
                    mv.visitCode();
                    injectTrolls(mv, className, trolls);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(0, 0);
                    mv.visitEnd();
                }
                super.visitField(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "troll_watermark", "[Ljava/lang/String;", null, null).visitEnd();
                super.visitEnd();
            }
        };
        cr.accept(cv, ClassReader.EXPAND_FRAMES);

        ClassReader cr2 = new ClassReader(cw.toByteArray());
        ClassWriter cw2 = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cr2.accept(cw2, 0);
        return cw2.toByteArray();
    }

    private static String findMainClass(File jarFile) {
        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(jarFile)) {
            String[] descriptors = {"plugin.yml", "bungee.yml"};
            for (String desc : descriptors) {
                java.util.zip.ZipEntry entry = zip.getEntry(desc);
                if (entry != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(zip.getInputStream(entry)))) {
                        String line; while ((line = reader.readLine()) != null) {
                            if (line.trim().startsWith("main:")) return line.split(":", 2)[1].trim().replace(".", "/");
                        }
                    }
                }
            }
            java.util.zip.ZipEntry mf = zip.getEntry("META-INF/MANIFEST.MF");
            if (mf != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(zip.getInputStream(mf)))) {
                    String line; while ((line = reader.readLine()) != null) {
                        if (line.trim().startsWith("Main-Class:")) return line.split(":", 2)[1].trim().replace(".", "/");
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[16384];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }


    public static void injectFakeDeps(File jarFile) {
        try {
            File temp = new File(jarFile.getAbsolutePath() + ".deps");
            try (JarFile jar = new JarFile(jarFile);
                 java.util.jar.JarOutputStream jos = new java.util.jar.JarOutputStream(new FileOutputStream(temp))) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    jos.putNextEntry(new JarEntry(entry.getName()));
                    jos.write(readAllBytes(jar.getInputStream(entry)));
                    jos.closeEntry();
                }
                
                String[] fakePaths = {
                    "com/google/secret/api/AuthenticationKey",
                    "org/bouncycastle/crypto/internal/Cipher",
                    "sun/misc/UnsafeUtils"
                };
                for (String path : fakePaths) {
                    jos.putNextEntry(new JarEntry(path + ".class"));
                    jos.write(createDummyClass(path));
                    jos.closeEntry();
                }
            }
            java.nio.file.Files.move(temp.toPath(), jarFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void corruptZipHeaders(File jarFile) {
        try {
            // A simple zip corruption trick: Append garbage to the end of the EOCD record.
            // Java's ZipFile implementation is very resilient to trailing garbage,
            // but strict unpackers like 7-Zip or WinRAR will throw warnings or errors
            // when attempting to extract or view the file, complaining about corrupted headers.
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(jarFile, "rw");
            raf.seek(raf.length());
            byte[] garbage = new byte[1024];
            new java.util.Random().nextBytes(garbage);
            raf.write(garbage);
            raf.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void injectFakeLocalVariables(File jarFile, String styleStr) {
        try {
            Style style = Style.valueOf(styleStr.toUpperCase());
            File temp = new File(jarFile.getAbsolutePath() + ".lv");
            try (JarFile jar = new JarFile(jarFile);
                 java.util.jar.JarOutputStream jos = new java.util.jar.JarOutputStream(new FileOutputStream(temp))) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    jos.putNextEntry(new JarEntry(entry.getName()));
                    
                    if (entry.getName().endsWith(".class")) {
                        ClassReader cr = new ClassReader(jar.getInputStream(entry));
                        ClassNode cn = new ClassNode();
                        cr.accept(cn, 0);

                        for (MethodNode mn : cn.methods) {
                            if (mn.instructions.size() > 0 && !Modifier.isAbstract(mn.access) && !Modifier.isNative(mn.access)) {
                                LabelNode startNode = new LabelNode();
                                LabelNode endNode = new LabelNode();
                                mn.instructions.insert(startNode);
                                mn.instructions.add(endNode);
                                
                                if (mn.localVariables == null) {
                                    mn.localVariables = new ArrayList<>();
                                } else {
                                    mn.localVariables.clear();
                                }

                                for (int i = 0; i < mn.maxLocals; i++) {
                                    String fakeName = generateName(style, i + mn.instructions.size());
                                    mn.localVariables.add(new LocalVariableNode(fakeName, "Ljava/lang/Object;", null, startNode, endNode, i));
                                }
                            }
                        }

                        ClassWriter cw = new ClassWriter(0);
                        cn.accept(cw);
                        jos.write(cw.toByteArray());
                    } else {
                        jos.write(readAllBytes(jar.getInputStream(entry)));
                    }
                    jos.closeEntry();
                }
            }
            java.nio.file.Files.move(temp.toPath(), jarFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
