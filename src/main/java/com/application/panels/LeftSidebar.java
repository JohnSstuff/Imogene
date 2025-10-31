package com.application.panels;

import com.API.FilterConnector;
import com.API.GenerationConnector;
import com.GA.ImageGenerator;
import com.GA.generation.RandomColorGeneration;
import com.utils.BitMapImage;
import com.utils.ImageUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// These will help with saving the image
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImageFilter;
import java.io.File;
import java.io.IOException;
//using fileChooser so we can filter file types to save as
import javax.swing.filechooser.FileNameExtensionFilter;

import static com.application.panels.ImageScreen.saveState;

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
            ImageScreen.redraw();
        });

        //Save file button actions
        JLabel labelSaveOrLoad = new JLabel("Save/Load");
        btnToSave = new JButton("Save");
        btnToSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                //Condition for if there's nothing currently generated. Then we return a message instead of going to save
                if(ImageScreen.currentImage == null){
                    JOptionPane.showMessageDialog(null, "No current image");
                    return;
                }
                //This will be how we select the file we want to save to.
                JFileChooser chooseFiles = new JFileChooser();
                //making it easier to identify more file types in one go so none of them appear twice
                FileNameExtensionFilter fTypes = new FileNameExtensionFilter("png","jpg", "jpeg", "gif", "bmp");
                ImageIcon icon = new ImageIcon("picture.bmp");
                Image imag = icon.getImage();

                //convert to BufferedImage
                BufferedImage bufferImg = toBufferedImage(ImageScreen.currentImage);
                //setting the filter to the file chooser so  we can use these image saving options
                chooseFiles.setFileFilter(fTypes);

                int saving = chooseFiles.showSaveDialog(null);
                //copying image and saving it as a png/jpeg/jpg/gif
                if(saving == JFileChooser.APPROVE_OPTION){
                    File chosenFile = chooseFiles.getSelectedFile();
                    //getting path of the directory we're saving the file to
                    String fileName = chosenFile.getName().toLowerCase();
                    //Making sure that we don't have 2 fileTypes at the end of a file when saving (e.g. ".png.png" etc)
                    if(!fileName.matches(String.valueOf(fTypes))) {
                        chosenFile = new File(chosenFile.getAbsolutePath() + ".png"); //defaulting to png
                    }

                    try{
                        //create new file
                        File savedFile = new File(chosenFile.getAbsolutePath() + ".png");
                        //Reading the image and creating a new file
                        ImageIO.write(bufferImg, "png" , savedFile);
                        JOptionPane.showMessageDialog(null,  "image saved successfully" + savedFile.getAbsolutePath());
                    } catch(Exception e1){
                        JOptionPane.showMessageDialog(null, "image save failed");
                    }
                    /*
                    * This was used to debug and read an output. Returns integer
                    *System.out.println(chooseFiles.showOpenDialog(null));
                     */
                }
            }
        });

        //Load file button actions
        btnToLoad = new JButton("Load");
        btnToLoad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //Used JFileChooser the same way as you have to open files with this.
                JFileChooser chooseFiles = new JFileChooser();
                chooseFiles.getSelectedFile(); // select file to load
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

        //Save/Load button adding
        add(labelSaveOrLoad);
        add(btnToSave);
        add(btnToLoad);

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
        //Save/Load button centre
        btnToSave.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnToLoad.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Set all button widths to full width of the left sidebar
        generateRandom.setMaximumSize(new Dimension(Integer.MAX_VALUE, generateRandom.getPreferredSize().height));
        generateColour.setMaximumSize(new Dimension(Integer.MAX_VALUE, generateColour.getPreferredSize().height));
        filterGrayscale.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterGrayscale.getPreferredSize().height));
        filterSmoothSoft.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothSoft.getPreferredSize().height));
        filterSmoothMedium.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothMedium.getPreferredSize().height));
        filterSmoothHard.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothHard.getPreferredSize().height));
        filterInvert.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterInvert.getPreferredSize().height));
        //Save/Load width
        btnToSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnToSave.getPreferredSize().height));
        btnToLoad.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnToLoad.getPreferredSize().height));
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

    public boolean isRemote() {
        return this.remote;
    }
    //Helper method to copy image onto new file
    //will create a new buffered image ready to save or edit
    public BufferedImage toBufferedImage(BitMapImage bmi){

        //get dimensions of BitMapImage
        int width = bmi.getWidth();
        int height = bmi.getHeight();

        //Creating a buffered image with the same dimensions as the original image and colouring(ARGB)
        BufferedImage buffimg = new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);


        //Nested for loop to iterate through the bitmap and extract colour components
        int [][][] bitmap = bmi.getRgb();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = bitmap[y][x][0];
                int g = bitmap[y][x][1];
                int b = bitmap[y][x][2];

                int argb = (255 << 24) | (r << 16) | (g << 8) | b;
                buffimg.setRGB(x,y,argb);
            }
        }

        return buffimg;
    }

}
