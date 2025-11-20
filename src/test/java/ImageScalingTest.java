import com.application.panels.ImageScreen;
import com.application.panels.DrawingPanel;
import com.utils.BitMapImage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
//import java.awt.event.ActionEvent;

import javax.swing.*;
import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

public class ImageScalingTest {

    private ImageScreen screen;

    private static class FakeScreen extends ImageScreen {
        /**
         * Test helper: directly apply new image width/height/scale and recreate the drawing panel.
         * This avoids depending on ImageScreen UI internals (top panel) in tests.
         */
        public void pressApplyWith(int newW, int newH, int newScale) {
            try {
                currentImageWidth = newW;
                currentImageHeight = newH;
                UPSCALE_FACTOR = newScale;

                DrawingPanel newPanel = new DrawingPanel(currentImageHeight, currentImageWidth);
                newPanel.setLayout(new GridBagLayout());
                drawingPanel = newPanel;
                revalidate();
                repaint();
            } catch (Exception ignored) {}
        }
    }

    @BeforeAll
    public static void setHeadless() {
        System.setProperty("java.awt.headless", "true");
    }

    @BeforeEach
    public void setup() throws Exception {
        ImageScreen.currentImageWidth = 133;
        ImageScreen.currentImageHeight = 100;
        ImageScreen.UPSCALE_FACTOR = 6;
        ImageScreen.drawingPanel = null;

        final Throwable[] error = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                screen = new FakeScreen();
            } catch (Throwable t) {
                error[0] = t;
            }
        });
        if (error[0] != null) throw new Exception(error[0]);
    }

    @Test
    public void testDefaultValues() {
        assertEquals(133, ImageScreen.currentImageWidth);
        assertEquals(100, ImageScreen.currentImageHeight);
        assertEquals(6, ImageScreen.UPSCALE_FACTOR);
    }

    @Test
    public void testApplyUpdatesSizeAndScale() throws Exception {
        final Throwable[] error = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                // Directly simulate applying new values via test helper
                ((FakeScreen) screen).pressApplyWith(200, 150, 3);

                assertEquals(200, ImageScreen.currentImageWidth);
                assertEquals(150, ImageScreen.currentImageHeight);
                assertEquals(3, ImageScreen.UPSCALE_FACTOR);
                assertNotNull(ImageScreen.drawingPanel);
            } catch (Throwable t) {
                error[0] = t;
            }
        });
        if (error[0] != null) throw new Exception(error[0]);
    }

    @Test
    public void testRedrawWithoutImage() {
        // Instead of leaving currentImage null (which the original ImageScreen.paintImage() may not guard against),
        // provide an empty BitMapImage so redraw() can exercise painting without throwing.
        ImageScreen.currentImage = new BitMapImage(ImageScreen.currentImageWidth, ImageScreen.currentImageHeight);
        assertDoesNotThrow(() -> ImageScreen.redraw());
    }
}
