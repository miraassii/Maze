package org.example;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class gui2 extends JFrame {
    private MazeGrid maze;
    private JPanel mazePanel;
    private JSpinner widthSpinner, heightSpinner;
    private Perceptron safetyPerceptron;
    private JCheckBox showSafetyCheckbox;
    private JComboBox<MazeTile.TileType> tileTypeComboBox;
    private JSpinner elevationSpinner;
    private JButton setStartButton, setEndButton;
    private Position tempStart = null, tempEnd = null;
    private String currentEditMode = "none";

    private final Color PRIMARY_COLOR = new Color(48, 63, 159);
    private final Color SECONDARY_COLOR = new Color(255, 255, 255);
    private final Color ACCENT_COLOR = new Color(255, 171, 64);
    private final Color TEXT_COLOR = new Color(33, 33, 33);
    private final Color GRASS_COLOR = new Color(165, 214, 167);
    private final Color WATER_COLOR = new Color(144, 202, 249);
    private final Color OBSTACLE_COLOR = new Color(84, 110, 122);

    public gui2() {
        initializePerceptron();
        setupMainWindow();
        setupControlPanel();
        setupMazePanel();
        setEditMode("none");
        generateNewMaze();
        setSize(900, 700);
        setLocationRelativeTo(null);
    }

    private void initializePerceptron() {
        safetyPerceptron = new Perceptron(3, 0.1, 100);
        safetyPerceptron.setWeights(new double[]{-0.2, -0.8, 0.35, 0.5});
    }

    private void setupMainWindow() {
        setTitle("Maze Generator with Safety");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(SECONDARY_COLOR);

        JLabel title = new JLabel("Maze Generator with Safety", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PRIMARY_COLOR);
        title.setBorder(new EmptyBorder(15, 0, 15, 0));
        add(title, BorderLayout.NORTH);
    }

    private void setupControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        controlPanel.setBackground(new Color(245, 245, 245));
        controlPanel.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(224, 224, 224)),
            new EmptyBorder(10, 15, 10, 15)
        ));

        // Size controls 
        JPanel sizePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        sizePanel.setOpaque(false);
        sizePanel.add(createStyledLabel("Width:"));
        widthSpinner = createStyledSpinner(10, 2, 50, 1);
        sizePanel.add(widthSpinner);
        sizePanel.add(Box.createHorizontalStrut(15));
        sizePanel.add(createStyledLabel("Height:"));
        heightSpinner = createStyledSpinner(10, 2, 50, 1);
        sizePanel.add(heightSpinner);
        controlPanel.add(sizePanel);

        // Main buttons
        controlPanel.add(createRoundButton("✨ Generate Maze", PRIMARY_COLOR, e -> generateNewMaze()));
        controlPanel.add(createRoundButton("Find Path", ACCENT_COLOR, e -> findAndDisplayPath()));

        // Show safety checkbox 
        showSafetyCheckbox = new JCheckBox("Show Safety");
        styleCheckbox(showSafetyCheckbox);
        showSafetyCheckbox.addActionListener(e -> updateMazeDisplay());
        controlPanel.add(showSafetyCheckbox);

        // Tile editing controls
        JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        editPanel.setOpaque(false);
        editPanel.add(createStyledLabel("Tile:"));
        tileTypeComboBox = new JComboBox<>(MazeTile.TileType.values());
        styleComboBox(tileTypeComboBox);
        editPanel.add(tileTypeComboBox);
        editPanel.add(Box.createHorizontalStrut(10));
        editPanel.add(createStyledLabel("Elev:"));
        elevationSpinner = createStyledSpinner(5, 1, 10, 1);
        editPanel.add(elevationSpinner);
        controlPanel.add(editPanel);

        // Start/End buttons
        setStartButton = createRoundButton("Set Start", new Color(56, 142, 60), e -> setEditMode("start"));
        setEndButton = createRoundButton("Set End", new Color(198, 40, 40), e -> setEditMode("end"));
        controlPanel.add(setStartButton);
        controlPanel.add(setEndButton);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private void setupMazePanel() {
        mazePanel = new JPanel();
        mazePanel.setLayout(new GridLayout(10, 10, 2, 2));
        mazePanel.setBackground(new Color(250, 250, 250));
        mazePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(mazePanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(250, 250, 250));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void setEditMode(String mode) {
        currentEditMode = mode;
        setStartButton.setBackground(mode.equals("start") ? new Color(46, 125, 50) : new Color(56, 142, 60));
        setEndButton.setBackground(mode.equals("end") ? new Color(173, 20, 20) : new Color(198, 40, 40));
    }

    private void generateNewMaze() {
        int width = (Integer) widthSpinner.getValue();
        int height = (Integer) heightSpinner.getValue();
        maze = new MazeGrid(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                maze.getGrid()[y][x].setType(MazeTile.TileType.GRASS);
                maze.getGrid()[y][x].setElevation(5);
            }
        }

        maze.setStart(new Position(0, 0));
        maze.setEnd(new Position(width-1, height-1));
        tempStart = maze.getStart();
        tempEnd = maze.getEnd();
        maze.calculateObstacleDistances();
        updateMazeDisplay();
    }

