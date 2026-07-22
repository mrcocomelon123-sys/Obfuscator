package dev.skidgui;

import java.io.File;
import java.nio.file.Files;

public class TestRunner {
    public static void main(String[] args) throws Exception {
        System.out.println("Starting TestRunner...");
        File ws = new File("C:/Users/User/IdeaProjects/SmartObfuscation/TestWorkspace");
        ws.mkdirs();
        File input = new File("C:/Users/User/IdeaProjects/SmartObfuscation/test-plugin-src/build/libs/test-plugin-1.0.jar");
        
        if (!input.exists()) {
            System.err.println("Test plugin jar not found!");
            return;
        }

        File outDir = new File(ws, "output");
        File logDir = new File(ws, "logs");
        File tempDir = new File(ws, "temp");
        outDir.mkdirs(); logDir.mkdirs(); tempDir.mkdirs();
        
        File output = new File(outDir, input.getName());
        File tempFile = new File(tempDir, input.getName());
        
        System.out.println("Running Name Obfuscator...");
        NameObfuscator.obfuscate(input, tempFile, true, "BARCODE", null, null, false);
        
        File hoconFile = new File(logDir, "config.hocon");
        String hocon = "skidfuscator {\n" +
                       "  phantom = true\n" +
                       "  transformers {\n" +
                       "    string-obfuscation { enabled = true }\n" +
                       "    flow-obfuscation { enabled = true }\n" +
                       "    number-obfuscation { enabled = true }\n" +
                       "    reference-obfuscation { enabled = true }\n" +
                       "    exception-obfuscation { enabled = true }\n" +
                       "    renamer {\n" +
                       "      enabled = true\n" +
                       "      force-obfuscation = true\n" +
                       "      repackage-classes = \"\"\n" +
                       "    }\n" +
                       "  }\n" +
                       "  exempt = [\"org/bukkit/**\", \"org/spigotmc/**\", \"com/destroystokyo/paper/**\", \"com/testplugin/TestPlugin\"]\n" +
                       "}\n";
        Files.writeString(hoconFile.toPath(), hocon);
        
        System.out.println("Running Skidfuscator natively...");
        try {
            dev.skidfuscator.obfuscator.SkidfuscatorMain.main(new String[]{
                    "obfuscate", tempFile.getAbsolutePath(),
                    "-o", output.getAbsolutePath(),
                    "--config", hoconFile.getAbsolutePath()
            });
            System.out.println("TEST COMPLETED. Output file size: " + output.length());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
