package com.fixbyte.screensaver;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogoMotionTest {

    private static final double AREA_W = 800;
    private static final double AREA_H = 600;
    private static final double LOGO_W = 200;
    private static final double LOGO_H = 40;

    @Test
    void firstStepPlacesLogoInsideArea() {
        LogoMotion motion = new LogoMotion(new Random(1));
        assertFalse(motion.isPlaced());

        motion.step(0.016, 120, AREA_W, AREA_H, LOGO_W, LOGO_H);

        assertTrue(motion.isPlaced());
        assertInside(motion);
    }

    @Test
    void staysInsideAreaForManySeeds() {
        for (long seed = 0; seed < 50; seed++) {
            LogoMotion motion = new LogoMotion(new Random(seed));
            for (int frame = 0; frame < 2_000; frame++) {
                motion.step(0.05, 900, AREA_W, AREA_H, LOGO_W, LOGO_H);
                assertInside(motion);
            }
        }
    }

    @Test
    void bouncesOffEdgesAndReversesDirection() {
        LogoMotion motion = new LogoMotion(new Random(7));
        motion.step(0, 0, AREA_W, AREA_H, LOGO_W, LOGO_H);
        double initialDirX = motion.dirX();
        double initialDirY = motion.dirY();

        boolean reversedX = false;
        boolean reversedY = false;
        for (int frame = 0; frame < 1_000 && !(reversedX && reversedY); frame++) {
            motion.step(0.016, 600, AREA_W, AREA_H, LOGO_W, LOGO_H);
            reversedX |= Math.signum(motion.dirX()) != Math.signum(initialDirX);
            reversedY |= Math.signum(motion.dirY()) != Math.signum(initialDirY);
        }

        assertTrue(reversedX, "логотип должен отскочить по X");
        assertTrue(reversedY, "логотип должен отскочить по Y");
    }

    @Test
    void zeroTimeDoesNotMoveLogo() {
        LogoMotion motion = new LogoMotion(new Random(3));
        motion.step(0.016, 300, AREA_W, AREA_H, LOGO_W, LOGO_H);
        double x = motion.x();
        double y = motion.y();

        motion.step(0, 300, AREA_W, AREA_H, LOGO_W, LOGO_H);

        assertEquals(x, motion.x());
        assertEquals(y, motion.y());
    }

    @Test
    void clampsWhenAreaShrinks() {
        LogoMotion motion = new LogoMotion(new Random(5));
        motion.step(0, 0, AREA_W, AREA_H, LOGO_W, LOGO_H);

        motion.step(0.016, 120, 250, 60, LOGO_W, LOGO_H);

        assertTrue(motion.x() >= 0 && motion.x() <= 250 - LOGO_W);
        assertTrue(motion.y() >= 0 && motion.y() <= 60 - LOGO_H);
    }

    private static void assertInside(LogoMotion motion) {
        assertTrue(motion.x() >= 0 && motion.x() <= AREA_W - LOGO_W, "x вне области: " + motion.x());
        assertTrue(motion.y() >= 0 && motion.y() <= AREA_H - LOGO_H, "y вне области: " + motion.y());
    }
}
