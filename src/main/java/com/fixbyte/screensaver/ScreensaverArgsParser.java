package com.fixbyte.screensaver;

import java.util.Locale;

public final class ScreensaverArgsParser {

    private ScreensaverArgsParser() {
    }

    public static ScreensaverLaunchOptions parse(String[] args) {
        if (args == null || args.length == 0) {
            return new ScreensaverLaunchOptions(ScreensaverLaunchMode.FULLSCREEN, null);
        }

        String first = safe(args[0]).toLowerCase(Locale.ROOT);
        String value = extractInlineValue(first);

        if (first.startsWith("/c") || first.startsWith("-c")) {
            return new ScreensaverLaunchOptions(ScreensaverLaunchMode.SETTINGS, value);
        }
        if (first.startsWith("/p") || first.startsWith("-p")) {
            String handle = value != null ? value : (args.length > 1 ? safe(args[1]) : null);
            return new ScreensaverLaunchOptions(ScreensaverLaunchMode.PREVIEW, handle);
        }
        if (first.startsWith("/s") || first.startsWith("-s")) {
            return new ScreensaverLaunchOptions(ScreensaverLaunchMode.FULLSCREEN, null);
        }

        return new ScreensaverLaunchOptions(ScreensaverLaunchMode.FULLSCREEN, null);
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static String extractInlineValue(String arg) {
        int sep = Math.max(arg.indexOf(':'), arg.indexOf('='));
        if (sep <= 0 || sep >= arg.length() - 1) {
            return null;
        }
        return arg.substring(sep + 1).trim();
    }
}

