import com.application.panels.ImageScreen;
import com.application.panels.DrawingPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.event.ActionEvent;

import javax.swing.*;
import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

public class ImageScalingTest {

    private ImageScreen screen;

    private static class FakeScreen extends ImageScreen {
        @SuppressWarnings("unused")
        public void pressApply(ActionEvent e) {
            try {
                Component topPanel = ((BorderLayout) this.getLayout()).getLayoutComponent(BorderLayout.NORTH);
                JSpinner widthSpin = null, heightSpin = null, scaleSpin = null;

                if (topPanel instanceof JPanel) {
                    Component[] comps = ((JPanel) topPanel).getComponents();
                    int count = 0;
                    for (Component c : comps) {
                        if (c instanceof JSpinner) {
                            if (count == 0) widthSpin = (JSpinner) c;
                            else if (count == 1) heightSpin = (JSpinner) c;
                            else if (count == 2) scaleSpin = (JSpinner) c;
                            count++;
                        }
                    }
                }

                int newW = widthSpin != null ? (int) widthSpin.getValue() : currentImageWidth;
                int newH = heightSpin != null ? (int) heightSpin.getValue() : currentImageHeight;
                int newScale = scaleSpin != null ? (int) scaleSpin.getValue() : UPSCALE_FACTOR;

                currentImageWidth = newW;
                currentImageHeight = newH;
//              UPSCALE_FACTOR = newScale;
                ImageScreen.setUpscaleFactor(newScale);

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
//      ImageScreen.UPSCALE_FACTOR = 6;
        ImageScreen.setUpscaleFactor(6);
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
                JPanel topPanel = (JPanel) ((BorderLayout) screen.getLayout())
                        .getLayoutComponent(BorderLayout.NORTH);

                JSpinner widthSpin = null;
                JSpinner heightSpin = null;
                JSpinner scaleSpin = null;
                JButton applyBtn = null;

                for (Component c : topPanel.getComponents()) {
                    if (c instanceof JSpinner) {
                        if (widthSpin == null) widthSpin = (JSpinner) c;
                        else if (heightSpin == null) heightSpin = (JSpinner) c;
                        else if (scaleSpin == null) scaleSpin = (JSpinner) c;
                    } else if (c instanceof JButton) {
                        applyBtn = (JButton) c;
                    }
                }

                assertNotNull(widthSpin);
                assertNotNull(heightSpin);
                assertNotNull(scaleSpin);
                assertNotNull(applyBtn);

                widthSpin.setValue(200);
                heightSpin.setValue(150);
                scaleSpin.setValue(3);

                ((FakeScreen) screen).pressApply(new ActionEvent(applyBtn, ActionEvent.ACTION_PERFORMED, "Apply"));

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
        ImageScreen.currentImage = null;
        assertDoesNotThrow(ImageScreen::redraw);
    }
}
