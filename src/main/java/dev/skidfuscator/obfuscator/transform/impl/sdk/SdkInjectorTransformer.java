package dev.skidfuscator.obfuscator.transform.impl.sdk;

import dev.skidfuscator.obfuscator.Skidfuscator;
import dev.skidfuscator.obfuscator.creator.SkidApplicationClassSource;
import dev.skidfuscator.obfuscator.event.annotation.Listen;
import dev.skidfuscator.obfuscator.event.impl.transform.skid.InitSkidTransformEvent;
import dev.skidfuscator.obfuscator.transform.AbstractTransformer;
import org.mapleir.app.service.ApplicationClassSource;
import org.mapleir.app.service.LibraryClassSource;
import org.mapleir.asm.ClassNode;
import org.topdank.byteengineer.commons.data.JarClassData;
import org.topdank.byteengineer.commons.data.LocateableJarContents;
import dev.skidfuscator.obfuscator.util.MiscUtil;
import dev.skidfuscator.obfuscator.creator.SkidASMFactory;

import java.io.*;
import java.util.Arrays;
import java.util.List;

public class SdkInjectorTransformer extends AbstractTransformer {
    public SdkInjectorTransformer(Skidfuscator skidfuscator) {
        super(skidfuscator, "SDK");
    }

    @Listen
    void handle(final InitSkidTransformEvent event) {
        try {
            List<String> sdkClasses = Arrays.asList(
                "sdk/Access$ReverseAccess",
                "sdk/Access",
                "sdk/ByteBufferAccess",
                "sdk/CharSequenceAccess$BigEndianCharSequenceAccess",
                "sdk/CharSequenceAccess$LittleEndianCharSequenceAccess",
                "sdk/CharSequenceAccess",
                "sdk/CompactLatin1CharSequenceAccess",
                "sdk/DualHashFunction$1",
                "sdk/DualHashFunction",
                "sdk/HotSpotPrior7u6StringHash",
                "sdk/LongHashFunction",
                "sdk/LongTupleHashFunction",
                "sdk/Maths",
                "sdk/MathsJDK9",
                "sdk/ModernCompactStringHash",
                "sdk/ModernHotSpotStringHash",
                "sdk/Primitives$ByteOrderHelper",
                "sdk/Primitives$ByteOrderHelperReverse",
                "sdk/Primitives",
                "sdk/SDK",
                "sdk/StringHash",
                "sdk/UnknownJvmStringHash",
                "sdk/UnsafeAccess$OldUnsafeAccessBigEndian",
                "sdk/UnsafeAccess$OldUnsafeAccessLittleEndian",
                "sdk/UnsafeAccess",
                "sdk/Util",
                "sdk/XXH3$AsLongHashFunction",
                "sdk/XXH3$AsLongHashFunctionSeeded",
                "sdk/XXH3$AsLongTupleHashFunction",
                "sdk/XXH3$AsLongTupleHashFunctionSeeded",
                "sdk/XXH3",
                "sdk/XXH3$1"
            );

            LocateableJarContents sdkContents = new LocateableJarContents((java.net.URL[]) null);
            SkidASMFactory factory = new SkidASMFactory(skidfuscator);
            
            for (String className : sdkClasses) {
                try (InputStream is = getClass().getClassLoader().getResourceAsStream(className + ".class")) {
                    if (is != null) {
                        byte[] bytes = com.google.common.io.ByteStreams.toByteArray(is);
                        ClassNode cn = factory.create(bytes, className);
                        JarClassData data = new JarClassData(className + ".class", bytes, cn);
                        sdkContents.getClassContents().add(data);
                        skidfuscator.getJarContents().getClassContents().add(data);
                    } else {
                        System.err.println("[SDK Injector] Could not find SDK class: " + className);
                    }
                }
            }

            ApplicationClassSource library = new SkidApplicationClassSource("Library",
                    false,
                    sdkContents,
                    skidfuscator
            );

            skidfuscator.getClassSource().addLibraries(new LibraryClassSource(library, 5));

        } catch (Exception e) {
            System.err.println("Failed to inject SDK");
            e.printStackTrace();
            throw new RuntimeException("Failed to inject SDK", e);
        }
    }
}
