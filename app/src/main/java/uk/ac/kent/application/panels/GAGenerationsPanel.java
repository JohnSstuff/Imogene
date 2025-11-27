package uk.ac.kent.application.panels;

import uk.ac.kent.gen.BitMapImage;

import uk.ac.kent.application.Application;
import uk.ac.kent.gen.ImageUtils;
import uk.ac.kent.API.GAConnector;
import java.io.IOException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Function;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class GAGenerationsPanel extends JPanel {

    public static int generationsRunning;
    public static int currentGenerationNumber;
    public static String status;
    public static JLabel statusLabel;

    // Navigation controls
    private final JSlider generationSlider;
    private final JButton prevButton;
    private final JButton nextButton;
    private final JLabel generationLabel;
    private final JCheckBox followLatestCheckbox;
    private int currentHistoryIndex = -1;

    // Singleton pattern
    private static final GAGenerationsPanel instance = new GAGenerationsPanel();

    public static GAGenerationsPanel getInstance() {
        return instance;
    }

    private GAGenerationsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel lblGenerations = new JLabel("Generations");
        JTextField txtGenerations = new JTextField();
        JButton btnRun = new JButton("Run");
        JButton btnHalt = new JButton("Halt");
        JButton btnReset = new JButton("Reset");
        JButton btnApplySmoothing = new JButton("Apply Smoothing");
        JButton btnSaveAsGif = new JButton("Save as GIF");

        // navigation controls
        prevButton = new JButton("Prev");
        nextButton = new JButton("Next");
        generationLabel = new JLabel("Generation: - / 0");
        generationSlider = new JSlider(0,0,0);
        generationSlider.setEnabled(false);
        followLatestCheckbox = new JCheckBox("Follow latest", true);
        prevButton.setEnabled(false);
        nextButton.setEnabled(false);

        prevButton.addActionListener(ae -> setHistoryIndex(currentHistoryIndex - 1));
        nextButton.addActionListener(ae -> setHistoryIndex(currentHistoryIndex + 1));

        generationSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (!generationSlider.getValueIsAdjusting()) {
                    setHistoryIndex(generationSlider.getValue());
                    followLatestCheckbox.setSelected(false);
                }
            }
        });

        followLatestCheckbox.addActionListener(ae -> {
            if (followLatestCheckbox.isSelected()) {
                if (ImageScreen.currentGA != null) {
                    int size = ImageScreen.currentGA.history.size();
                    if (size > 0) setHistoryIndex(size - 1);
                }
            }
        });

        btnRun.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int generations;
                try {
                    generations = Integer.parseInt(txtGenerations.getText());
                } catch (NumberFormatException ex) {
                    System.out.println("Can't interpret \"" + txtGenerations.getText() + "\" as an integer");
                    return;
                }
                ImageScreen.halt = false;
                btnRun.setEnabled(false);
                btnHalt.setEnabled(true);
                btnReset.setEnabled(false);
                btnApplySmoothing.setEnabled(false);
                generationsRunning = generations;

                if(LeftSidebar.getInstance().isRemote()) {
                    new Thread(() -> {
                        String sessionID = null;
                        try {
                            GAParametersPanel paramsPanel = GAParametersPanel.getInstance();
                            String paramsJson = paramsPanel.getParametersAsJson();

                            sessionID = GAConnector.startGA(paramsJson);
                            if (sessionID == null || sessionID.isEmpty()) {
                                throw new IOException("Failed to get a valid session ID from the server.");
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }

                        status = "Running";
                        updateStatusString();
                        for(int i = 0; i < generations; i++) {
                            if(ImageScreen.halt) break;
                            currentGenerationNumber = i + 1;
                            updateStatusString();
                            try {
                                BitMapImage image = GAConnector.nextGA(sessionID);
                                ImageScreen.currentImage = image;
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                break;
                            }
                            if(ImageScreen.halt) break;
                            SwingUtilities.invokeLater(() -> {
                                ImageScreen.redraw();
                                refreshNavigationControls();
                                if (followLatestCheckbox.isSelected() && ImageScreen.currentGA != null) {
                                    int size = ImageScreen.currentGA.history.size();
                                    if (size > 0) setHistoryIndex(size - 1);
                                }
                            });
                        }
                        btnRun.setEnabled(true);
                        btnHalt.setEnabled(false);
                        btnReset.setEnabled(true);
                        btnApplySmoothing.setEnabled(true);
                        status = "Finished";
                        updateStatusString();
                    }).start();
                } else {
                    new Thread(() -> {
                        status = "Running";
                        updateStatusString();
                        for(int i = 0; i < generations; i++) {
                            if(ImageScreen.halt) break;
                            currentGenerationNumber = i + 1;
                            updateStatusString();
                            ImageScreen.currentGA.gaStep();
                            if(ImageScreen.halt) break;
                            SwingUtilities.invokeLater(() -> {
                                if (ImageScreen.currentGA != null) {
                                    try {
                                        uk.ac.kent.gen.IndividualImage latest = ImageScreen.currentGA.history.getLatest();
                                        if (latest != null) {
                                            ImageScreen.currentImage = latest.getImage();
                                            ImageScreen.redraw();
                                        }
                                    } catch (Exception ex) {
                                        ex.printStackTrace();
                                    }
                                }
                                refreshNavigationControls();
                                if (followLatestCheckbox.isSelected() && ImageScreen.currentGA != null) {
                                    int size = ImageScreen.currentGA.history.maxHistorySize;
                                    if (size > 0) setHistoryIndex(size - 1);
                                }
                            });
                        }
                        btnRun.setEnabled(true);
                        btnHalt.setEnabled(false);
                        btnReset.setEnabled(true);
                        btnApplySmoothing.setEnabled(true);
                        status = "Finished";
                        updateStatusString();
                    }).start();
                }
            }
        });

        btnHalt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                status = "Stopping...";
                updateStatusString();
                ImageScreen.halt = true;
                btnHalt.setEnabled(false);
                btnReset.setEnabled(false);
                btnApplySmoothing.setEnabled(false);
            }
        });
        btnHalt.setEnabled(false);

        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                RightSidebar.layout.show(RightSidebar.getInstance(), "GA Params");
            }
        });

        btnApplySmoothing.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Function<BitMapImage, BitMapImage> function = new Function<BitMapImage, BitMapImage>() {
                    @Override
                    public BitMapImage apply(BitMapImage image) {
                        return ImageUtils.smoothFilter(image, 0.8,0.025);
                    }
                };
                ImageScreen.currentGA.applyToAll(function);
                SwingUtilities.invokeLater(() -> {
                    if (ImageScreen.currentGA != null) {
                        try {
                            uk.ac.kent.gen.IndividualImage latest = ImageScreen.currentGA.history.getLatest();
                            if (latest != null) {
                                ImageScreen.currentImage = latest.getImage();
                                ImageScreen.redraw();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                    refreshNavigationControls();
                });
            }
        });

        btnSaveAsGif.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Application.saveGAAsGIF();
            }
        });

        statusLabel = new JLabel("GA has been initialised");

        // layout
        JPanel navPanel = new JPanel(new FlowLayout());
        navPanel.add(prevButton);
        navPanel.add(generationLabel);
        navPanel.add(nextButton);
        navPanel.add(generationSlider);
        navPanel.add(followLatestCheckbox);

        add(lblGenerations);
        add(txtGenerations);
        add(btnRun);
        add(btnHalt);
        add(btnReset);
        add(btnApplySmoothing);
        add(btnSaveAsGif);
        add(navPanel);
        add(statusLabel);

        lblGenerations.setAlignmentX(Component.CENTER_ALIGNMENT);
        txtGenerations.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRun.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHalt.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnApplySmoothing.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnReset.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSaveAsGif.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblGenerations.setMaximumSize(new Dimension(Integer.MAX_VALUE, lblGenerations.getPreferredSize().height));
        txtGenerations.setMaximumSize(new Dimension(Integer.MAX_VALUE, txtGenerations.getPreferredSize().height));
        btnRun.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnRun.getPreferredSize().height));
        btnHalt.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnHalt.getPreferredSize().height));
        btnApplySmoothing.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnApplySmoothing.getPreferredSize().height));
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, statusLabel.getPreferredSize().height));
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnReset.getPreferredSize().height));
        btnSaveAsGif.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnSaveAsGif.getPreferredSize().height));
    }

    private void refreshNavigationControls() {
        SwingUtilities.invokeLater(() -> {
            if (ImageScreen.currentGA == null) {
                generationSlider.setEnabled(false);
                prevButton.setEnabled(false);
                nextButton.setEnabled(false);
                generationLabel.setText("Generation: - / 0");
                currentHistoryIndex = -1;
                return;
            }
            int size = ImageScreen.currentGA.history.size();
            if (size == 0) {
                generationSlider.setEnabled(false);
                prevButton.setEnabled(false);
                nextButton.setEnabled(false);
                generationLabel.setText("Generation: - / 0");
                currentHistoryIndex = -1;
                return;
            }
            generationSlider.setEnabled(true);
            generationSlider.setMinimum(0);
            generationSlider.setMaximum(Math.max(0, size - 1));
            if (currentHistoryIndex < 0 || currentHistoryIndex >= size) {
                currentHistoryIndex = size - 1;
            }
            generationSlider.setValue(currentHistoryIndex);
            generationLabel.setText("Generation: " + (currentHistoryIndex + 1) + " / " + size);
            prevButton.setEnabled(currentHistoryIndex > 0);
            nextButton.setEnabled(currentHistoryIndex < size - 1);
        });
    }

    private void setHistoryIndex(int idx) {
        if (ImageScreen.currentGA == null) return;
        int size = ImageScreen.currentGA.history.size();
        if (size == 0) return;
        idx = Math.max(0, Math.min(idx, size - 1));
        currentHistoryIndex = idx;
        generationSlider.setValue(idx);
        generationLabel.setText("Generation: " + (currentHistoryIndex + 1) + " / " + size);
        prevButton.setEnabled(currentHistoryIndex > 0);
        nextButton.setEnabled(currentHistoryIndex < size - 1);

        SwingUtilities.invokeLater(() -> {
            uk.ac.kent.gen.IndividualImage snap = ImageScreen.currentGA.history.getAt(currentHistoryIndex);
            if (snap != null) {
                ImageScreen.currentImage = snap.getImage();
                ImageScreen.redraw();
            }
        });
    }

    public static void updateStatusString() {
        String statusString = "";
        if ("Running".equals(status))
            statusString = "Running, generation " + currentGenerationNumber + "/" + generationsRunning;
        else if ("Finished".equals(status))
            statusString = "Finished after " + currentGenerationNumber + " generations";
        else
            statusString = status;
        if (statusLabel != null) statusLabel.setText(statusString);
    }

}

