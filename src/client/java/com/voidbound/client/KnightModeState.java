package com.voidbound.client;

public final class KnightModeState {
    public static final int NAIL = 0;
    public static final int SOUL = 1;
    public static final int DREAM_NAIL = 2;
    public static final int FOCUS = 3;

    private static int selected = NAIL;

    private KnightModeState() {
    }

    public static int selected() {
        return selected;
    }

    public static void select(int mode) {
        if (mode >= NAIL && mode <= FOCUS) {
            selected = mode;
        }
    }

    public static String label(int mode) {
        return switch (mode) {
            case SOUL -> "SOUL";
            case DREAM_NAIL -> "DREAM";
            case FOCUS -> "FOCUS";
            default -> "NAIL";
        };
    }
}
