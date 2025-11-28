
package uk.ac.kent.application.panels;

import uk.ac.kent.GA.GeneticAlgorithm;
import uk.ac.kent.gen.BitMapImage;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.Stack;
//added for load project
import java.util.List;
import java.util.ArrayList;


public class ImageScreen extends JPanel {

    public static DrawingPanel drawingPanel;

    // Make UPSCALE mutable so tests and runtime can toggle it
    public static boolean UPSCALE = true;
    public static int UPSCALE_FACTOR = 6;

    //Undo/Redo Stack
    private static final Stack<BitMapImage> undoStack = new Stack<>();
    private static final Stack<BitMapImage> redoStack = new Stack<>();

    //initialising img history here
    private static final List<BufferedImage> imgHistory = new ArrayList<BufferedImage>();


    public static int currentImageHeight = 100;
    public static int currentImageWidth = 133;

    public static BitMapImage currentImage;
    public static GeneticAlgorithm currentGA;
    public static boolean halt;


    //Keep a reference to the split pane to update the drawing panel later
    private final JSplitPane splitLeftCenter;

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
        splitLeftCenter = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, drawingPanel);
        splitLeftCenter.setResizeWeight(0.10);
        JSplitPane splitAll = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitLeftCenter, rightPanel);
        splitAll.setResizeWeight(0.85);

        // Add control panel for resizing & scaling
        JPanel controlPanel = createControlPanel();

        // Add everything to main panel
        setLayout(new BorderLayout());
        add(controlPanel, BorderLayout.NORTH);  // Controls at the top
        add(splitAll, BorderLayout.CENTER);

    }

    /**
     * Creates a small control panel at the top of the window with:
     * width, height, upscale factor and apply changes button
     */
    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));

        //Spinners for user input
        JSpinner widthSpinner = new JSpinner(new SpinnerNumberModel(currentImageWidth, 10, 2000, 10));
        JSpinner heightSpinner = new JSpinner(new SpinnerNumberModel(currentImageHeight, 10, 2000, 10));
        JSpinner upscaleSpinner = new JSpinner(new SpinnerNumberModel(UPSCALE_FACTOR, 1, 20, 1));

        JButton applyButton = new JButton("Apply Changes");

        //Add components to panel
        panel.add(new JLabel("Width:"));
        panel.add(widthSpinner);
        panel.add(new JLabel("Height:"));
        panel.add(heightSpinner);
        panel.add(new JLabel("Upscale:"));
        panel.add(upscaleSpinner);
        panel.add(applyButton);

        applyButton.addActionListener(this::applyButtonAction);

        return panel;
    }

    /**
     * Apply Changes button:
     * Updates the static image size and upscale factor, replaces the drawing panel in the split pane, and redraws the image if one is loaded.
     */
    private void applyButtonAction(ActionEvent e) {

        //Find the Jspinner components from the control panel
        JSpinner widthSpinner = null;
        JSpinner heightSpinner = null;
        JSpinner upscaleSpinner = null;

        Component north = ((BorderLayout) this.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (north instanceof JPanel) {
            Component[] comps = ((JPanel) north).getComponents();
            int spinnerCount = 0;
            for (Component c : comps) {
                if (c instanceof JSpinner) {
                    if (spinnerCount == 0) widthSpinner = (JSpinner) c;
                    else if (spinnerCount == 1) heightSpinner = (JSpinner) c;
                    else if (spinnerCount == 2) upscaleSpinner = (JSpinner) c;
                    spinnerCount++;
                }
            }
        }

        if (widthSpinner == null || heightSpinner == null || upscaleSpinner == null) {
            return;
        }

        //Get values
        int newWidth = (int) widthSpinner.getValue();
        int newHeight = (int) heightSpinner.getValue();
        int newScale = (int) upscaleSpinner.getValue();

        //Update values
        currentImageWidth = newWidth;
        currentImageHeight = newHeight;
        UPSCALE_FACTOR = newScale;

        //Replace existing drawing pane; with new one of updated size
        DrawingPanel newPanel = new DrawingPanel(currentImageHeight, currentImageWidth);
        newPanel.setLayout(new GridBagLayout());
        if (splitLeftCenter != null) {
            splitLeftCenter.setRightComponent(newPanel);
        }
        drawingPanel = newPanel;

        revalidate();
        repaint();

        // Redraw if we have an image loaded
        if (currentImage != null) {
            redraw();
        }

        //Confirmation message
        JOptionPane.showMessageDialog(null,
                "Updated image size to " + newWidth + "x" + newHeight +
                        " with upscale factor " + newScale,
                "Settings Applied", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void drawPixel(int x, int y, Color color) {
        if (ImageScreen.UPSCALE) {
            for (int xc = x * ImageScreen.UPSCALE_FACTOR; xc < x * ImageScreen.UPSCALE_FACTOR + ImageScreen.UPSCALE_FACTOR; xc++)
                for (int yc = y * ImageScreen.UPSCALE_FACTOR; yc < y * ImageScreen.UPSCALE_FACTOR + ImageScreen.UPSCALE_FACTOR; yc++) {
                    ImageScreen.drawingPanel.setPixel(xc, yc, color);
                }
        } else
            ImageScreen.drawingPanel.setPixel(x, y, color);
    }

    public static void redraw() {
        if (ImageScreen.currentImage == null) return;
        paintImage(ImageScreen.currentImage);
    }

    private static void paintImage(BitMapImage image) {
        if (image == null) return;
        int[][][] bitmap = image.getRgb();

        int height = bitmap.length;
        int width = (height > 0 ? bitmap[0].length : 0);

        // Update the stored dimensions to match the actual image
        currentImageHeight = height;
        currentImageWidth = width;

        // Create a new DrawingPanel with the correct size
        DrawingPanel newPanel = new DrawingPanel(height, width);
        newPanel.setLayout(new GridBagLayout());

        // Replace the old panel
        ImageScreen instance = ImageScreen.getInstance();
        if (instance.splitLeftCenter != null) {
            instance.splitLeftCenter.setRightComponent(newPanel);
        }
        drawingPanel = newPanel;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                drawPixel(x, y, new Color(bitmap[y][x][0], bitmap[y][x][1], bitmap[y][x][2]));
            }
        }

        instance.revalidate();
        instance.repaint();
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

    //making a helper to fill undo and redo stack so we can access previous versions of the loaded file
    public static void loadImgHistory(List<BufferedImage> imgHistory){
        //clear stacks to prevent mixing with other loaded projects within same session
        undoStack.clear();
        redoStack.clear();

        //add all images except most recent to the undo stack
        //Most recent image is set as the current image
        for(int i = 0; i < imgHistory.size() - 1; i++){
            BufferedImage buffImg = imgHistory.get(i);
            BitMapImage bmImg = LeftSidebar.toBitMapImage(buffImg);

            //adding each image generation to the undo stack
            undoStack.push(bmImg);
        }
    }



}