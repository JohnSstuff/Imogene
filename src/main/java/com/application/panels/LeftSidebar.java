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
//using fileChooser so we can filter file types to save as
import javax.swing.filechooser.FileNameExtensionFilter;

public class LeftSidebar extends JPanel {

    // Singleton pattern
    private static final LeftSidebar instance = new LeftSidebar();

    public static LeftSidebar getInstance() {
        return instance;
    }

    private boolean remote = false;

    // Buttons moved out for visibility customisation
    private JButton generateRandom;
    private JButton generateColour;
    private JButton filterGrayscale;
    private JButton filterSmoothSoft;
    private JButton filterSmoothMedium;
    private JButton filterSmoothHard;
    private JButton filterInvert;
    private JButton redRebalance;
    private JButton greenRebalance;
    private JButton blueRebalance;
    private JButton btnRedOntoGreen;
    private JButton btnGreenOntoBlue;
    private JButton btnBlueOntoRed;
    private JButton btnHueOntoSaturation;
    private JButton btnSaturationOntoLightness;
    private JButton btnLightnessOntoHue;
    //Adding save and load buttons here
    private JButton btnToSave;
    private JButton btnToLoad;


    public LeftSidebar() {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel lblGeneration = new JLabel("Generation");
        generateRandom = new JButton("Generate Random");
        generateRandom.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(remote) {
                    try {
                        ImageScreen.currentImage = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_BITMAP, ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    ImageScreen.currentImage = ImageGenerator.randomPixels(ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                }
                ImageScreen.redraw();
            }
        });

        //Save file button actions
        JLabel labelSaveOrLoad = new JLabel("Save/Load");
        btnToSave = new JButton("Save");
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

        //load file button actions
        btnToLoad = new JButton("Load");
        btnToLoad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooseFiles = new JFileChooser();

                FileNameExtensionFilter loadTypes = new FileNameExtensionFilter(
                        "Image files", "png", "jpg", "jpeg", "gif", "bmp"
                );
                chooseFiles.setFileFilter(loadTypes);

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

                        JOptionPane.showMessageDialog(null,
                                "Image loaded successfully");

                    } catch (Exception x){
                        JOptionPane.showMessageDialog(null, "image load failed");
                    }

                }
            }
        });

        generateColour = new JButton("Generate Colour");
        generateColour.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(remote) {
                    try {
                        ImageScreen.currentImage = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_COLOUR, ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    ImageScreen.currentImage = (new RandomColorGeneration()).generate(ImageScreen.currentImageHeight, ImageScreen.currentImageWidth).getImage();
                }
                ImageScreen.redraw();
            }
        });


        JLabel lblFilters = new JLabel("Filters");

        filterGrayscale = new JButton("Grayscale");
        filterGrayscale.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GRAYSCALE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    ImageScreen.currentImage = ImageUtils.grayscale(ImageScreen.currentImage);
                }
                ImageScreen.redraw();
            }
        });

        filterSmoothSoft = new JButton("Smooth (soft)");
        filterSmoothSoft.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.8,  0.025);
                ImageScreen.redraw();
            }
        });

        filterSmoothMedium = new JButton("Smooth (medium)");
        filterSmoothMedium.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.5, 0.0625);
                ImageScreen.redraw();
            }
        });

        filterSmoothHard = new JButton("Smooth (hard)");
        filterSmoothHard.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.2, 0.1);
                ImageScreen.redraw();
            }
        });

        filterInvert = new JButton("Invert");
        filterInvert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_INVERT, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    ImageScreen.currentImage = ImageUtils.invert(ImageScreen.currentImage);
                }
                ImageScreen.redraw();
            }
        });

        redRebalance = new JButton("Rebalance Red");
        redRebalance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.6, 0.2, 0.2);
                ImageScreen.redraw();
            }
        });

        greenRebalance = new JButton("Rebalance Green");
        greenRebalance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.2, 0.6, 0.2);
                ImageScreen.redraw();
            }
        });

        blueRebalance = new JButton("Rebalance Blue");
        blueRebalance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.2, 0.2, 0.6);
                ImageScreen.redraw();
            }
        });

        JLabel lblProjections = new JLabel("Spectrum Projections");

        btnRedOntoGreen = new JButton("Red -> Green");
        btnRedOntoGreen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Red", "Green");
                ImageScreen.redraw();
            }
        });

        btnGreenOntoBlue = new JButton("Green -> Blue");
        btnGreenOntoBlue.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Green", "Blue");
                ImageScreen.redraw();
            }
        });

        btnBlueOntoRed = new JButton("Blue -> Red");
        btnBlueOntoRed.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Blue", "Red");
                ImageScreen.redraw();
            }
        });

        btnHueOntoSaturation = new JButton("Hue -> Saturation (red)");
        btnHueOntoSaturation.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Hue", "Saturation");
                ImageScreen.redraw();
            }
        });

        btnSaturationOntoLightness = new JButton("Saturation -> Lightness");
        btnSaturationOntoLightness.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Saturation", "Lightness");
                ImageScreen.redraw();
            }
        });

        btnLightnessOntoHue = new JButton("Lightness -> Hue");
        btnLightnessOntoHue.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Lightness", "Hue");
                ImageScreen.redraw();
            }
        });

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
        //leftPanel.add(spectrumMaping);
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
    }

    public void setRemote(boolean remote) {
        if (remote) {
            generateRandom.setVisible(true);
            generateColour.setVisible(true);
            filterGrayscale.setVisible(true);
            filterSmoothSoft.setVisible(false);
            filterSmoothMedium.setVisible(false);
            filterSmoothHard.setVisible(false);
            filterInvert.setVisible(true);
            redRebalance.setVisible(false);
            greenRebalance.setVisible(false);
            blueRebalance.setVisible(false);
            btnRedOntoGreen.setVisible(false);
            btnGreenOntoBlue.setVisible(false);
            btnBlueOntoRed.setVisible(false);
            btnHueOntoSaturation.setVisible(false);
            btnSaturationOntoLightness.setVisible(false);
            btnLightnessOntoHue.setVisible(false);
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

    //load
    //Converting BufferedImage to a BitMapImage
    public static BitMapImage toBitMapImage(BufferedImage buffimg){
        //Getting BufferedImage dimensions
        int width = buffimg.getWidth();
        int height = buffimg.getHeight();
        BitMapImage bmi = new BitMapImage(width, height);

        for(int y = 0; y < height; y++){
            for(int x = 0; x < width; x++){
                int colour = buffimg.getRGB(x,y);
                Color color = new Color(colour, true);
                //Getting width, height and colours used in the BufferedImage
                bmi.getRgb()[y][x][0] = color.getRed();
                bmi.getRgb()[y][x][1] = color.getGreen();
                bmi.getRgb()[y][x][2] = color.getBlue();
            }
        }
        return bmi;
    }

    //save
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
