package dev.skidgui;
import java.io.File;
import java.util.Collections;
import dev.skidfuscator.obfuscator.SkidfuscatorMain;
public class TestObf {
    public static void main(String[] args) throws Exception {
        File in = new File("C:/Users/User/Desktop/important things/MCtestServer/plugins/DonutKill-1.1.jar");
        File temp = new File("DonutKill-temp.jar");
        File out = new File("DonutKill-obf.jar");
        
        NameObfuscator.obfuscate(in, temp, true, "BARCODE", null, Collections.emptyList(), true);
        NameObfuscator.injectFakeLocalVariables(temp, "BARCODE");
        
        SkidfuscatorMain.main(new String[]{
            "obfuscate", temp.getAbsolutePath(), "-o", out.getAbsolutePath()
        });
    }
}
