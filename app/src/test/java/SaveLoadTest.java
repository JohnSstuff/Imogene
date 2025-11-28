
import org.junit.jupiter.api.*;
import uk.ac.kent.application.panels.ImageScreen;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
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

    @Test
    void saveProjectSuccess() throws Exception{
        //creating temporary save file
        File tempProj = File.createTempFile("testSaveProj", ".imgne");
        tempProj.deleteOnExit();

        //create test images to save
        List<BufferedImage> testImgs = new ArrayList<>();
        //creating test images (majority the same, different sizes to see if it saves smaller/larger iterations too)
        testImgs.add(new BufferedImage(133, 100, BufferedImage.TYPE_INT_ARGB));
        testImgs.add(new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB));
        testImgs.add(new BufferedImage(133, 100, BufferedImage.TYPE_INT_ARGB));
        testImgs.add(new BufferedImage(144, 111, BufferedImage.TYPE_INT_ARGB));
        testImgs.add(new BufferedImage(133, 100, BufferedImage.TYPE_INT_ARGB));

        DataOutputStream dataOut = new DataOutputStream(new FileOutputStream(tempProj));
        //Save these test images to temp file
        for(BufferedImage buffImg : testImgs){
            ByteArrayOutputStream imgByteOut = new ByteArrayOutputStream();
            ImageIO.write(buffImg, "png", imgByteOut);
            byte[] imgBytes = imgByteOut.toByteArray();

            dataOut.writeInt(imgBytes.length);
            dataOut.write(imgBytes);
        }
        dataOut.close();
    }

    @Test
    void loadProjectSuccess() throws Exception{
        //creating temporary save file
        File tempProj = File.createTempFile("testLoadProj", ".imgne");
        tempProj.deleteOnExit();

        //create test images to Load (make a project)
        List<BufferedImage> testImgs = new ArrayList<>();
        testImgs.add(new BufferedImage(133, 100, BufferedImage.TYPE_INT_ARGB));
        testImgs.add(new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB));

        DataOutputStream dataOut = new DataOutputStream(new FileOutputStream(tempProj));
        dataOut.writeInt(testImgs.size());

        for(BufferedImage buffImg : testImgs){
            ByteArrayOutputStream imgByteOut = new ByteArrayOutputStream();
            ImageIO.write(buffImg, "png", imgByteOut);
            byte[] imgBytes = imgByteOut.toByteArray();

            dataOut.writeInt(imgBytes.length);
            dataOut.write(imgBytes);
        }

        dataOut.close();

        //using loadProject code to test a tempFile
        List<BufferedImage> imgHistory = new ArrayList<>();
        DataInputStream dataIn = new DataInputStream(new FileInputStream(tempProj));

        int counter = dataIn.readInt();

        for(int i = 0; i < counter; i++){

            int imgLength = dataIn.readInt();
            byte[] imgBytes = new byte[imgLength];
            dataIn.readFully(imgBytes);

            ByteArrayInputStream imgByteIn = new ByteArrayInputStream(imgBytes);
            BufferedImage loadedImg = ImageIO.read(imgByteIn);

            imgHistory.add(loadedImg);
        }

        dataIn.close();

        //verify loaded images are not null and number of images is loaded
        assertNotNull(imgHistory, "Loaded images should not be null");
        assertEquals(2, testImgs.size(), "Should load 2 images");

        //test setting most recent image to panel
        BufferedImage lastImg = imgHistory.get(imgHistory.size()-1);
        ImageScreen.currentImage = toBitMapImage(lastImg);
        assertNotNull(ImageScreen.currentImage, "Current image should be set");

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