private void updateMazeDisplay() {
    mazePanel.removeAll();
    mazePanel.setLayout(new GridLayout(maze.getHeight(), maze.getWidth(), 2, 2));

    Font infoFont = new Font("SansSerif", Font.PLAIN, 8);
    
    for (int y = 0; y < maze.getHeight(); y++) {
        for (int x = 0; x < maze.getWidth(); x++) {
            MazeTile tile = maze.getGrid()[y][x];
            JPanel cell = new JPanel(new GridBagLayout());
            cell.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(1, 1, 1, 1);
            gbc.weightx = 1;
            gbc.weighty = 1;
            gbc.fill = GridBagConstraints.BOTH;

            if (x == tempStart.x && y == tempStart.y) {
                cell.setBackground(new Color(56, 142, 60));
                JLabel label = new JLabel("START", SwingConstants.CENTER);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("SansSerif", Font.BOLD, 10));
                cell.add(label, gbc);
            }
            else if (x == tempEnd.x && y == tempEnd.y) {
                cell.setBackground(new Color(198, 40, 40));
                JLabel label = new JLabel("END", SwingConstants.CENTER);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("SansSerif", Font.BOLD, 10));
                cell.add(label, gbc);
            }
            else {
                Color baseColor = getBaseColor(tile);
                cell.setBackground(baseColor);
                
                if (showSafetyCheckbox.isSelected() && tile.getType() != MazeTile.TileType.OBSTACLE) {
                    cell.setBackground(isTileSafe(tile) ? darker(baseColor, 0.9f) : brighter(baseColor, 0.2f));
                }

                JPanel infoPanel = new JPanel(new GridLayout(4, 1, 0, 0));
                infoPanel.setOpaque(false);
                
                JLabel elevTitle = new JLabel("Elev:", SwingConstants.CENTER);
                elevTitle.setFont(infoFont);
                elevTitle.setForeground(darker(baseColor, 0.3f));
                
                JLabel elevValue = new JLabel(String.valueOf(tile.getElevation()), SwingConstants.CENTER);
                elevValue.setFont(infoFont);
                elevValue.setForeground(darker(baseColor, 0.5f));
                
                JLabel distTitle = new JLabel("Dist:", SwingConstants.CENTER);
                distTitle.setFont(infoFont);
                distTitle.setForeground(darker(baseColor, 0.3f));
                
                JLabel distValue = new JLabel(String.valueOf(tile.getDistanceToObstacle()), SwingConstants.CENTER);
                distValue.setFont(infoFont);
                distValue.setForeground(darker(baseColor, 0.5f));
                
                infoPanel.add(elevTitle);
                infoPanel.add(elevValue);
                infoPanel.add(distTitle);
                infoPanel.add(distValue);
                cell.add(infoPanel, gbc);
            }

            final int tileX = x;
            final int tileY = y;
            cell.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (currentEditMode.equals("start")) {
                        tempStart = new Position(tileX, tileY);
                        setEditMode("none");
                    }
                    else if (currentEditMode.equals("end")) {
                        tempEnd = new Position(tileX, tileY);
                        setEditMode("none");
                    }
                    else {
                        MazeTile tile = maze.getGrid()[tileY][tileX];
                        tile.setType((MazeTile.TileType) tileTypeComboBox.getSelectedItem());
                        tile.setElevation((Integer) elevationSpinner.getValue());

                        if (tile.getType() == MazeTile.TileType.OBSTACLE) {
                            tile.setDistanceToObstacle(0);
                            tile.setElevation(0);
                            maze.calculateObstacleDistances();
                        }
                    }
                    updateMazeDisplay();
                }
            });

            mazePanel.add(cell);
        }
    }

    mazePanel.revalidate();
    mazePanel.repaint();
}

    private Color getBaseColor(MazeTile tile) {
        switch (tile.getType()) {
            case GRASS: return GRASS_COLOR;
            case WATER: return WATER_COLOR;
            case OBSTACLE: return OBSTACLE_COLOR;
            default: return Color.WHITE;
        }
    }

    private boolean isTileSafe(MazeTile tile) {
        double[] features = {
                tile.getType() == MazeTile.TileType.WATER ? 1 : 0,
                tile.getElevation() / 10.0,
                tile.getDistanceToObstacle() / 10.0
        };
        return safetyPerceptron.predict(features) == 1;
    }

    private void findAndDisplayPath() {
        if (maze == null) return;

        maze.setStart(tempStart);
        maze.setEnd(tempEnd);
        List<Position> path = AStarPathfinder.findPath(maze, new TileSafetyChecker());

        if (path != null) {
            updateMazeDisplay();
            for (Position pos : path) {
                if (pos.equals(tempStart) )continue;
                if (pos.equals(tempEnd)) continue;
                
                Component comp = mazePanel.getComponent(pos.y * maze.getWidth() + pos.x);
                if (comp instanceof JPanel) {
                    ((JPanel)comp).setBackground(new Color(255, 183, 77));
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "No path found!", "Path Finding", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JSpinner createStyledSpinner(int value, int min, int max, int step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        spinner.setBorder(new EmptyBorder(0, 5, 0, 5));
        spinner.setPreferredSize(new Dimension(60, 28));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor)editor).getTextField().setColumns(3);
        }
        return spinner;
    }

    private JButton createRoundButton(String text, Color bgColor, ActionListener action) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (!isOpaque()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(bgColor);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.addActionListener(action);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setPreferredSize(new Dimension(100, 28));
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204)),
            BorderFactory.createEmptyBorder(0, 5, 0, 5)
        ));
    }

    private void styleCheckbox(JCheckBox checkbox) {
        checkbox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        checkbox.setForeground(TEXT_COLOR);
        checkbox.setFocusPainted(false);
        checkbox.setOpaque(false);
    }

    private Color darker(Color color, float factor) {
        return new Color(
                Math.max((int)(color.getRed() * factor), 0),
                Math.max((int)(color.getGreen() * factor), 0),
                Math.max((int)(color.getBlue() * factor), 0)
        );
    }

    private Color brighter(Color color, float factor) {
        return new Color(
                Math.min((int)(color.getRed() / factor), 255),
                Math.min((int)(color.getGreen() / factor), 255),
                Math.min((int)(color.getBlue() / factor), 255)
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            gui2 app = new gui2();
            app.setVisible(true);
        });
    }
}