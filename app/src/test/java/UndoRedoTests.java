
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.kent.application.FontManager;
import uk.ac.kent.application.panels.ImageScreen;
import uk.ac.kent.utils.BitMapImage;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;


public class UndoRedoTests {
    private final Random random = new Random();

    @BeforeEach
    public void resetImage() {
        // Reset to a fresh image before each test
        ImageScreen.currentImage = new BitMapImage(100, 100);
        ImageScreen.redraw();
    }

    @Test
    public void testUndoRedo() {
        // Let's make our original
        BitMapImage original = new BitMapImage(ImageScreen.currentImage.getRgb());
        // Save the screen state
        ImageScreen.saveState();

        // Next lets change the image!
        BitMapImage modified = new BitMapImage(ImageScreen.currentImage.getRgb());
        int[][][] rgb = modified.getRgb();
        for (int y = 0; y < modified.getHeight() - 1; y++) {
            for (int x = 0; x < modified.getWidth() - 1; x++) {
                rgb[y][x][0] = random.nextInt(256);
                rgb[y][x][1] = random.nextInt(256);
                rgb[y][x][2] = random.nextInt(256);
            }
        }
        modified.setRgb(rgb);

        // Next lets compare the two images and check they are different
        assertNotEquals(original, modified);

        // Now lets undo the changes
        ImageScreen.undo();
        BitMapImage undo = new BitMapImage(ImageScreen.currentImage.getRgb());
        assertEquals(original.getRgb(), undo.getRgb());

        // Now Lets Redo the changes
        // The modified should be equal to the redo
        ImageScreen.redo();
        BitMapImage redo = new BitMapImage(ImageScreen.currentImage.getRgb());
        assertEquals(modified.getRgb(), redo.getRgb());
    }

    @Test
    public void testMultipleUndos() {
        // Save initial state
        BitMapImage state0 = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.saveState();

        // Make first change
        modifyImageRandomly();
        BitMapImage state1 = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.saveState();

        // Make second change
        modifyImageRandomly();
        BitMapImage state2 = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.saveState();

        // Make third change
        modifyImageRandomly();
        BitMapImage state3 = new BitMapImage(ImageScreen.currentImage.getRgb());

        // Undo back to state2
        ImageScreen.undo();
        assertArrayEquals(state2.getRgb(), ImageScreen.currentImage.getRgb());

        // Undo back to state1
        ImageScreen.undo();
        assertArrayEquals(state1.getRgb(), ImageScreen.currentImage.getRgb());

        // Undo back to state0
        ImageScreen.undo();
        assertArrayEquals(state0.getRgb(), ImageScreen.currentImage.getRgb());
    }

    @Test
    public void testMultipleRedos() {
        // Create a history of states
        BitMapImage state0 = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.saveState();

        modifyImageRandomly();
        BitMapImage state1 = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.saveState();

        modifyImageRandomly();
        BitMapImage state2 = new BitMapImage(ImageScreen.currentImage.getRgb());

        // Undo twice
        ImageScreen.undo();
        ImageScreen.undo();
        assertArrayEquals(state0.getRgb(), ImageScreen.currentImage.getRgb());

        // Redo once
        ImageScreen.redo();
        assertArrayEquals(state1.getRgb(), ImageScreen.currentImage.getRgb());

        // Redo again
        ImageScreen.redo();
        assertArrayEquals(state2.getRgb(), ImageScreen.currentImage.getRgb());
    }

    @Test
    public void testUndoWithoutSave() {
        // Try to undo when there's nothing to undo
        // Should not throw exception and image should remain unchanged
        BitMapImage before = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.undo();
        BitMapImage after = new BitMapImage(ImageScreen.currentImage.getRgb());

        assertArrayEquals(before.getRgb(), after.getRgb());
    }

    @Test
    public void testRedoWithoutUndo() {
        // Try to redo when there's nothing to redo
        // Should not throw exception and image should remain unchanged
        BitMapImage before = new BitMapImage(ImageScreen.currentImage.getRgb());
        ImageScreen.redo();
        BitMapImage after = new BitMapImage(ImageScreen.currentImage.getRgb());

        assertArrayEquals(before.getRgb(), after.getRgb());
    }

