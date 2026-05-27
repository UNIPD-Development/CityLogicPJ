package ui;

import model.buildings.Building;
import model.city.CityState;
import model.grid.UrbanGrid;
import observer.CityObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
<<<<<<< Updated upstream
=======
import javax.swing.border.TitledBorder;
>>>>>>> Stashed changes
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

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
    private static final Color HEADER_BG     = new Color(0x263238);

    // UI components
    private JLabel    lblBudget, lblPop, lblPollution, lblHappiness, lblTick, lblPolicy, lblHealth, lblEnergy, lblDisaster;
    private JPanel    gridPanel;
    private JTextArea logArea;
    private JButton[] gridButtons;
    private JComboBox<String> buildingSelector;

    // Policy toggles
    private JToggleButton toggleGreen;
    private JToggleButton toggleIndustrial;

    private final CityController controller;
    private String selectedType = "residential";

<<<<<<< Updated upstream
    // Stats table
    private DefaultTableModel statsTableModel;
    private JTable            statsTable;
=======
    // Stats table (bottom-right panel)
    private DefaultTableModel statsTableModel;

    // Constructor 
>>>>>>> Stashed changes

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

        add(buildStatsPanel(),  BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildLogPanel(),    BorderLayout.SOUTH);
    }

<<<<<<< Updated upstream
    //  Slim header 
=======
    // Compact header bar at top — only Tick and Policy
>>>>>>> Stashed changes
    private JPanel buildStatsPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        p.setBackground(HEADER_BG);

<<<<<<< Updated upstream
        lblTick      = statLabel("Tick: 0");
        lblBudget    = statLabel("Budget: 1000");
        lblPop       = statLabel("Population: 0");
        lblPollution = statLabel("Pollution: 0.0");
        lblHappiness = statLabel("Happiness: 50.0");
        lblHealth    = statLabel("Health: 0.0");
        lblEnergy    = statLabel("Energy: 0.0");
        lblEnergy.setForeground(new Color(0xFFC107));
        lblPolicy    = statLabel("Policy: GreenPolicy");
        lblDisaster  = statLabel("");
        lblDisaster.setForeground(new Color(0xFF5722));

        for (JLabel l : new JLabel[]{lblTick, lblBudget, lblPop, lblPollution, lblHappiness, lblHealth, lblEnergy, lblPolicy, lblDisaster})
            p.add(l);
        JLabel title = new JLabel("CityLogic");
        title.setForeground(Color.WHITE);
        title.setFont(appFont(FONT_BOLD, BASE_SIZE + 2));
        p.add(title);

        // Hidden labels — required by onCityUpdate()
        lblTick      = hiddenLabel();
        lblPolicy    = hiddenLabel();
        lblBudget    = hiddenLabel();
        lblPop       = hiddenLabel();
        lblPollution = hiddenLabel();
        lblHappiness = hiddenLabel();
        lblHealth    = hiddenLabel();

=======
        lblTick   = statLabel("Tick: 0");
        lblPolicy = statLabel("Policy: GreenPolicy");

        // Hidden labels kept for compatibility with onCityUpdate
        lblBudget    = new JLabel(); lblBudget.setVisible(false);
        lblPop       = new JLabel(); lblPop.setVisible(false);
        lblPollution = new JLabel(); lblPollution.setVisible(false);
        lblHappiness = new JLabel(); lblHappiness.setVisible(false);
        lblHealth    = new JLabel(); lblHealth.setVisible(false);

        p.add(lblTick);
        p.add(lblPolicy);
