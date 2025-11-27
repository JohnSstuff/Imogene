package uk.ac.kent.application;

import uk.ac.kent.GA.GeneticAlgorithm;
import uk.ac.kent.gen.IndividualImage;
import uk.ac.kent.application.panels.ApplicationWindow;
import uk.ac.kent.application.panels.ImageScreen;
import uk.ac.kent.utils.ImageRW;


import javax.imageio.stream.FileImageOutputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Random;

public class Application {

    public static Random rng = new Random();

    public static void main(String[] args) {

        // Set up fonts to be used in the GUI
        FontManager.configureFonts();

        // Create and display the application window
        ApplicationWindow window = ApplicationWindow.getInstance();
        window.setVisible(true);

    }

    // TODO: move out of Application class
    public static void saveGAAsGIF() {
        try (ImageOutputStream output = new FileImageOutputStream(new File("out/" + System.currentTimeMillis() + ".gif"))) {
            Converter writer = new Converter(output,
                    BufferedImage.TYPE_INT_RGB, 100, true); // 100 ms/frame, loop

            GeneticAlgorithm ga = ImageScreen.currentGA;
            if (ga == null) return;

            List<IndividualImage> images = ga.history.getAllCopies();

            for (IndividualImage frame : images) {
                writer.writeToSequence(ImageRW.toBufferedImage(frame.getImage()));
            }
            writer.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