    @Test
    public void testUndoRedoPreservesImageDimensions() {
        ImageScreen.saveState();

        int originalWidth = ImageScreen.currentImage.getWidth();
        int originalHeight = ImageScreen.currentImage.getHeight();

        modifyImageRandomly();
        ImageScreen.undo();

        assertEquals(originalWidth, ImageScreen.currentImage.getWidth());
        assertEquals(originalHeight, ImageScreen.currentImage.getHeight());
    }

    @Test
    public void testLongUndoRedoChain() {
        // Test a longer sequence of operations
        BitMapImage[] states = new BitMapImage[5];
        states[0] = new BitMapImage(ImageScreen.currentImage.getRgb());

        // Create a chain of 5 modifications
        for (int i = 1; i < 5; i++) {
            ImageScreen.saveState();
            modifyImageRandomly();
            states[i] = new BitMapImage(ImageScreen.currentImage.getRgb());
        }

        // Undo all the way back
        for (int i = 3; i >= 0; i--) {
            ImageScreen.undo();
            assertArrayEquals(states[i].getRgb(), ImageScreen.currentImage.getRgb());
        }

        // Redo all the way forward
        for (int i = 1; i < 5; i++) {
            ImageScreen.redo();
            assertArrayEquals(states[i].getRgb(), ImageScreen.currentImage.getRgb());
        }
    }

    @Test
    public void testUndoRedoWithSpecificPixelChanges() {
        // Test with controlled pixel changes for precise verification
        ImageScreen.saveState();

        BitMapImage original = new BitMapImage(ImageScreen.currentImage.getRgb());

        // Change a specific pixel
        int[][][] rgb = ImageScreen.currentImage.getRgb();
        rgb[10][10][0] = 255;  // Red
        rgb[10][10][1] = 0;
        rgb[10][10][2] = 0;
        ImageScreen.currentImage.setRgb(rgb);

        BitMapImage modified = new BitMapImage(ImageScreen.currentImage.getRgb());

        // Verify the pixel was changed
        assertEquals(255, modified.getRgb()[10][10][0]);
        assertEquals(0, modified.getRgb()[10][10][1]);
        assertEquals(0, modified.getRgb()[10][10][2]);

        // Undo and verify pixel is restored
        ImageScreen.undo();
        assertArrayEquals(original.getRgb()[10][10], ImageScreen.currentImage.getRgb()[10][10]);

        // Redo and verify pixel is changed again
        ImageScreen.redo();
        assertEquals(255, ImageScreen.currentImage.getRgb()[10][10][0]);
    }

    // Helper method to modify image with random colors
    private void modifyImageRandomly() {
        int[][][] rgb = ImageScreen.currentImage.getRgb();
        for (int y = 0; y < ImageScreen.currentImage.getHeight(); y++) {
            for (int x = 0; x < ImageScreen.currentImage.getWidth(); x++) {
                rgb[y][x][0] = random.nextInt(256);
                rgb[y][x][1] = random.nextInt(256);
                rgb[y][x][2] = random.nextInt(256);
            }
        }
        ImageScreen.currentImage.setRgb(rgb);
    }

    // Helper method to compare 3D arrays
    private boolean arraysEqual(int[][][] arr1, int[][][] arr2) {
        if (arr1.length != arr2.length) return false;
        for (int i = 0; i < arr1.length; i++) {
            if (arr1[i].length != arr2[i].length) return false;
            for (int j = 0; j < arr1[i].length; j++) {
                if (!java.util.Arrays.equals(arr1[i][j], arr2[i][j])) {
                    return false;
                }
            }
        }
        return true;
    }

    @BeforeAll
    public static void init() {
        // Set AWT headless as we are running testing
        System.setProperty("java.awt.headless", "true");

        // Set up fonts to be used in the GUI
        FontManager.configureFonts();

        // Initialize a base image for testing
        ImageScreen.currentImage = new BitMapImage(100, 100);
        ImageScreen.redraw();
    }
}