>>>>>>> Stashed changes
        return p;
    }

    private JLabel hiddenLabel() {
        JLabel l = new JLabel();
        l.setVisible(false);
        return l;
    }

    private JLabel statLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        return l;
    }

    //  Center: grid + controls 
    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(4, 4));
        center.setBackground(PANEL_BG);
        center.setBorder(new EmptyBorder(6, 6, 6, 6));
        center.add(buildGridPanel(),    BorderLayout.CENTER);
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
                final int row = r, col = c;
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                btn.setMargin(new Insets(0, 0, 0, 0));
                // Slightly larger font to show emoji clearly
                btn.setFont(new Font("Segoe UI Emoji", FONT_PLAIN, 14));
                btn.setToolTipText("[" + r + "," + c + "]");

                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            handleRemove(row, col);
                        } else {
                            isDragging = true;
                            handlePlace(row, col);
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
                            handlePlace(row, col);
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

        // ── Building type ──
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

        // ── Simulation ──
        p.add(centeredSectionLabel("Simulation"));
        p.add(Box.createVerticalStrut(4));
        p.add(buildNextTickButton());
        p.add(Box.createVerticalStrut(14));

        // ── City Policy ──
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

        // ── Persistence ──
        p.add(centeredSectionLabel("Persistence"));
        p.add(Box.createVerticalStrut(4));
        p.add(centeredActionButton("Save City", () -> controller.saveCity(this)));
        p.add(Box.createVerticalStrut(4));
        p.add(centeredActionButton("Load City", () -> {
            controller.loadCity(this);
            refreshGrid();
        }));
        p.add(Box.createVerticalStrut(14));

        // ── City Stats ──
        p.add(centeredSectionLabel("City Stats"));
        p.add(Box.createVerticalStrut(4));
        p.add(buildStatsTable());

        p.add(Box.createVerticalStrut(16));
        p.add(buildStatsTable());

        p.add(Box.createVerticalGlue());
        return p;
    }

<<<<<<< Updated upstream
    // ──Next Tick button with embedded tick badge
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

        JToggleButton toggle = createIOSToggle(isGreen);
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

     
    private JToggleButton createIOSToggle(boolean initiallyOn) {
        JToggleButton t = new JToggleButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int arc = h;
                g2.setColor(isSelected() ? new Color(0x34C759) : new Color(0xD1D1D6));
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
=======
>>>>>>> Stashed changes
    private JPanel buildStatsTable() {
        statsTableModel = new DefaultTableModel(
            new Object[]{"Metric", "Value"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

<<<<<<< Updated upstream
=======
        // Initial rows
>>>>>>> Stashed changes
        String[][] rows = {
            {"Budget",     "1000"},
            {"Population", "0"},
            {"Pollution",  "0.0"},
            {"Happiness",  "50.0"},
            {"Health",     "0.0"}
        };
        for (String[] row : rows) statsTableModel.addRow(row);

<<<<<<< Updated upstream
        statsTable = new JTable(statsTableModel);
        statsTable.setFont(appFont(FONT_PLAIN, BASE_SIZE));
        statsTable.setRowHeight(24);

        // Header
        statsTable.getTableHeader().setFont(appFont(FONT_BOLD, BASE_SIZE));
        statsTable.getTableHeader().setBackground(HEADER_BG);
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
=======
        JTable table = new JTable(statsTableModel);
        table.setFont(new Font("Monospaced", Font.PLAIN, 11));
        table.setRowHeight(22);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(0x263238));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setBackground(new Color(0xF5F5F5));
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);

        // Alternate row colour
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBackground(row % 2 == 0 ? new Color(0xECEFF1) : Color.WHITE);
                if (col == 1) setHorizontalAlignment(SwingConstants.RIGHT);
                else          setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(160, 140));
        scroll.setMaximumSize(new Dimension(160, 140));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0x263238), 1),
            "City Stats");
        border.setTitleFont(new Font("Arial", Font.BOLD, 11));
        wrapper.setBorder(border);
>>>>>>> Stashed changes
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

<<<<<<< Updated upstream
    //  Helper: section label, centred 
    private JLabel centeredSectionLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(appFont(FONT_BOLD, BASE_SIZE));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(CONTROL_WIDTH, 20));
=======
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
>>>>>>> Stashed changes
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
    private void handlePlace(int row, int col) {
        String err = controller.placeBuilding(selectedType, row, col);
        if (err != null) {
            // Silent during drag to avoid flooding the log
            if (!isDragging) log("Cannot place: " + err);
        } else {
            refreshCell(row, col);
            String crashNote = controller.isEconomicCrashActive() ? " [CRASH: cost x2]" : "";
            log("Placed " + selectedType + " at [" + row + "," + col + "]" + crashNote);
        }
    }

    private void handleRemove(int row, int col) {
        Building removed = controller.removeBuilding(row, col);
        if (removed != null) {
            refreshCell(row, col);
            log("Removed " + removed.getName() + " from [" + row + "," + col + "]");
        }
    }

