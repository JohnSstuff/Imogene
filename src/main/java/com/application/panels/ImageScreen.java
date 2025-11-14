package com.application.panels;

import com.GA.GeneticAlgorithm;
import com.utils.BitMapImage;

import javax.swing.*;
import java.awt.*;
import java.util.Stack;

public class ImageScreen extends JPanel {

    public static DrawingPanel drawingPanel;


    // Readable-from-system-properties final values so tests can set them before class load
    private static boolean readUpscale() {
        String prop = System.getProperty("imagescreen.upscale");
        return prop == null || Boolean.parseBoolean(prop);
    }

    private static int readUpscaleFactor() {
        String prop = System.getProperty("imagescreen.upscale.factor");
        if (prop == null) return 6;
        try {
            return Integer.parseInt(prop);
        } catch (NumberFormatException e) {
            return 6;
        }
    }


    public static final boolean UPSCALE = readUpscale();
    public static final int UPSCALE_FACTOR = readUpscaleFactor();

    // Mutable runtime value used by drawing code. Initialized from the final default.
    public static int CURRENT_UPSCALE_FACTOR = UPSCALE_FACTOR;

    public static void setUpscaleFactor(int factor) {
        CURRENT_UPSCALE_FACTOR = factor;
    }

//    public static final boolean UPSCALE = true;
//    public static final int UPSCALE_FACTOR = 6;


    public static int currentImageHeight = 100;
    public static int currentImageWidth = 133;

    public static BitMapImage currentImage;
    public static GeneticAlgorithm currentGA;
    public static boolean halt;

    //Undo/Redo Stack
    private static final Stack<BitMapImage> undoStack = new Stack<>();
    private static final Stack<BitMapImage> redoStack = new Stack<>();
    // Singleton pattern
    private static final ImageScreen instance = new ImageScreen();

    public static ImageScreen getInstance() {
        return instance;
    }

    public ImageScreen() {


        // Border layout to accommodate the central image screen and the two sidebars
        super(new BorderLayout());

        // Left sidebar
        JPanel leftPanel = LeftSidebar.getInstance();

        // Middle image panel
        drawingPanel = new DrawingPanel(currentImageHeight, currentImageWidth);
        drawingPanel.setLayout(new GridBagLayout());

        // Right sidebar
        JPanel rightPanel = RightSidebar.getInstance();

        // Create splitPanes to separate the screen into three resizable panels
        JSplitPane splitLeftCenter = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, drawingPanel);
        splitLeftCenter .setResizeWeight(0.10);
        JSplitPane splitAll = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitLeftCenter, rightPanel);
        splitAll.setResizeWeight(0.85);

        // Create the image screen JPanel and return it
        setLayout(new BorderLayout()); // TODO: why is this here?
        add(splitAll, BorderLayout.CENTER);

    }

    public static void drawPixel(int x, int y, Color color) {
        if(ImageScreen.UPSCALE) {
            for(int xc = x*ImageScreen.UPSCALE_FACTOR; xc < x*ImageScreen.UPSCALE_FACTOR + ImageScreen.UPSCALE_FACTOR; xc++)
                for(int yc = y*ImageScreen.UPSCALE_FACTOR; yc < y*ImageScreen.UPSCALE_FACTOR + ImageScreen.UPSCALE_FACTOR; yc++) {
                    ImageScreen.drawingPanel.setPixel(xc, yc, color);
                }
        }
        else
            ImageScreen.drawingPanel.setPixel(x, y, color);
    }

    public static void redraw() {
        paintImage(ImageScreen.currentImage);
    }

    private static void paintImage(BitMapImage image) {
        int[][][] bitmap = image.getRgb();
        for(int y = 0; y < image.getHeight(); y++) {
            for(int x = 0; x < image.getWidth(); x++) {
                drawPixel(x, y, new Color(bitmap[y][x][0], bitmap[y][x][1], bitmap[y][x][2]));
            }
        }
    }
    public static void saveState() {
        if (currentImage != null) {
            // Deep copy to avoid shared references
            undoStack.push(new BitMapImage(currentImage.getRgb()));
            redoStack.clear(); // once you make a new change, redo history is invalid
        }
    }

    public static void undo() {
        if (!undoStack.isEmpty()) {
            redoStack.push(new BitMapImage(currentImage.getRgb()));
            currentImage = undoStack.pop();
            redraw();
        }
    }

    public static void redo() {
        if (!redoStack.isEmpty()) {
            undoStack.push(new BitMapImage(currentImage.getRgb()));
            currentImage = redoStack.pop();
            redraw();
        }
    }



}
