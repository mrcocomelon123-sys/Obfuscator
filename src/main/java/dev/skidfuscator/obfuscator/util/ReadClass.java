package dev.skidfuscator.obfuscator.util;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.util.zip.*;

public class ReadClass {
    public static void main(String[] args) throws Exception {
        String jarPath = "C:\\Users\\User\\Desktop\\important things\\MCtestServer\\plugins\\.paper-remapped\\unknown-origin\\DonutMob-1.1-1781037656155.jar";
        ZipFile zip = new ZipFile(jarPath);
        ZipEntry entry = zip.getEntry("gtm/donutmob/lɪ/ıƖ.class");
        if (entry == null) {
            System.out.println("Class not found!");
            return;
        }
        
        ClassReader cr = new ClassReader(zip.getInputStream(entry));
        ClassNode cn = new ClassNode();
        cr.accept(cn, 0);
        
        for (MethodNode mn : cn.methods) {
            if (mn.name.equals("<init>")) {
                System.out.println("Method: " + mn.name + " " + mn.desc);
                System.out.println("Instructions: " + mn.instructions.size());
                int i = 0;
                for (TryCatchBlockNode tcb : mn.tryCatchBlocks) {
                    int start = mn.instructions.indexOf(tcb.start);
                    int end = mn.instructions.indexOf(tcb.end);
                    int handler = mn.instructions.indexOf(tcb.handler);
                    System.out.println("TryCatchBlock " + i + ": type=" + tcb.type);
                    System.out.println("  start: " + start + " (opcode=" + tcb.start.getOpcode() + ")");
                    System.out.println("  end: " + end + " (opcode=" + tcb.end.getOpcode() + ")");
                    System.out.println("  handler: " + handler + " (opcode=" + tcb.handler.getOpcode() + ")");
                    i++;
                }
            }
        }
        zip.close();
    }
}
