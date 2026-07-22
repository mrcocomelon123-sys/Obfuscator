package dev.skidgui;

import java.nio.charset.StandardCharsets;

public final class Xor13Util {
    private static final int KEY = 13;

    private Xor13Util() {
    }

    public static String decode(int[] data) {
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            out[i] = (byte) (data[i] ^ KEY);
        }
        return new String(out, StandardCharsets.UTF_8);
    }
}
