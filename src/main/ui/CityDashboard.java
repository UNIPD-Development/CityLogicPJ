package ui;

import model.buildings.Building;
import model.city.CityState;
import model.grid.UrbanGrid;
import observer.CityObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/*
 The dashboard registers itself as a CityObserver via the controller so it is updated automatically after every tick
  (It never calls tick() directly) all actions go through -> CityController
 */
public class CityDashboard extends JFrame implements CityObserver {

    // Colour map for building types on the grid 
    private static final java.util.Map<String, Color> BUILDING_COLORS = java.util.Map.of(
        "Residential", new Color(0x4CAF50),
        "Industrial",  new Color(0xFF5722),
        "Commercial",  new Color(0x2196F3),
        "PowerPlant",  new Color(0xFFC107),
        "Park",        new Color(0x8BC34A),
        "Road",        new Color(0x9E9E9E)
    );

    private static final int CELL_SIZE = 28;

    // UI components
    private JLabel    lblBudget, lblPop, lblPollution, lblHappiness, lblTick, lblPolicy, lblHealth, lblEnergy, lblDisaster;
    private JPanel    gridPanel;
    private JTextArea logArea;
    private JButton[] gridButtons;
    private JComboBox<String> buildingSelector;

    private final CityController controller;
    private String selectedType = "residential";

    // Constructor 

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
        setSize(900, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(4, 4));

        add(buildStatsPanel(),   BorderLayout.NORTH);
        add(buildCenterPanel(),  BorderLayout.CENTER);
        add(buildLogPanel(),     BorderLayout.SOUTH);
    }

    // Stats bar at top
    private JPanel buildStatsPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        p.setBackground(new Color(0x263238));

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
        return p;
    }

    private JLabel statLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return l;
    }

    // Center: grid + controls
    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(4, 4));
        center.setBorder(new EmptyBorder(4, 4, 4, 4));
        center.add(buildGridPanel(),   BorderLayout.CENTER);
        center.add(buildControlPanel(), BorderLayout.EAST);
        return center;
    }

    // 20x20 clickable grid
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
                btn.setMargin(new Insets(0,0,0,0));
                btn.setFont(new Font("Arial", Font.BOLD, 8));
                btn.setToolTipText("[" + r + "," + c + "]");
                btn.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            handleRemove(row, col);
                        } else {
                            handlePlace(row, col);
                        }
                    }
                });
                gridButtons[r * UrbanGrid.SIZE + c] = btn;
                gridPanel.add(btn);
            }
        }
        JScrollPane scroll = new JScrollPane(gridPanel);
        JPanel wrap = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Urban Grid — Left click: place  |  Right click: remove", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.ITALIC, 11));
        wrap.add(title, BorderLayout.NORTH);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    // Control panel on the right
    private JPanel buildControlPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(4, 8, 4, 8));
        p.setPreferredSize(new Dimension(180, 0));

        p.add(sectionLabel("Building Type"));
        buildingSelector = new JComboBox<>(new String[]{
            "residential", "industrial", "commercial", "powerplant", "park", "road"
        });
        buildingSelector.setMaximumSize(new Dimension(160, 28));
        buildingSelector.addActionListener(e ->
            selectedType = (String) buildingSelector.getSelectedItem());
        p.add(buildingSelector);
        p.add(Box.createVerticalStrut(12));

        p.add(sectionLabel("Simulation"));
        p.add(actionButton("⏭ Next Tick",   () -> controller.nextTick()));
        p.add(Box.createVerticalStrut(12));

        p.add(sectionLabel("City Policy"));
        p.add(actionButton("🌿 Green Policy",       () -> controller.activateGreenPolicy()));
        p.add(actionButton("🏭 Industrial Policy",   () -> controller.activateIndustrialPolicy()));
        p.add(Box.createVerticalStrut(12));

        p.add(sectionLabel("Persistence"));
        p.add(actionButton("💾 Save City",   () -> controller.saveCity(this)));
        p.add(actionButton("📂 Load City",   () -> {
            controller.loadCity(this);
            refreshGrid();
        }));

        p.add(Box.createVerticalGlue());
        return p;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton actionButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(160, 30));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // Log area at bottom
    private JPanel buildLogPanel() {
        logArea = new JTextArea(5, 0);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBackground(new Color(0x1E1E1E));
        logArea.setForeground(new Color(0xA8FF60));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(0, 110));
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel("Simulation Log"), BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // Grid event handlers 

    private void handlePlace(int row, int col) {
        String err = controller.placeBuilding(selectedType, row, col);
        if (err != null) {
            log("Cannot place: " + err);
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

    @Override
    public void onCityUpdate(CityState state) {
        SwingUtilities.invokeLater(() -> {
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
            Color color = BUILDING_COLORS.getOrDefault(b.getName(), Color.GRAY);
            btn.setBackground(color);
            btn.setText(String.valueOf(b.getName().charAt(0)));
            btn.setForeground(Color.WHITE);
            btn.setToolTipText("[" + r + "," + c + "] " + b.getDescription());
        }
    }

    // Logging 

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
}
