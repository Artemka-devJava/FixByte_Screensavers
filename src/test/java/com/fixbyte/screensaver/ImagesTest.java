package com.fixbyte.screensaver;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ImagesTest {

    @Test
    void defaultLogoIsBundled() throws Exception {
        BufferedImage logo = Images.loadDefaultLogo();
        assertEquals(BufferedImage.TYPE_INT_ARGB, logo.getType());
    }

    @Test
    void fitWithinKeepsAspectRatioAndNeverUpscales() {
        BufferedImage wide = new BufferedImage(2000, 500, BufferedImage.TYPE_INT_ARGB);
        BufferedImage fitted = Images.fitWithin(wide, 1000, 1000);
        assertEquals(1000, fitted.getWidth());
        assertEquals(250, fitted.getHeight());

        BufferedImage small = new BufferedImage(100, 50, BufferedImage.TYPE_INT_ARGB);
        assertSame(small, Images.fitWithin(small, 1000, 1000));
    }

    @Test
    void scaleProducesExactTargetSize() {
        BufferedImage source = new BufferedImage(665, 127, BufferedImage.TYPE_INT_ARGB);
        BufferedImage scaled = Images.scale(source, 51, 10);
        assertEquals(51, scaled.getWidth());
        assertEquals(10, scaled.getHeight());
    }

    @Test
    void readOrNullToleratesMissingAndBrokenFiles(@TempDir Path dir) throws Exception {
        assertNull(Images.readOrNull(dir.resolve("missing.png")));

        Path broken = dir.resolve("broken.png");
        Files.writeString(broken, "not an image");
        assertNull(Images.readOrNull(broken));
    }
}