<<<<<<< Updated upstream
    // ── CityObserver callback ─────────────────────────────────────────────────
    @Override
    public void onCityUpdate(CityState state) {
        SwingUtilities.invokeLater(() -> {
            currentTick = state.getTick();

            lblTick.setText(      "Tick: "   + state.getTick());
            lblBudget.setText(    "Budget: " + String.format("%.0f", state.getBudget()));
            lblPop.setText(       "Pop: "    + state.getPopulation());
            lblPollution.setText( "Poll: "   + String.format("%.1f", state.getPollution()));
            lblHappiness.setText( "Hap: "    + String.format("%.1f", state.getHappiness()));
            lblHealth.setText(    "Health: " + String.format("%.1f", state.getCityHealth()));
            lblEnergy.setText(    "Energy: " + String.format("%.1f", state.getEnergy()));
            lblPolicy.setText(    "Policy: " + controller.getCurrentPolicyName());

            // Update disaster status label
            java.util.List<String> active = new java.util.ArrayList<>();
            if (controller.getEngine().getDisasterManager().isHeatWaveActive())
                active.add("HEAT WAVE (" + controller.getEngine().getDisasterManager().getHeatWaveTicks() + "t)");
            if (controller.getEngine().getDisasterManager().isEconomicCrashActive())
                active.add("CRASH (" + controller.getEngine().getDisasterManager().getEconomicCrashTicks() + "t)");
            lblDisaster.setText(active.isEmpty() ? "" : "! " + String.join(" | ", active));
            lblPolicy.setText(    "Policy: " + controller.getCurrentPolicyName());

=======
    @Override
    public void onCityUpdate(CityState state) {
        SwingUtilities.invokeLater(() -> {
            lblTick.setText(      "Tick: "       + state.getTick());
            lblBudget.setText(    "Budget: "     + String.format("%.0f", state.getBudget()));
            lblPop.setText(       "Pop: "        + state.getPopulation());
            lblPollution.setText( "Poll: "       + String.format("%.1f", state.getPollution()));
            lblHappiness.setText( "Hap: "        + String.format("%.1f", state.getHappiness()));
            lblHealth.setText(    "Health: "     + String.format("%.1f", state.getCityHealth()));
            lblPolicy.setText(    "Policy: "     + controller.getCurrentPolicyName());

            // Refresh stats table
>>>>>>> Stashed changes
            if (statsTableModel != null) {
                statsTableModel.setValueAt(String.format("%.0f",  state.getBudget()),      0, 1);
                statsTableModel.setValueAt(String.valueOf(state.getPopulation()),           1, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getPollution()),   2, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getHappiness()),   3, 1);
                statsTableModel.setValueAt(String.format("%.1f",  state.getCityHealth()),  4, 1);
            }

<<<<<<< Updated upstream
            // Repaint tick button so badge updates
            if (btnNextTick != null) btnNextTick.repaint();

=======
>>>>>>> Stashed changes
            refreshGrid();
            log(state.toString());
            for (String ev : controller.getLastDisasterEvents()) log(ev);
        });
    }

    // Grid refresh 
    private void refreshGrid() {
        for (int r = 0; r < UrbanGrid.SIZE; r++)
            for (int c = 0; c < UrbanGrid.SIZE; c++)
                refreshCell(r, c);
    }

    private void refreshCell(int r, int c) {
        JButton btn = gridButtons[r * UrbanGrid.SIZE + c];
        Building b  = controller.getBuildingAt(r, c);
        if (b == null) {
            btn.setBackground(new Color(0xECEFF1));
            btn.setText("");
            btn.setToolTipText("[" + r + "," + c + "] empty");
        } else {
            Color  color = BUILDING_COLORS.getOrDefault(b.getName(), Color.GRAY);
            String emoji = BUILDING_EMOJI.getOrDefault(b.getName(),
                String.valueOf(b.getName().charAt(0)));
            btn.setBackground(color);
            btn.setText(emoji);
            btn.setForeground(Color.WHITE);
            btn.setToolTipText("[" + r + "," + c + "] " + b.getDescription());
        }
    }

    // Logging 
    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
<<<<<<< Updated upstream

    // Font helper 
    private static Font appFont(int style, int size) {
        Font f = new Font(FONT_NAME, style, size);
        if (!f.getFamily().equalsIgnoreCase(FONT_NAME)) {
            f = new Font(Font.SANS_SERIF, style, size);
        }
        return f;
    }
=======
>>>>>>> Stashed changes
}