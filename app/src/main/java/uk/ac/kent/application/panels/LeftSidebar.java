package uk.ac.kent.application.panels;

import uk.ac.kent.API.FilterConnector;
import uk.ac.kent.API.GenerationConnector;
import uk.ac.kent.gen.ImageGenerator;
import uk.ac.kent.gen.RandomColorGeneration;
import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.gen.ImageUtils;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// These will help with saving the image
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.awt.image.BufferedImageFilter;
import java.io.*;
//using fileChooser so we can filter file types to save as
import javax.swing.filechooser.FileNameExtensionFilter;
//importing ArrayList so that we can save the image history of imogene.
import java.nio.Buffer;
import java.util.ArrayList;
import java.util.List;

import static uk.ac.kent.application.panels.ImageScreen.saveState;

public class LeftSidebar extends JPanel {

    // Singleton pattern
    private static final LeftSidebar instance = new LeftSidebar();

    public static LeftSidebar getInstance() {
        return instance;
    }

    private boolean remote = false;

    // Buttons moved out for visibility customisation
    private final JButton generateRandom;
    private final JButton generateColour;
    private final JButton filterGrayscale;
    private final JButton filterSmoothSoft;
    private final JButton filterSmoothMedium;
    private final JButton filterSmoothHard;
    private final JButton filterInvert;
    private final JButton redRebalance;
    private final JButton greenRebalance;
    private final JButton blueRebalance;
    private final JButton btnRedOntoGreen;
    private final JButton btnGreenOntoBlue;
    private final JButton btnBlueOntoRed;
    private final JButton btnHueOntoSaturation;
    private final JButton btnSaturationOntoLightness;
    private final JButton btnLightnessOntoHue;
    //Adding save and load buttons here
    private JButton btnToSave;
    private JButton btnToLoad;
    private JButton btnSaveProj;
    private JButton btnLoadProj;
    //Adding an ArrayList to save history of edited images
    private static List<BufferedImage> imgHistory = new ArrayList<BufferedImage>();
    //created this so we can get the index of images loaded(Will allow the user to backtrack and look at old iterations using undo/redo)
    private static int imgHistoryIndex = -1;

    JButton btnUndo = new JButton("Undo");
    JButton btnRedo = new JButton("Redo");

