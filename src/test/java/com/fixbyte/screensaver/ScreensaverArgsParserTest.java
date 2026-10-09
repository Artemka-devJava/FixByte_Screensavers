package com.fixbyte.screensaver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ScreensaverArgsParserTest {

    @Test
    void noArgumentsMeansFullscreen() {
        assertEquals(ScreensaverLaunchMode.FULLSCREEN, ScreensaverArgsParser.parse(new String[0]).mode());
        assertEquals(ScreensaverLaunchMode.FULLSCREEN, ScreensaverArgsParser.parse(null).mode());
    }

    @Test
    void fullscreenFlagIsCaseInsensitive() {
        assertEquals(ScreensaverLaunchMode.FULLSCREEN, ScreensaverArgsParser.parse(new String[]{"/S"}).mode());
        assertEquals(ScreensaverLaunchMode.FULLSCREEN, ScreensaverArgsParser.parse(new String[]{"-s"}).mode());
    }

    @Test
    void settingsWithoutHandle() {
        ScreensaverLaunchOptions options = ScreensaverArgsParser.parse(new String[]{"/c"});
        assertEquals(ScreensaverLaunchMode.SETTINGS, options.mode());
        assertNull(options.previewHandle());
    }

    @Test
    void settingsWithInlineHandle() {
        ScreensaverLaunchOptions options = ScreensaverArgsParser.parse(new String[]{"/c:456"});
        assertEquals(ScreensaverLaunchMode.SETTINGS, options.mode());
        assertEquals("456", options.previewHandle());
    }

    @Test
    void previewWithSeparateHandle() {
        ScreensaverLaunchOptions options = ScreensaverArgsParser.parse(new String[]{"/p", " 12345 "});
        assertEquals(ScreensaverLaunchMode.PREVIEW, options.mode());
        assertEquals("12345", options.previewHandle());
    }

    @Test
    void previewWithInlineHandle() {
        ScreensaverLaunchOptions options = ScreensaverArgsParser.parse(new String[]{"/P:777"});
        assertEquals(ScreensaverLaunchMode.PREVIEW, options.mode());
        assertEquals("777", options.previewHandle());
    }

    @Test
    void previewWithoutHandle() {
        ScreensaverLaunchOptions options = ScreensaverArgsParser.parse(new String[]{"/p"});
        assertEquals(ScreensaverLaunchMode.PREVIEW, options.mode());
        assertNull(options.previewHandle());
    }

    @Test
    void unknownArgumentFallsBackToFullscreen() {
        assertEquals(ScreensaverLaunchMode.FULLSCREEN, ScreensaverArgsParser.parse(new String[]{"/x"}).mode());
    }
}
