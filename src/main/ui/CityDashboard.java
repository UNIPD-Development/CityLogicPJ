package ui;

import model.buildings.Building;
import model.city.CityState;
import model.grid.GridPosition;
import model.grid.UrbanGrid;
import observer.CityObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Desktop;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;

/*
 The dashboard registers itself as a CityObserver via the controller so it is updated automatically after every tick
  (It never calls tick() directly) all actions go through -> CityController
 */
public class CityDashboard extends JFrame implements CityObserver {

    //  Single font used everywhere
    private static final String FONT_NAME   = "Segoe UI";
    private static final int    FONT_PLAIN  = Font.PLAIN;
    private static final int    FONT_BOLD   = Font.BOLD;
    private static final int    BASE_SIZE   = 13;

    // Emoji per tipo di edificio
    private static final java.util.Map<String, String> BUILDING_EMOJI = java.util.Map.of(
        "Residential", "🏠",
        "Industrial",  "🏭",
        "Commercial",  "🏪",
        "PowerPlant",  "⚡",
        "Park",        "🌳",
        "Road",        "🛣️"
    );

    // Colour map for building types on the grid
    private static final java.util.Map<String, Color> BUILDING_COLORS = java.util.Map.of(
        "Residential", new Color(0x4CAF50),
        "Industrial",  new Color(0xFF5722),
        "Commercial",  new Color(0x2196F3),
        "PowerPlant",  new Color(0xFFC107),
        "Park",        new Color(0x8BC34A),
        "Road",        new Color(0x9E9E9E)
    );

    private static final int  CELL_SIZE      = 28;
    private static final int  CONTROL_WIDTH  = 220;
    private static final Color PANEL_BG      = new Color(0xF0F2F5);
    private static final Color HEADER_BG     = new Color(0xF0F2F5);
    private static final String EMOJI_FONT   = detectEmojiFont();

    private static String detectEmojiFont() {
        String[] preferred = {"Apple Color Emoji", "Segoe UI Emoji", "Noto Color Emoji", "Noto Emoji"};
        java.util.Set<String> available = new java.util.HashSet<>(
            java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : preferred) {
            if (available.contains(name)) return name;
        }
        return Font.SANS_SERIF;
    }

    // UI components
    private JLabel    lblBudget, lblPop, lblPollution, lblHappiness, lblTick, lblPolicy, lblHealth, lblEnergy, lblDisaster, lblDisasterPanel;
    private JPanel    gridPanel;
    private JTextArea logArea;
    private JButton[] gridButtons;
    private JComboBox<String> buildingSelector;

    // Policy toggles
    private JToggleButton toggleGreen;
    private JToggleButton toggleIndustrial;

    private final CityController controller;
    private String selectedType = "residential";

    // Stats table
    private DefaultTableModel statsTableModel;
    private JTable            statsTable;

    // Next Tick button with embedded tick counter
    private JButton  btnNextTick;
    private JLabel   lblTickBadge;
    private int      currentTick = 0;

    // Drag-to-paint state
    private boolean isDragging = false;

    //  Constructor
    public CityDashboard(CityController controller) {
        super("CityLogic");
        this.controller = controller;
        controller.registerObserver(this);
        buildUI();
        refreshGrid();
        setVisible(true);
    }

