package com.example.movienight;

public final class SoundUtil {
    private static volatile boolean muted;
    private static long lastHoverSound;
    private SoundUtil() {}
    public static void setMuted(boolean value) {
        muted = value;
    }
    public static boolean isMuted() {
        return muted;
    }
    public static void click() {
        if (!muted) beep();
    }
    public static void hover() {
        long now = System.currentTimeMillis();
        if (!muted && now - lastHoverSound > 350) {
            lastHoverSound = now;
            beep();
        }
    }
    private static void beep() {
        Thread thread = new Thread(() -> {
            try {
                java.awt.Toolkit.getDefaultToolkit().beep(); }
            catch (RuntimeException ignored) {
                /* Sound is optional. */ }
        }, "movie-night-sound");
        thread.setDaemon(true);
        thread.start();
    }
}
