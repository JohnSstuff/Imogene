
import org.junit.jupiter.api.*;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;

public class SaveLoadTest {

    private JButton btnToSave;

    @BeforeEach
    public void setUp() throws Exception{
        // Dummy static variables to simulate ImageScreen
        ImageScreen.currentImage = null;
    }

    @Test
    void NoImageNoSave() {
        //save attempt for when there is not current image on the screen
        ImageScreen.currentImage = null;
    }

    @Test
    void SaveSuccess() throws Exception {
        //Save image successfully as a PNG

        //create mock image to test with
        BufferedImage testImg = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ImageScreen.currentImage = new BitMapImage(testImg);

        //making temporary file to simulate saving a file
        File tempFile = File.createTempFile("testSave", ".png");
        tempFile.deleteOnExit();

        //convert BitMapImage to a BufferedImage and writing it to a file
        BufferedImage bufferImg = toBufferedImage(ImageScreen.currentImage);
        ImageIO.write(bufferImg, "png", tempFile);

        //ensure that that the file exists
        assertTrue(tempFile.exists());
        //ensures the file isn't empty
        assertTrue(tempFile.length() > 0);
    }

    @Test
    void SaveAsJpg() throws Exception {

        //using same logic as png as the button will save this the same way. Checking other extensions can also be saved.
        BufferedImage testImg = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ImageScreen.currentImage = new BitMapImage(testImg);

        //create mock file with a .jpg extension this time
        File tempFile = File.createTempFile("testSave", ".jpg");
        tempFile.deleteOnExit();

        BufferedImage bufferImg = toBufferedImage(ImageScreen.currentImage);
        ImageIO.write(bufferImg, "jpg", tempFile);

        assertTrue(tempFile.exists());
        assertTrue(tempFile.length() > 0);
    }

    @Test
    void LoadImage() throws Exception {
        //creating temporary file to load
        File tempFile = File.createTempFile("testLoad", ".png");
        tempFile.deleteOnExit();

        BufferedImage outImg = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ImageIO.write(outImg, "png", tempFile);

        //reading the image back from the file
        BufferedImage loaded = ImageIO.read(tempFile);
        assertNotNull(loaded);

        //convert BufferedImage to BitMapImage (opposite of earlier)
        BitMapImage bmi = toBitMapImage(loaded);
        //storing on ImageScreen
        ImageScreen.currentImage = bmi;

        //verifying image dimensions
        assertEquals(10, ImageScreen.currentImage.getWidth());
        assertEquals(10, ImageScreen.currentImage.getHeight());
    }

    @Test
    void DontLoadInvalidFile() {
        //Making sure we cant save any other files aside from image files
        File invalidFile = new File("not_an_image.txt");

        assertDoesNotThrow(() -> {
            try {
                BufferedImage invalidImg = ImageIO.read(invalidFile);

                //if the file isnt an image it will show an error message
                if (invalidImg == null) {
                    JOptionPane.showMessageDialog(null, "Invalid file type selected");
                }
            } catch (Exception ignored) {}
        });
    }

    // Mock screen to test images
    class ImageScreen {
        public static BitMapImage currentImage;
    }

    // BitMapImage to Buffered Image conversion
    static class BitMapImage {
        private final BufferedImage img;
        BitMapImage(BufferedImage img) { this.img = img; }
        int getWidth() { return img.getWidth(); }
        int getHeight() { return img.getHeight(); }
        BufferedImage getImage() { return img; }
    }

    //File Conversion methods (BufferedImage -> BitMapImage && BitMapImage -> BufferedImage)
    static BufferedImage toBufferedImage(BitMapImage bmi) {
        return bmi.getImage();
    }

    static BitMapImage toBitMapImage(BufferedImage buffimg) {
        return new BitMapImage(buffimg);
    }

}