    public LeftSidebar() {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel lblGeneration = new JLabel("Generation");
        generateRandom = new JButton("Generate Random");
        generateRandom.addActionListener(_ -> {
            if (remote) {
                try {
                    saveState();
                    ImageScreen.currentImage = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_BITMAP, ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                saveState();
                ImageScreen.currentImage = ImageGenerator.randomPixels(ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        //Save file button actions
        JLabel labelSaveOrLoad = new JLabel("Save/Load");
        btnToSave = new JButton("Save Image");
        btnToSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                //If there's no present image then we dont save one
                if (ImageScreen.currentImage == null) {
                    JOptionPane.showMessageDialog(null, "No current image");
                    return;
                }

                //Creating a file chooser so we can select where to put the file we want to save
                JFileChooser chooseFiles = new JFileChooser();
                //extensions to different file types so it can be saved as more than a PNG
                FileNameExtensionFilter fTypes = new FileNameExtensionFilter("Image files", "png", "jpg", "jpeg", "gif");
                chooseFiles.setFileFilter(fTypes);

                /*
                 *int value used as System.out.println(chooseFiles.showOpenDialog(null)); uses integers to show you whether or not you've saved a file
                 * 1 = failed/cancelled save
                 * 0 = Saved correctly
                 */
                int saving = chooseFiles.showSaveDialog(null);
                if (saving == JFileChooser.APPROVE_OPTION) {
                    File chosenFile = chooseFiles.getSelectedFile();
                    String path = chosenFile.getAbsolutePath();

                    // Only add png if user doesnt specify extension
                    if (!path.toLowerCase().matches(".*\\.(png|jpg|jpeg|gif)$")) {
                        chosenFile = new File(path + ".png");
                    }

                    try {
                        //Convert BitMapImage to BufferedImage so it can be written to a file
                        BufferedImage bufferImg = toBufferedImage(ImageScreen.currentImage);

                        //Defaults to png but user can use any of the file extensions attached
                        //added gif here because genetic algorithm also offers to save it as a gif
                        String format = "png";
                        String name = chosenFile.getName().toLowerCase();
                        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) format = "jpg";
                        else if (name.endsWith(".gif")) format = "gif";

                        //Writes the new file which can now be saved
                        ImageIO.write(bufferImg, format, chosenFile);
                        JOptionPane.showMessageDialog(null,
                                "Image saved!");
                    } catch(Exception e1){
                        //Tells the user if the image fails to save
                        JOptionPane.showMessageDialog(null, "image save failed");
                    }
                    /*
                    * This was used to debug and read an output. Returns integer
                    *System.out.println(chooseFiles.showOpenDialog(null));
                     */
                }
            }
        });

        //Save project button actions
        btnSaveProj = new JButton("Save Project");
        //Creating a list of type BufferedImage so we can save previous image generations of the
        //Creating a list that we can save each generated image to
        btnSaveProj.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if(ImageScreen.currentImage == null) {
                    JOptionPane.showMessageDialog(null, "No current image");
                    return;
                }

                JFileChooser chooseFiles = new JFileChooser();
                FileNameExtensionFilter fileTypes = new FileNameExtensionFilter("Project Files", "imgne");
                chooseFiles.setFileFilter(fileTypes);

                int saving = chooseFiles.showSaveDialog(null);
                if(saving == JFileChooser.APPROVE_OPTION) {

                    File newFile = chooseFiles.getSelectedFile();
                    String path = newFile.getAbsolutePath();

                    //Exclusively save imogene files
                    if (!path.toLowerCase().endsWith(".imgne")) {
                        newFile = new File(path + ".imgne");
                    }

                    try{
                        //setup to write file
                        //using DataOutputStream to write image data as bytes
                        DataOutputStream dataOut = new DataOutputStream(new FileOutputStream(newFile));

                        //writing out how many images are in the project file
                        dataOut.writeInt(imgHistory.size());

                            for (int i = 0; i < imgHistory.size(); i++) {
                                BufferedImage img = imgHistory.get(i);

                                //convert images to png bytes and write them to the project file
                                ByteArrayOutputStream imgByteOut = new ByteArrayOutputStream();
                                ImageIO.write(img, "png", imgByteOut);
                                byte[] imgBytes = imgByteOut.toByteArray();

                                //write image size and image bytes
                                dataOut.writeInt(imgBytes.length);
                                dataOut.write(imgBytes);
                            }

                        //close streams when new file is written
                        dataOut.close();

                        JOptionPane.showMessageDialog(null, "Project saved successfully!(" + imgHistory.size() + "past edits saved)");

                    } catch(Exception e1){
                        JOptionPane.showMessageDialog(null, "Project save failed " + e1.getMessage());
                    }
                }
            }
        });

        //load file button actions
        btnToLoad = new JButton("Load Image");
        btnToLoad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooseFiles = new JFileChooser();

                //exclusively to save Image files
                FileNameExtensionFilter loadImages = new FileNameExtensionFilter(
                        "Image files", "png", "jpg", "jpeg", "gif", "bmp"
                );
                chooseFiles.setFileFilter(loadImages);

                //Same logic as the save button. If the user clicks load then it will allow them to load a file
                int loading = chooseFiles.showOpenDialog(null);
                if (loading == JFileChooser.APPROVE_OPTION) {
                    File selFile = chooseFiles.getSelectedFile();

                    try {
                        // Reading the selected file and loading the image (hence the name)
                        BufferedImage loadingImage = ImageIO.read(selFile);

                        //if theres no file/image to load it'll send an error message
                        //Also won't allow  file types other than the ones specified
                        if (loadingImage == null) {
                            JOptionPane.showMessageDialog(null, "Invalid file type selected");
                            return;
                        }

                        // Converting BufferedImage back to a bitmap image
                        BitMapImage loadedFile = toBitMapImage(loadingImage);

                        // Storing the image so ImageScreen knows what to draw/upload
                        ImageScreen.currentImage = loadedFile;
                        //Getting image dimensions
                        ImageScreen.currentImageHeight = loadedFile.getHeight();
                        ImageScreen.currentImageWidth = loadedFile.getWidth();

                        //Uploads image to the DrawingPanel
                        ImageScreen.redraw();
                        //Repaint the image panel
                        ImageScreen.getInstance().revalidate();
                        ImageScreen.getInstance().repaint();

                        JOptionPane.showMessageDialog(null,
                                "Image loaded successfully");

                    } catch (Exception x){
                        JOptionPane.showMessageDialog(null, "image load failed");
                    }

                }
            }
        });

        btnLoadProj = new JButton("Load Project");
        btnLoadProj.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooseFiles = new JFileChooser();
                //Exclusively save imogene files
                FileNameExtensionFilter loadProjs = new FileNameExtensionFilter("Project Files", "imgne");
                chooseFiles.setFileFilter(loadProjs);

                //clear current image history before loading a new project
                imgHistory.clear();

                int loading1 = chooseFiles.showOpenDialog(null);
                if(loading1 == chooseFiles.APPROVE_OPTION){
                    try{

                        //using DataInputStream to read the information from the selected project file so we can read image bytes (PNG Image)
                        DataInputStream dataIn = new DataInputStream(new FileInputStream(chooseFiles.getSelectedFile()));

                        //counting amount of images in the project file itself
                        int counter = dataIn.readInt();

                        //read each image in the file
                        for(int i = 0; i < counter; i++){

                            //reads image size of each saved image
                            int imgLength = dataIn.readInt();
                            //creating a byte array to hold png image data
                            byte[] imgBytes = new byte[imgLength];
                            //reads image bytes from file to the array
                            dataIn.readFully(imgBytes);

                            //wrapping byte array into the stream so it can be read
                            ByteArrayInputStream imgByteIn = new ByteArrayInputStream(imgBytes);
                            //convert png bytes to a buffered image
                            BufferedImage loadedImg = ImageIO.read(imgByteIn);

                            imgHistory.add(loadedImg);
                        }
                        //close input stream
                        dataIn.close();

                        //Var created in order to access each index where an image is saved
                        //loading and displaying most recent image
                        if(!imgHistory.isEmpty()){
                            //populate undo and redo stacks
                            ImageScreen.loadImgHistory(imgHistory);

                            //set current image to last generated when saving project
                            BufferedImage lastImg = imgHistory.get(imgHistory.size() - 1);
                            ImageScreen.currentImage = toBitMapImage(lastImg);
                            ImageScreen.getInstance().redraw();

                            //paint to ImageScreen
                            ImageScreen.currentImageHeight = lastImg.getWidth();
                            ImageScreen.currentImageHeight = lastImg.getHeight();
                            ImageScreen.getInstance().revalidate();
                            ImageScreen.getInstance().repaint();
                        }

                        JOptionPane.showMessageDialog(null, "Project loaded successfully! ");

                    } catch(Exception e1){
                        JOptionPane.showMessageDialog(null, "Failed to load project " + e1.getMessage());
                    }
                }
            }
        });



        generateColour = new JButton("Generate Colour");
        generateColour.addActionListener(_ -> {
            if (remote) {
                try {
                    saveState();
                    ImageScreen.currentImage = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_COLOUR, ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                saveState();
                ImageScreen.currentImage = (new RandomColorGeneration()).generate(ImageScreen.currentImageHeight, ImageScreen.currentImageWidth).getImage();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });


        JLabel lblFilters = new JLabel("Filters");

        filterGrayscale = new JButton("Grayscale");
        filterGrayscale.addActionListener(_ -> {
            if (remote) {
                try {
                    saveState();
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GRAYSCALE, ImageScreen.currentImage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                saveState();
                ImageScreen.currentImage = ImageUtils.grayscale(ImageScreen.currentImage);
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        filterSmoothSoft = new JButton("Smooth (soft)");
        filterSmoothSoft.addActionListener(_ -> {
            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SMOOTH_SOFT, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.8, 0.025);
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        filterSmoothMedium = new JButton("Smooth (medium)");
        filterSmoothMedium.addActionListener(_ -> {
            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SMOOTH_MEDIUM, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.5, 0.0625);
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        filterSmoothHard = new JButton("Smooth (hard)");
        filterSmoothHard.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SMOOTH_HARD, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.2, 0.1);
                saveState();
            }

            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        filterInvert = new JButton("Invert");
        filterInvert.addActionListener(_ -> {
            if (remote) {
                try {
                    saveState();
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_INVERT, ImageScreen.currentImage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                saveState();
                ImageScreen.currentImage = ImageUtils.invert(ImageScreen.currentImage);
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        redRebalance = new JButton("Rebalance Red");
        redRebalance.addActionListener(_ -> {
            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_RED_REBALANCE, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.6, 0.2, 0.2);
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        greenRebalance = new JButton("Rebalance Green");
        greenRebalance.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GREEN_REBALANCE, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.2, 0.6, 0.2);
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        blueRebalance = new JButton("Rebalance Blue");
        blueRebalance.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_BLUE_REBALANCE, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.2, 0.2, 0.6);
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        JLabel lblProjections = new JLabel("Spectrum Projections");

        btnRedOntoGreen = new JButton("Red -> Green");
        btnRedOntoGreen.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_RED_ONTO_GREEN, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Red", "Green");
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        btnGreenOntoBlue = new JButton("Green -> Blue");
        btnGreenOntoBlue.addActionListener(_ -> {
            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GREEN_ONTO_BLUE, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Green", "Blue");
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        btnBlueOntoRed = new JButton("Blue -> Red");
        btnBlueOntoRed.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_BLUE_ONTO_RED, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Blue", "Red");
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        btnHueOntoSaturation = new JButton("Hue -> Saturation (red)");
        btnHueOntoSaturation.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_HUE_ONTO_SATURATION, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Hue", "Saturation");
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        btnSaturationOntoLightness = new JButton("Saturation -> Lightness");
        btnSaturationOntoLightness.addActionListener(_ -> {

            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SATURATION_ONTO_LIGHTNESS, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Saturation", "Lightness");
                saveState();
            }
            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });

        btnLightnessOntoHue = new JButton("Lightness -> Hue");
        btnLightnessOntoHue.addActionListener(_ -> {
            if (remote) {
                try {
                    ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_LIGHTNESS_ONTO_HUE, ImageScreen.currentImage);
                    saveState();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Lightness", "Hue");
                saveState();
            }

            imgHistory.add(toBufferedImage(ImageScreen.currentImage));
            ImageScreen.redraw();
        });
        //Undo&Redo
        btnUndo.addActionListener(e -> ImageScreen.undo());
        btnRedo.addActionListener(e -> ImageScreen.redo());

        // Generation section
        add(lblGeneration);
        add(generateRandom);
        add(generateColour);

        // Separator
        add(Box.createVerticalStrut(10));
        add(new JSeparator(SwingConstants.HORIZONTAL));

        // Filter section
        add(lblFilters);
        add(filterGrayscale);
        add(filterSmoothSoft);
        add(filterSmoothMedium);
        add(filterSmoothHard);
        add(filterInvert);
        //leftPanel.add(spectrumMapping);
        add(redRebalance);
        add(greenRebalance);
        add(blueRebalance);

        // Separator
        add(Box.createVerticalStrut(10));
        add(new JSeparator(SwingConstants.HORIZONTAL));

        // Spectrum projection section
        add(lblProjections);
        add(btnRedOntoGreen);
        add(btnGreenOntoBlue);
        add(btnBlueOntoRed);
        add(btnHueOntoSaturation);
        add(btnSaturationOntoLightness);
        add(btnLightnessOntoHue);

        //Save/Load/Save proj button adding
        add(labelSaveOrLoad);
        add(btnToSave);
        add(btnSaveProj);
        add(btnToLoad);
        add(btnLoadProj);

        // Center all buttons and labels of the left sidebar
        lblGeneration.setAlignmentX(Component.CENTER_ALIGNMENT);
        generateRandom.setAlignmentX(Component.CENTER_ALIGNMENT);
        generateColour.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblFilters.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterGrayscale.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterSmoothSoft.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterSmoothMedium.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterSmoothHard.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterInvert.setAlignmentX(Component.CENTER_ALIGNMENT);
        //Save/Load label centre
        labelSaveOrLoad.setAlignmentX(Component.CENTER_ALIGNMENT);
        //spectrumMaping.setAlignmentX(Component.CENTER_ALIGNMENT);
        redRebalance.setAlignmentX(Component.CENTER_ALIGNMENT);
        greenRebalance.setAlignmentX(Component.CENTER_ALIGNMENT);
        blueRebalance.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblProjections.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRedOntoGreen.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGreenOntoBlue.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBlueOntoRed.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHueOntoSaturation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSaturationOntoLightness.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLightnessOntoHue.setAlignmentX(Component.CENTER_ALIGNMENT);
        //Save/Load/Save Project button centre
        btnToSave.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnToLoad.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSaveProj.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLoadProj.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Set all button widths to full width of the left sidebar
        generateRandom.setMaximumSize(new Dimension(Integer.MAX_VALUE, generateRandom.getPreferredSize().height));
        generateColour.setMaximumSize(new Dimension(Integer.MAX_VALUE, generateColour.getPreferredSize().height));
        filterGrayscale.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterGrayscale.getPreferredSize().height));
        filterSmoothSoft.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothSoft.getPreferredSize().height));
        filterSmoothMedium.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothMedium.getPreferredSize().height));
        filterSmoothHard.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothHard.getPreferredSize().height));
        filterInvert.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterInvert.getPreferredSize().height));
        //Save/Load/Save proj width
        btnToSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnToSave.getPreferredSize().height));
        btnSaveProj.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnSaveProj.getPreferredSize().height));
        btnToLoad.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnToLoad.getPreferredSize().height));
        btnLoadProj.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnLoadProj.getPreferredSize().height));
        //spectrumMaping.setMaximumSize(new Dimension(Integer.MAX_VALUE, spectrumMaping.getPreferredSize().height));
        redRebalance.setMaximumSize(new Dimension(Integer.MAX_VALUE, redRebalance.getPreferredSize().height));
        greenRebalance.setMaximumSize(new Dimension(Integer.MAX_VALUE, greenRebalance.getPreferredSize().height));
        blueRebalance.setMaximumSize(new Dimension(Integer.MAX_VALUE, blueRebalance.getPreferredSize().height));
        // lblProjections.setMaximumSize(new Dimension(Integer.MAX_VALUE, lblProjections.getPreferredSize().height));
        btnRedOntoGreen.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnRedOntoGreen.getPreferredSize().height));
        btnGreenOntoBlue.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnGreenOntoBlue.getPreferredSize().height));
        btnBlueOntoRed.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnBlueOntoRed.getPreferredSize().height));
        btnHueOntoSaturation.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnHueOntoSaturation.getPreferredSize().height));
        btnSaturationOntoLightness.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnSaturationOntoLightness.getPreferredSize().height));
        btnLightnessOntoHue.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnLightnessOntoHue.getPreferredSize().height));
        add(Box.createVerticalStrut(10));
        add(new JSeparator(SwingConstants.HORIZONTAL));
        add(btnUndo);
        add(btnRedo);

        btnUndo.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRedo.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnUndo.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnUndo.getPreferredSize().height));
        btnRedo.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnRedo.getPreferredSize().height));

        //Allows for hotkey binds for undo & redo
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("control Z"), "undo");
        inputMap.put(KeyStroke.getKeyStroke("control Y"), "redo");

        actionMap.put("undo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.undo();
            }
        });
        actionMap.put("redo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.redo();
            }
        });
    }

    public void setRemote(boolean remote) {
        if (remote) {
            generateRandom.setVisible(true);
            generateColour.setVisible(true);
            filterGrayscale.setVisible(true);
            filterSmoothSoft.setVisible(true);
            filterSmoothMedium.setVisible(true);
            filterSmoothHard.setVisible(true);
            filterInvert.setVisible(true);
            redRebalance.setVisible(true);
            greenRebalance.setVisible(true);
            blueRebalance.setVisible(true);
            btnRedOntoGreen.setVisible(true);
            btnGreenOntoBlue.setVisible(true);
            btnBlueOntoRed.setVisible(true);
            btnHueOntoSaturation.setVisible(true);
            btnSaturationOntoLightness.setVisible(true);
            btnLightnessOntoHue.setVisible(true);
            this.remote = true;
        } else {
            generateRandom.setVisible(true);
            generateColour.setVisible(true);
            filterGrayscale.setVisible(true);
            filterSmoothSoft.setVisible(true);
            filterSmoothMedium.setVisible(true);
            filterSmoothHard.setVisible(true);
            filterInvert.setVisible(true);
            redRebalance.setVisible(true);
            greenRebalance.setVisible(true);
            blueRebalance.setVisible(true);
            btnRedOntoGreen.setVisible(true);
            btnGreenOntoBlue.setVisible(true);
            btnBlueOntoRed.setVisible(true);
            btnHueOntoSaturation.setVisible(true);
            btnSaturationOntoLightness.setVisible(true);
            btnLightnessOntoHue.setVisible(true);
            this.remote = false;
        }
    }

    //Helper methods

    public static BitMapImage toBitMapImage(BufferedImage buffimg){

        if(buffimg == null){
            System.err.println("File couldn't be read");
            return null;
        }

        //Getting BufferedImage dimensions
        int width = buffimg.getWidth();
        int height = buffimg.getHeight();
        int[][][] bitMap = new int [height][width][4]; //4 element array(alpha, red, green, blue)

        for(int y = 0; y < height; y++){
            for(int x = 0; x < width; x++){
                //including alpha to account for transparency (catering to default format ".png")
                int argb = buffimg.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                //pixel locations and colours
                bitMap[y][x][0] = r;
                bitMap[y][x][1] = g;
                bitMap[y][x][2] = b;
                bitMap[y][x][3] = a;

            }
        }
        return new BitMapImage(bitMap);
    }

    //save
    public boolean isRemote() {
        return this.remote;
    }
    //Helper method to copy image onto new file
    //will create a new buffered image ready to save or edit
    public static BufferedImage toBufferedImage(BitMapImage bmi){

        //get dimensions of BitMapImage
        int width = bmi.getWidth();
        int height = bmi.getHeight();

        //Creating a buffered image with the same dimensions as the original image and colouring(ARGB)
        BufferedImage buffimg = new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);


        //Nested for loop to iterate through the bitmap and extract colour components
        int [][][] bitmap = bmi.getRgb();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                //getting width, height and colours used in BitMapImage
                int r = bitmap[y][x][0];
                int g = bitmap[y][x][1];
                int b = bitmap[y][x][2];

                // set values for alpha, red, green and blue
                int argb = (255 << 24) | (r << 16) | (g << 8) | b;
                buffimg.setRGB(x,y,argb);
            }
        }

        return buffimg;
    }

}
