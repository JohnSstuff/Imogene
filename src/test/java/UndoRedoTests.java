import com.application.FontManager;
import com.application.panels.ApplicationWindow;
import com.application.panels.ImageScreen;
import com.application.panels.LeftSidebar;
import com.utils.BitMapImage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;


public class UndoRedoTests {
    private final Random random = new Random();
    @Test
    public void testUndoRedo() {

        //Let's make our original
        BitMapImage original = new BitMapImage(ImageScreen.currentImage.getRgb());
        //Save the screen state
        ImageScreen.saveState();

        //Next lets change the image!
        BitMapImage modified = new BitMapImage(ImageScreen.currentImage.getRgb());
        int[][][] rgb = modified.getRgb();
        for (int y = 0; y < modified.getHeight()-1; y++) {
            for (int x = 0; x < modified.getWidth()-1; x++) {
                rgb[y][x][0] = random.nextInt(256);
                rgb[y][x][1] = random.nextInt(256);
                rgb[y][x][2] = random.nextInt(256);
            }
        }
        modified.setRgb(rgb);


        //Next lets compare the two images and check they are different
        assertNotEquals(original, modified);

        //Now lets undo the changes
        ImageScreen.undo();
        BitMapImage undo = new BitMapImage(ImageScreen.currentImage.getRgb());
        assertEquals(original.getRgb(), undo.getRgb());

        //Now Lets Redo the changes
        //The modified should be equal to the redo
        ImageScreen.redo();
        BitMapImage redo = new BitMapImage(ImageScreen.currentImage.getRgb());
        assertEquals(modified.getRgb(), redo.getRgb());
    }


    @BeforeAll
    public static void init() {
        //Set AWT headless as we are running testing
        System.setProperty("java.awt.headless", "true");

        // Set up fonts to be used in the GUI
        FontManager.configureFonts();

        // Initialize a base image for testing
        ImageScreen.currentImage = new BitMapImage(100, 100);  // small test image
        ImageScreen.redraw();

    }

}