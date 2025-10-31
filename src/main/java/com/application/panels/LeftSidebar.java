package com.application.panels;

import com.API.FilterConnector;
import com.API.GenerationConnector;
import com.GA.ImageGenerator;
import com.GA.generation.RandomColorGeneration;
import com.utils.ImageUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static com.application.panels.ImageScreen.saveState;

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

    JButton btnUndo = new JButton("Undo");
    JButton btnRedo = new JButton("Redo");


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
                        saveState();
                        ImageScreen.currentImage = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_BITMAP, ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    saveState();
                    ImageScreen.currentImage = ImageGenerator.randomPixels(ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                }
                ImageScreen.redraw();
            }
        });

        generateColour = new JButton("Generate Colour");
        generateColour.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(remote) {
                    try {
                        saveState();
                        ImageScreen.currentImage = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_COLOUR, ImageScreen.currentImageHeight, ImageScreen.currentImageWidth);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    saveState();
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
                        saveState();
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GRAYSCALE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    saveState();
                    ImageScreen.currentImage = ImageUtils.grayscale(ImageScreen.currentImage);
                }
                ImageScreen.redraw();
            }
        });

        filterSmoothSoft = new JButton("Smooth (soft)");
        filterSmoothSoft.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SMOOTH_SOFT, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.8, 0.025);
                } finally {
                    saveState();
                }
=======
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        filterSmoothMedium = new JButton("Smooth (medium)");
        filterSmoothMedium.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SMOOTH_MEDIUM, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.5, 0.0625);
                }finally {
                   saveState(); 
                }
=======
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        filterSmoothHard = new JButton("Smooth (hard)");
        filterSmoothHard.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SMOOTH_HARD, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.smoothFilter(ImageScreen.currentImage, 0.2, 0.1);
                }finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        filterInvert = new JButton("Invert");
        filterInvert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (remote) {
                    try {
                        saveState();
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_INVERT, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                else {
                    saveState();
                    ImageScreen.currentImage = ImageUtils.invert(ImageScreen.currentImage);
                }
                ImageScreen.redraw();
            }
        });

        redRebalance = new JButton("Rebalance Red");
        redRebalance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_RED_REBALANCE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.6, 0.2, 0.2);
                } finally {
                   saveState(); 
                }
=======
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        greenRebalance = new JButton("Rebalance Green");
        greenRebalance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GREEN_REBALANCE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.2, 0.6, 0.2);
                } finally {
                   saveState(); 
                }
=======
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        blueRebalance = new JButton("Rebalance Blue");
        blueRebalance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_BLUE_REBALANCE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.rgbBalancing(ImageScreen.currentImage, 0.2, 0.2, 0.6);
                } finally {
                   saveState(); 
                }
=======
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        JLabel lblProjections = new JLabel("Spectrum Projections");

        btnRedOntoGreen = new JButton("Red -> Green");
        btnRedOntoGreen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_RED_ONTO_GREEN, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Red", "Green");
                } finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        btnGreenOntoBlue = new JButton("Green -> Blue");
        btnGreenOntoBlue.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_GREEN_ONTO_BLUE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Green", "Blue");
                }
=======
                finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        btnBlueOntoRed = new JButton("Blue -> Red");
        btnBlueOntoRed.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_BLUE_ONTO_RED, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Blue", "Red");
                }
=======
                finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        btnHueOntoSaturation = new JButton("Hue -> Saturation (red)");
        btnHueOntoSaturation.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_HUE_ONTO_SATURATION, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Hue", "Saturation");
                }
=======
                finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        btnSaturationOntoLightness = new JButton("Saturation -> Lightness");
        btnSaturationOntoLightness.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_SATURATION_ONTO_LIGHTNESS, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Saturation", "Lightness");
                }
=======
                finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
        });

        btnLightnessOntoHue = new JButton("Lightness -> Hue");
        btnLightnessOntoHue.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
<<<<<<< src/main/java/com/application/panels/LeftSidebar.java
                if (remote) {
                    try {
                        ImageScreen.currentImage = FilterConnector.requestFilter(FilterConnector.FILTER_LIGHTNESS_ONTO_HUE, ImageScreen.currentImage);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                } else {
                    ImageScreen.currentImage = ImageUtils.spectralProjection(ImageScreen.currentImage, "Lightness", "Hue");
                }
=======
                finally {
                   saveState(); 
                }
>>>>>>> src/main/java/com/application/panels/LeftSidebar.java
                ImageScreen.redraw();
            }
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

        // Set all button widths to full width of the left sidebar
        generateRandom.setMaximumSize(new Dimension(Integer.MAX_VALUE, generateRandom.getPreferredSize().height));
        generateColour.setMaximumSize(new Dimension(Integer.MAX_VALUE, generateColour.getPreferredSize().height));
        filterGrayscale.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterGrayscale.getPreferredSize().height));
        filterSmoothSoft.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothSoft.getPreferredSize().height));
        filterSmoothMedium.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothMedium.getPreferredSize().height));
        filterSmoothHard.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterSmoothHard.getPreferredSize().height));
        filterInvert.setMaximumSize(new Dimension(Integer.MAX_VALUE, filterInvert.getPreferredSize().height));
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
            @Override public void actionPerformed(ActionEvent e) {
                ImageScreen.undo();
            }
        });
        actionMap.put("redo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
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
}
