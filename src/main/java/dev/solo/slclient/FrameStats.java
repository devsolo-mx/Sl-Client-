package dev.solo.slclient;

import java.util.Arrays;

final class FrameStats {
    static final long[] ring = new long[512];
    static int idx, frames, fps, min = Integer.MAX_VALUE, max;
    static long last, total, secStart = System.nanoTime();

    static void frame() {
        long now = System.nanoTime();
        if (last != 0) ring[idx++ & 511] = now - last;
        last = now; total++; frames++;
        if (now - secStart >= 1_000_000_000L) {
            fps = frames; frames = 0; secStart = now;
            if (fps > 0) { min = Math.min(min, fps); max = Math.max(max, fps); }
        }
    }
    static double frameMs() { return ring[(idx - 1) & 511] / 1e6; }
    static int low1() {
        long[] c = new long[300];
        for (int i = 0; i < 300; i++) c[i] = ring[(idx - 1 - i) & 511];
        Arrays.sort(c);
        double avg = (c[299] + c[298] + c[297]) / 3.0;
        return avg <= 0 ? 0 : (int) (1e9 / avg);
    }
}