    //  Build UI
    private void buildUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(4, 4));
        getContentPane().setBackground(PANEL_BG);

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
    }

    // Header status bar
    private JPanel buildHeaderPanel() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(HEADER_BG);

        JPanel leftLabels = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 5));
        leftLabels.setBackground(HEADER_BG);

        lblDisaster  = statLabel("");
        lblTick      = statLabel("Tick: 0");
        lblBudget    = statLabel("Budget: 1000");
        lblPop       = statLabel("Pop: 0");
        lblPollution = statLabel("Poll: 0.0");
        lblHappiness = statLabel("Hap: 50.0");
        lblHealth    = statLabel("Health: 0.0");
        lblEnergy    = statLabel("Energy: 0.0");
        lblPolicy    = statLabel("Policy: Green");
        lblTick.setForeground(new Color(0xF0F2F5));
        lblBudget.setForeground(new Color(0xF0F2F5));
        lblPop.setForeground(new Color(0xF0F2F5));
        lblPollution.setForeground(new Color(0xF0F2F5));
        lblHappiness.setForeground(new Color(0xF0F2F5));
        lblHealth.setForeground(new Color(0xF0F2F5));
        lblEnergy.setForeground(new Color(0xF0F2F5));
        lblPolicy.setForeground(new Color(0xF0F2F5));
        lblDisaster.setForeground(new Color(0xF0F2F5));

        for (JLabel l : new JLabel[]{lblDisaster, lblTick, lblBudget, lblPop, lblPollution,
                                      lblHappiness, lblHealth, lblEnergy, lblPolicy}) {
            leftLabels.add(l);
        }

        JButton btnInfo = new JButton("i") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ButtonModel m = getModel();
                Color bg = m.isPressed()  ? new Color(0x3949AB)
                         : m.isRollover() ? new Color(0x5C6BC0)
                         : new Color(0x7986CB);
                g2.setColor(bg);
                int d = Math.min(getWidth(), getHeight()) - 2;
                g2.fillOval((getWidth() - d) / 2, (getHeight() - d) / 2, d, d);
                g2.setFont(appFont(FONT_BOLD, BASE_SIZE));
                g2.setColor(Color.WHITE);
                String t = getText();
                FontMetrics fm = g2.getFontMetrics();
                java.awt.geom.Rectangle2D bounds = fm.getStringBounds(t, g2);
                int tx = (int) Math.round((getWidth()  - bounds.getWidth())  / 2);
                int ty = (int) Math.round((getHeight() - bounds.getHeight()) / 2 + fm.getAscent());
                g2.drawString(t, tx, ty);
                g2.dispose();
            }
        };
        btnInfo.setPreferredSize(new Dimension(28, 28));
        btnInfo.setOpaque(false);
        btnInfo.setContentAreaFilled(false);
        btnInfo.setBorderPainted(false);
        btnInfo.setFocusPainted(false);
        btnInfo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnInfo.setToolTipText("Game Rules");
        btnInfo.addActionListener(e -> showInfoDialog());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        rightPanel.setBackground(HEADER_BG);
        rightPanel.add(btnInfo);

        bar.add(leftLabels, BorderLayout.CENTER);
        bar.add(rightPanel, BorderLayout.EAST);
        return bar;
    }

    private void showInfoDialog() {
        String html =
            "<html><body style='font-family:Segoe UI,sans-serif;font-size:12px;margin:8px'>" +
            "<h2 style='color:#1A237E;margin-bottom:4px'>CityLogic — Game Rules</h2>" +

            "<h3 style='color:#283593;margin-top:10px;margin-bottom:2px'>Buildings (cost / effects per tick)</h3>" +
            "<table border='0' cellpadding='4' cellspacing='0' width='100%'>" +
            "<tr style='background:#E8EAF6'><th align='left'>Type</th><th align='right'>Cost</th><th align='left'>  Effects per tick</th></tr>" +
            "<tr style='background:#F5F5F5'><td>🏠 Residential</td><td align='right'>80</td><td>  Pop +5 (+10 near PowerPlant), Budget -2, Happiness +1</td></tr>" +
            "<tr><td>🏪 Commercial</td><td align='right'>150</td><td>  Budget +8, Pollution +1, Happiness +1  <i>(scaled by policy)</i></td></tr>" +
            "<tr style='background:#F5F5F5'><td>🏭 Industrial</td><td align='right'>200</td><td>  Budget +15, Pollution +4, Happiness -2  <i>(scaled by policy)</i></td></tr>" +
            "<tr><td>⚡ PowerPlant</td><td align='right'>300</td><td>  Produces 25 energy, Budget -5, Pollution +2  <i>(scaled by policy)</i></td></tr>" +
            "<tr style='background:#F5F5F5'><td>🌳 Park</td><td align='right'>100</td><td>  Happiness +5, Budget -3, Pollution -2</td></tr>" +
            "<tr><td>🛣️ Road</td><td align='right'>50</td><td>  Budget -1, Happiness +0.5</td></tr>" +
            "</table>" +

            "<p style='margin-top:6px;color:#555'>Energy: each building consumes energy (Residential 2, Commercial 4, Industrial 8, PowerPlant 1).<br>" +
            "Residential doubles population growth when a PowerPlant is within 3 cells.</p>" +

            "<h3 style='color:#283593;margin-top:10px;margin-bottom:2px'>City Policies</h3>" +
            "<table border='0' cellpadding='4' cellspacing='0' width='100%'>" +
            "<tr style='background:#E8EAF6'><th align='left'>Policy</th><th align='left'>Pollution</th><th align='left'>Income</th></tr>" +
            "<tr style='background:#F5F5F5'><td>🟢 Green</td><td>×0.70 (-30%)</td><td>×0.80 (-20%)</td></tr>" +
            "<tr><td>🔴 Industrial Expansion</td><td>×1.30 (+30%)</td><td>×1.20 (+20%)</td></tr>" +
            "</table>" +

            "<h3 style='color:#283593;margin-top:10px;margin-bottom:2px'>Disasters (5% chance each tick if none active)</h3>" +
            "<table border='0' cellpadding='4' cellspacing='0' width='100%'>" +
            "<tr style='background:#E8EAF6'><th align='left'>Disaster</th><th align='left'>Duration</th><th align='left'>Effects</th></tr>" +
            "<tr style='background:#F5F5F5'><td>🔥 Fire</td><td>1 tick</td><td>Pop -10%-30%, Happiness -15, 1 random building destroyed; each active tick: Pop -5%, Happiness -5</td></tr>" +
            "<tr><td>🌡️ Heat Wave</td><td>2 ticks</td><td>Each active tick: energy consumption ×2, PowerPlant output ÷2</td></tr>" +
            "<tr style='background:#F5F5F5'><td>📉 Economic Crash</td><td>3 ticks</td><td>On start: Budget -1000; while active: all building costs ×2</td></tr>" +
            "</table>" +

            "<h3 style='color:#283593;margin-top:10px;margin-bottom:2px'>Controls</h3>" +
            "<ul style='margin:2px 0 0 16px;padding:0'>" +
            "<li><b>Left click / drag</b> on grid → place selected building</li>" +
            "<li><b>Right click</b> on grid → remove building</li>" +
            "<li><b>Next Tick</b> → advance simulation by one turn</li>" +
            "<li><b>Save / Load</b> → persist or restore city state</li>" +
            "</ul>" +

            "</body></html>";

        JEditorPane pane = new JEditorPane("text/html", html);
        pane.setEditable(false);
        pane.setBackground(Color.WHITE);
        pane.setBorder(new EmptyBorder(4, 4, 4, 4));

        JScrollPane scroll = new JScrollPane(pane);
        scroll.setPreferredSize(new Dimension(680, 480));
        scroll.getVerticalScrollBar().setValue(0);

        JOptionPane.showMessageDialog(this, scroll, "Game Rules", JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel statLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        return l;
    }

    //  Center: grid + log (left) | controls (right)
    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(4, 4));
        center.setBackground(PANEL_BG);
        center.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel leftPanel = new JPanel(new BorderLayout(0, 4));
        leftPanel.setBackground(PANEL_BG);
        leftPanel.add(buildGridPanel(), BorderLayout.CENTER);
        leftPanel.add(buildLogPanel(),  BorderLayout.SOUTH);

        center.add(leftPanel,           BorderLayout.CENTER);
        center.add(buildControlPanel(), BorderLayout.EAST);
        return center;
    }

    //  20×20 clickable + draggable grid
    private JPanel buildGridPanel() {
        gridPanel = new JPanel(new GridLayout(UrbanGrid.SIZE, UrbanGrid.SIZE, 1, 1));
        gridPanel.setBackground(Color.DARK_GRAY);
        gridPanel.setPreferredSize(new Dimension(
            UrbanGrid.SIZE * CELL_SIZE, UrbanGrid.SIZE * CELL_SIZE));

        gridButtons = new JButton[UrbanGrid.SIZE * UrbanGrid.SIZE];
        for (int r = 0; r < UrbanGrid.SIZE; r++) {
            for (int c = 0; c < UrbanGrid.SIZE; c++) {
                final GridPosition pos = new GridPosition(r, c);
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        // Fill background ourselves — bypasses Aqua L&F on Mac
                        g2.setColor(getModel().isPressed() ? getBackground().darker() : getBackground());
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        String text = getText();
                        if (text != null && !text.isEmpty()) {
                            g2.setFont(getFont());
                            FontMetrics fm = g2.getFontMetrics();
                            int x = (getWidth()  - fm.stringWidth(text)) / 2;
                            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                            g2.setColor(getForeground());
                            g2.drawString(text, x, y);
                        }
                        g2.dispose();
                    }
                    @Override protected void paintBorder(Graphics g) {}
                };
                btn.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                btn.setOpaque(false);
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                // Use best available emoji font for this platform
                btn.setFont(new Font(EMOJI_FONT, FONT_PLAIN, 14));
                btn.setToolTipText(pos.toString());

                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            handleRemove(pos);
                        } else {
                            handlePlace(pos);
                            isDragging = true;
                        }
                    }
                    @Override
                    public void mouseReleased(MouseEvent e) {
                        isDragging = false;
                    }
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        // Paint while dragging (left button held)
                        if (isDragging && SwingUtilities.isLeftMouseButton(e)) {
                            handlePlace(pos);
                        }
                    }
                });

                gridButtons[r * UrbanGrid.SIZE + c] = btn;
                gridPanel.add(btn);
            }
        }

        JScrollPane scroll = new JScrollPane(gridPanel);
        JPanel wrap = new JPanel(new BorderLayout(0, 4));
        wrap.setBackground(PANEL_BG);

        JLabel hint = new JLabel(
            "Urban Grid  —  Left click/drag: place   |   Right click: remove",
            SwingConstants.CENTER);
        hint.setFont(appFont(FONT_PLAIN, BASE_SIZE - 1));
        hint.setForeground(new Color(0x607D8B));
        wrap.add(hint,   BorderLayout.NORTH);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    //  Right control panel
    private JPanel buildControlPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(PANEL_BG);
        p.setBorder(new EmptyBorder(8, 12, 8, 12));
        p.setPreferredSize(new Dimension(CONTROL_WIDTH, 0));

        // Disasters
        p.add(centeredSectionLabel("Disasters"));
        p.add(Box.createVerticalStrut(4));
        lblDisasterPanel = new JLabel("No active disaster", SwingConstants.CENTER);
        lblDisasterPanel.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        lblDisasterPanel.setForeground(new Color(0x607D8B));
        lblDisasterPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblDisasterPanel.setMaximumSize(new Dimension(CONTROL_WIDTH, 20));
        p.add(lblDisasterPanel);
        p.add(Box.createVerticalStrut(14));

        // Building type
        p.add(centeredSectionLabel("Building Type"));
        p.add(Box.createVerticalStrut(4));

        buildingSelector = new JComboBox<>(new String[]{
            "residential", "industrial", "commercial", "powerplant", "park", "road"
        });
        buildingSelector.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        buildingSelector.setMaximumSize(new Dimension(CONTROL_WIDTH, 30));
        buildingSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
        buildingSelector.addActionListener(e ->
            selectedType = (String) buildingSelector.getSelectedItem());
        p.add(buildingSelector);
        p.add(Box.createVerticalStrut(14));

        // Simulation
        p.add(centeredSectionLabel("Simulation"));
        p.add(Box.createVerticalStrut(4));
        p.add(buildNextTickButton());
        p.add(Box.createVerticalStrut(14));

        // City Policy
        p.add(centeredSectionLabel("City Policy"));
        p.add(Box.createVerticalStrut(6));
        p.add(buildPolicyToggleRow("Green",      true,  () -> {
            controller.activateGreenPolicy();
            setPolicyToggle(true);
        }));
        p.add(Box.createVerticalStrut(6));
        p.add(buildPolicyToggleRow("Industrial", false, () -> {
            controller.activateIndustrialPolicy();
            setPolicyToggle(false);
        }));
        p.add(Box.createVerticalStrut(14));

        // Persistence
       
        p.add(Box.createVerticalStrut(6));
        p.add(centeredActionButton("Save City", () -> {
            try {
                controller.saveCity();
                JOptionPane.showMessageDialog(this, "City saved to " + CityController.SAVE_FILE);
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(this, "Save failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }));
        p.add(Box.createVerticalStrut(4));
        p.add(centeredActionButton("Load City", () -> {
            try {
                controller.loadCity();
                refreshGrid();
                JOptionPane.showMessageDialog(this, "City loaded from " + CityController.SAVE_FILE);
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(this, "Load failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }));
        p.add(Box.createVerticalStrut(4));
        p.add(centeredActionButton("New Game", this::confirmNewGame));
        p.add(Box.createVerticalStrut(4));
        p.add(centeredActionButton("Web Dashboard", this::openWebDashboard));
        p.add(Box.createVerticalStrut(14));

        // City Stats
        p.add(centeredSectionLabel("City Stats"));
        p.add(Box.createVerticalStrut(4));
        p.add(buildStatsTable());

    

        p.add(Box.createVerticalGlue());
        return p;
    }

    // Next Tick button with embedded tick badge
    private JPanel buildNextTickButton() {
        // Custom button that renders "Next Tick" + a white pill badge with the tick number
        btnNextTick = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Button background (honour pressed/hover states)
                ButtonModel model = getModel();
                Color bg = model.isPressed()
                    ? new Color(0x1A237E)
                    : (model.isRollover() ? new Color(0x3949AB) : new Color(0x283593));
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // "Next Tick" label
                g2.setFont(appFont(FONT_BOLD, BASE_SIZE));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String label = "Next Tick";
                int labelW = fm.stringWidth(label);

                // Badge dimensions
                String badgeText = String.valueOf(currentTick);
                Font badgeFont = appFont(FONT_BOLD, BASE_SIZE - 1);
                g2.setFont(badgeFont);
                FontMetrics bfm = g2.getFontMetrics();
                int badgeTextW = bfm.stringWidth(badgeText);
                int badgePad   = 8;
                int badgeW     = Math.max(badgeTextW + badgePad * 2, 28);
                int badgeH     = getHeight() - 10;
                int badgeX     = getWidth() - badgeW - 8;
                int badgeY     = 5;

                // Draw label centred to the left of the badge
                int labelX = (badgeX - labelW) / 2;
                int labelY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.setFont(appFont(FONT_BOLD, BASE_SIZE));
                g2.setColor(Color.WHITE);
                g2.drawString(label, labelX, labelY);

                // White pill badge
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(badgeX, badgeY, badgeW, badgeH, badgeH, badgeH);

                // Badge text (dark)
                g2.setFont(badgeFont);
                g2.setColor(new Color(0x283593));
                int btx = badgeX + (badgeW - badgeTextW) / 2;
                int bty = badgeY + (badgeH + bfm.getAscent() - bfm.getDescent()) / 2;
                g2.drawString(badgeText, btx, bty);

                g2.dispose();
            }
        };
        btnNextTick.setPreferredSize(new Dimension(CONTROL_WIDTH - 24, 36));
        btnNextTick.setMaximumSize(new Dimension(CONTROL_WIDTH - 24, 36));
        btnNextTick.setMinimumSize(new Dimension(CONTROL_WIDTH - 24, 36));
        btnNextTick.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnNextTick.setOpaque(false);
        btnNextTick.setContentAreaFilled(false);
        btnNextTick.setBorderPainted(false);
        btnNextTick.setFocusPainted(false);
        btnNextTick.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNextTick.addActionListener(e -> controller.nextTick());

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrap.setOpaque(false);
        wrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrap.add(btnNextTick);
        return wrap;
    }

    // Policy toggle row
    private JPanel buildPolicyToggleRow(String label, boolean isGreen, Runnable action) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(CONTROL_WIDTH - 24, 32));
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(appFont(FONT_PLAIN, BASE_SIZE));

        JToggleButton toggle = createToggle(isGreen);
        toggle.addActionListener(e -> {
            if (!toggle.isSelected()) {
                toggle.setSelected(true);
                return;
            }
            action.run();
            setPolicyToggle(isGreen);
        });

        if (isGreen) toggleGreen      = toggle;
        else         toggleIndustrial = toggle;

        row.add(lbl,    BorderLayout.WEST);
        row.add(toggle, BorderLayout.EAST);
        return row;
    }

    private JToggleButton createToggle(boolean initiallyOn) {
        JToggleButton t = new JToggleButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int arc = h;
                g2.setColor(isSelected() ? new Color(0x1A237E) : new Color(0xD1D1D6));
                g2.fillRoundRect(0, 0, w, h, arc, arc);
                int diameter = h - 4;
                int x = isSelected() ? w - diameter - 2 : 2;
                g2.setColor(Color.WHITE);
                g2.fillOval(x, 2, diameter, diameter);
                g2.dispose();
            }
        };
        t.setSelected(initiallyOn);
        t.setPreferredSize(new Dimension(48, 26));
        t.setMinimumSize(new Dimension(48, 26));
        t.setMaximumSize(new Dimension(48, 26));
        t.setOpaque(false);
        t.setContentAreaFilled(false);
        t.setBorderPainted(false);
        t.setFocusPainted(false);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return t;
    }

    private void setPolicyToggle(boolean greenActive) {
        if (toggleGreen      != null) toggleGreen.setSelected(greenActive);
        if (toggleIndustrial != null) toggleIndustrial.setSelected(!greenActive);
        repaint();
    }

    // Stats table — zero extra space below last row
    private JPanel buildStatsTable() {
        statsTableModel = new DefaultTableModel(
            new Object[]{"Metric", "Value"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        String[][] rows = {
            {"Budget",     "1000"},
            {"Population", "0"},
            {"Pollution",  "0.0"},
            {"Happiness",  "50.0"},
            {"Health",     "0.0"},
            {"Energy",     "0.0"}
        };
        for (String[] row : rows) statsTableModel.addRow(row);

        statsTable = new JTable(statsTableModel);
        statsTable.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        statsTable.setRowHeight(24);

        // Header
        statsTable.getTableHeader().setFont(appFont(FONT_BOLD, BASE_SIZE));
        statsTable.getTableHeader().setBackground(new Color(0x1A237E));
        statsTable.getTableHeader().setForeground(Color.WHITE);
        statsTable.getTableHeader().setReorderingAllowed(false);

        statsTable.getColumnModel().getColumn(0).setPreferredWidth(105);
        statsTable.getColumnModel().getColumn(1).setPreferredWidth(85);

        // Alternating row renderer
        statsTable.setDefaultRenderer(Object.class,
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                    super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                    setFont(appFont(FONT_PLAIN, BASE_SIZE));
                    setBackground(row % 2 == 0 ? new Color(0xECEFF1) : Color.WHITE);
                    setBorder(new EmptyBorder(0, 6, 0, 6));
                    setHorizontalAlignment(col == 1 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                    return this;
                }
            });

        int rowCount    = statsTableModel.getRowCount();
        int rowHeight   = statsTable.getRowHeight();
        int headerH     = statsTable.getTableHeader().getPreferredSize().height;
        int tableWidth  = CONTROL_WIDTH - 24;
        int bodyH       = rowCount * rowHeight;       // exact body height, no empty rows
        int totalH      = headerH + bodyH;

        // Viewport sized to exact body height → no empty space below last row
        statsTable.setPreferredScrollableViewportSize(new Dimension(tableWidth, bodyH));

        JScrollPane scroll = new JScrollPane(statsTable,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(tableWidth, totalH));
        scroll.setMaximumSize(new Dimension(tableWidth, totalH));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(tableWidth, totalH));
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    //  Helper: section label, centred
    private JLabel centeredSectionLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(appFont(FONT_BOLD, BASE_SIZE));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(CONTROL_WIDTH, 20));
        return l;
    }

    //  Helper: full-width centred button
    private JButton centeredActionButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        btn.setMaximumSize(new Dimension(CONTROL_WIDTH - 24, 32));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    //  Log area
    private JPanel buildLogPanel() {
        logArea = new JTextArea(5, 0);
        logArea.setEditable(false);
        logArea.setFont(appFont(FONT_PLAIN, BASE_SIZE - 1));
        logArea.setBackground(new Color(0x1E1E1E));
        logArea.setForeground(new Color(0xA8FF60));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(0, 110));

        JLabel title = new JLabel("Simulation Log");
        title.setFont(appFont(FONT_BOLD, BASE_SIZE));

        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setBorder(new EmptyBorder(0, 6, 4, 6));
        p.add(title,  BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // Grid event handlers
    private void handlePlace(GridPosition pos) {
        try {
            controller.placeBuilding(selectedType, pos);
            refreshCell(pos);
            String crashNote = controller.isEconomicCrashActive() ? " [ECONOMIC CRASH: cost x2]" : "";
            log("Placed " + selectedType + " at " + pos + crashNote);
        } catch (InsufficientBudgetException e) {
            if (!isDragging)
                log("⚠ You can't build a " + selectedType + " — Budget: " + e.getBudget() + "  Cost: " + e.getCost());
        } catch (IllegalArgumentException e) {
            if (!isDragging)
                log("Cannot place: " + e.getMessage());
        }
    }

    private void handleRemove(GridPosition pos) {
        Building removed = controller.removeBuilding(pos);
        if (removed != null) {
            refreshCell(pos);
            log("Removed " + removed.getName() + " from " + pos);
        }
    }

    // CityObserver callback
    @Override
    public void onCityUpdate(CityState state) {
        SwingUtilities.invokeLater(() -> {
            currentTick = state.getTick();

          

            // Update disaster status label
            java.util.List<String> active = new java.util.ArrayList<>();
            if (controller.isFireActive())
                active.add("FIRE (" + controller.getFireTicks() + "t)");
            if (controller.isHeatWaveActive())
                active.add("HEAT WAVE (" + controller.getHeatWaveTicks() + "t)");
            if (controller.isEconomicCrashActive())
                active.add("ECONOMIC CRASH (" + controller.getEconomicCrashTicks() + "t)");
            lblDisaster.setText(active.isEmpty() ? "" : "! " + String.join(" | ", active));
            if (lblDisasterPanel != null)
                lblDisasterPanel.setText(active.isEmpty() ? "No active disaster" : String.join(" | ", active));
            if (lblDisasterPanel != null)
                lblDisasterPanel.setForeground(active.isEmpty() ? new Color(0x607D8B) : new Color(0xE53935));
            lblPolicy.setText(    "Policy: " + controller.getCurrentPolicyName());

         
               
                statsTableModel.setValueAt(String.format("%.0f",  state.getBudget()),      0, 1);
                statsTableModel.setValueAt(String.valueOf(state.getPopulation()),           1, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getPollution()),   2, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getHappiness()),   3, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getCityHealth()),  4, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getEnergy()),      5, 1);
            

            // Repaint tick button so badge updates
            if (btnNextTick != null) btnNextTick.repaint();

            refreshGrid();
            log(state.toString());
            for (String ev : controller.getLastDisasterEvents()) log(ev);
        });
    }

    // Grid refresh
    private void refreshGrid() {
        for (int r = 0; r < UrbanGrid.SIZE; r++)
            for (int c = 0; c < UrbanGrid.SIZE; c++)
                refreshCell(new GridPosition(r, c));
    }

    private void refreshCell(GridPosition pos) {
        JButton btn = gridButtons[pos.row() * UrbanGrid.SIZE + pos.col()];
        Building b  = controller.getBuildingAt(pos);
        if (b == null) {
            btn.setBackground(new Color(0xECEFF1));
            btn.setText("");
            btn.setToolTipText(pos + " empty");
        } else {
            Color  color = BUILDING_COLORS.getOrDefault(b.getName(), Color.GRAY);
            String emoji = BUILDING_EMOJI.getOrDefault(b.getName(),
                String.valueOf(b.getName().charAt(0)));
            btn.setBackground(color);
            btn.setText(emoji);
            btn.setForeground(Color.WHITE);
            btn.setToolTipText(pos + " " + b.getDescription());
        }
    }

    private void confirmNewGame() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Start a new game? All unsaved progress will be lost.",
            "New Game",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            controller.resetGame();
            logArea.setText("");
            setPolicyToggle(true);
        }
    }

    private void openWebDashboard() {
        try {
            Desktop.getDesktop().browse(new URI("http://localhost:8080"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Cannot open browser: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Logging
    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // Font helper
    private static Font appFont(int style, int size) {
        Font f = new Font(FONT_NAME, style, size);
        if (!f.getFamily().equalsIgnoreCase(FONT_NAME)) {
            f = new Font(Font.SANS_SERIF, style, size);
        }
        return f;
    }
}
