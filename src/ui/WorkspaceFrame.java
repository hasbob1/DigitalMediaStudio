
package ui;

import pattern.facade.*;
import pattern.observer.*;

import model.*;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;
import service.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

import java.util.List;
public class WorkspaceFrame extends JFrame implements ProjectObserver {

    private static final Color BG_DARK = new Color(22, 24, 30);
    private static final Color PANEL_DARK = new Color(32, 35, 44);
    private static final Color CARD_DARK = new Color(43, 47, 59);
    private static final Color ACCENT_PURPLE = new Color(124, 92, 255);
    private static final Color ACCENT_BLUE = new Color(56, 139, 253);
    private static final Color ACCENT_TEAL = new Color(28, 176, 146);
    private static final Color TEXT_PRIMARY = new Color(242, 244, 248);
    private static final Color TEXT_MUTED = new Color(158, 166, 184);
    private static final Color BORDER_COLOR = new Color(60, 65, 80);
    private final service.ExportService exportService = new service.ExportService();
    private final StudioEventManager eventManager = new StudioEventManager();
    private final StudioWorkflowFacade studioFacade;
    private final ProjectService projectService;
    // Review services - Member 5
    private final ReviewService reviewService;
    private final ReviewOperations reviewOperations;

    // Editing services - Main
   // Shared editing and timeline services
    private final AssetImportService assetService;
    private final CompositionService compositionService;
    private final EditService editService;
    private final DefaultTableModel tableModel;
    private final JTable projectTable;
    private final JLabel activeProjectLabel;
    private final JTextArea detailsArea;
    private final AssetImportService assetImportService;

    public WorkspaceFrame(ProjectService projectService) {

        this.projectService = projectService;
        this.assetImportService = new AssetImportService(projectService);//R
        // Initialize Review Backend
        this.reviewService = new ReviewService(projectService);

        // Proxy checks permissions before executing review operations
        this.reviewOperations = new ProjectAccessProxy(
                reviewService,
                projectService
        );

        // Initialize Editing Backend
        // Share the existing asset import service
      this.assetService = this.assetImportService;

// Initialize timeline backend
       this.compositionService = new CompositionService(
        projectService,
        assetImportService);


this.editService = new EditService(compositionService);
        this.eventManager.attach(this);
        this.studioFacade = new StudioWorkflowFacade(projectService, assetImportService, exportService, eventManager);
        applyDarkDialogTheme();

        setTitle("STUDIO PRO | Digital Media Editing & Publishing Studio");
        setSize(1080, 680);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        // -----------------------------------------
        // TOP HEADER
        // -----------------------------------------

        JPanel headerPanel = new JPanel(new BorderLayout(12, 10));
        headerPanel.setBackground(PANEL_DARK);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 3));
        brandBox.setOpaque(false);

        JLabel appTitle = new JLabel(
                "STUDIO PRO | Workspace & Projects"
        );
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appTitle.setForeground(TEXT_PRIMARY);

        JLabel appSub = new JLabel(
                "Accounts, Versions, Singleton Session, Prototype & Review Workflow"
        );
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSub.setForeground(TEXT_MUTED);

        brandBox.add(appTitle);
        brandBox.add(appSub);

        headerPanel.add(brandBox, BorderLayout.WEST);

        // Account selection
        JPanel sessionBox = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 2)
        );
        sessionBox.setOpaque(false);

        JLabel accLbl = new JLabel("Account:");
        accLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        accLbl.setForeground(TEXT_MUTED);

        JComboBox<User> userCombo = new JComboBox<>(
                projectService.getAllUsers().toArray(new User[0])
        );

        userCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userCombo.setBackground(CARD_DARK);
        userCombo.setForeground(TEXT_PRIMARY);

        userCombo.addActionListener(e -> {
        User selected = (User) userCombo.getSelectedItem();
        if (selected != null) {
            ProjectSessionManager.getInstance().setCurrentUser(selected);
            Project active = ProjectSessionManager.getInstance().getActiveProject();
            if (active != null && !canView(active)) {
                ProjectSessionManager.getInstance().setActiveProject(null);
            }
            refreshTable();
            showSelectedDetails();
            updateStatusHeader();
        }
    });

        JButton checkSingletonBtn = createStyledButton(
                "Verify Singleton",
                CARD_DARK,
                TEXT_PRIMARY
        );

        checkSingletonBtn.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(ACCENT_PURPLE, 1, true),
                        new EmptyBorder(7, 12, 7, 12)
                )
        );

        checkSingletonBtn.addActionListener(e -> {

            ProjectSessionManager s1 =
                    ProjectSessionManager.getInstance();

            ProjectSessionManager s2 =
                    ProjectSessionManager.getInstance();

            JOptionPane.showMessageDialog(
                    this,
                    "Singleton Instance Match: " + (s1 == s2) +
                            "\nActive User: " + s1.getCurrentUser() +
                            "\nOpened Project: " +
                            (s1.getActiveProject() != null
                                    ? s1.getActiveProject().getTitle()
                                    : "None"),
                    "Singleton Pattern Check",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        sessionBox.add(accLbl);
        sessionBox.add(userCombo);
        sessionBox.add(checkSingletonBtn);

        // Editing Tools Button
        JButton editBtn = createStyledButton(
                "Editing Tools",
                ACCENT_PURPLE,
                Color.WHITE
        );
        editBtn.addActionListener(e -> openEditingTools());
        sessionBox.add(editBtn);

        // Timeline & Composition - Member 3
        JButton timelineBtn = createStyledButton(
        "Timeline",
        ACCENT_TEAL,
        Color.WHITE
);

        timelineBtn.addActionListener(
        e -> openTimeline());

        sessionBox.add(timelineBtn);
         headerPanel.add(sessionBox, BorderLayout.EAST);

        activeProjectLabel = new JLabel();
        activeProjectLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        activeProjectLabel.setForeground(ACCENT_TEAL);
        activeProjectLabel.setBorder(
                new EmptyBorder(6, 0, 0, 0)
        );

        headerPanel.add(activeProjectLabel, BorderLayout.SOUTH);

        root.add(headerPanel, BorderLayout.NORTH);

        // -----------------------------------------
        // CENTER: PROJECT TABLE + INSPECTOR
        // -----------------------------------------

        String[] cols = {
                "Project ID",
                "Project Title",
                "Owner",
                "Visibility",
                "Status",
                "Versions",
                "Layers"
        };

        tableModel = new DefaultTableModel(cols, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        projectTable = new JTable(tableModel);

        projectTable.setRowHeight(34);
        projectTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );
        projectTable.setBackground(PANEL_DARK);
        projectTable.setForeground(TEXT_PRIMARY);
        projectTable.setGridColor(BORDER_COLOR);
        projectTable.setSelectionBackground(ACCENT_PURPLE);
        projectTable.setSelectionForeground(Color.WHITE);
        projectTable.setShowVerticalLines(false);
        projectTable.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = projectTable.getTableHeader();

        header.setBackground(CARD_DARK);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(new LineBorder(BORDER_COLOR, 1));

        projectTable.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        showSelectedDetails();
                    }
                });

        JScrollPane tableScroll = new JScrollPane(projectTable);
        tableScroll.getViewport().setBackground(PANEL_DARK);
        tableScroll.setBorder(
                createCardBorder("Workspace Projects")
        );

        detailsArea = new JTextArea(10, 28);

        detailsArea.setEditable(false);
        detailsArea.setFont(
                new Font("Consolas", Font.PLAIN, 13)
        );
        detailsArea.setBackground(PANEL_DARK);
        detailsArea.setForeground(TEXT_PRIMARY);
        detailsArea.setCaretColor(TEXT_PRIMARY);
        detailsArea.setBorder(
                new EmptyBorder(10, 12, 10, 12)
        );

        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.getViewport().setBackground(PANEL_DARK);
        detailsScroll.setBorder(
                createCardBorder(
                        "Project Inspector (Versions & Composition)"
                )
        );

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                tableScroll,
                detailsScroll
        );

        splitPane.setDividerLocation(690);
        splitPane.setDividerSize(8);
        splitPane.setBackground(BG_DARK);
        splitPane.setBorder(null);

        root.add(splitPane, BorderLayout.CENTER);

        // -----------------------------------------
        // BOTTOM ACTION BAR
        // -----------------------------------------

        JPanel bottomPanel = new JPanel(
                new GridLayout(2, 5, 8, 6)
        );

        bottomPanel.setBackground(PANEL_DARK);
        bottomPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_COLOR, 1, true),
                        new EmptyBorder(6, 8, 6, 8)
                )
        );

        JButton newBtn = createStyledButton(
                "+ New Project",
                ACCENT_PURPLE,
                Color.WHITE
        );
        newBtn.addActionListener(e -> handleNewProject());

        JButton templateBtn = createStyledButton(
                "+ From Template",
                ACCENT_BLUE,
                Color.WHITE
        );
        templateBtn.addActionListener(e -> handleFromTemplate());

        JButton duplicateBtn = createStyledButton(
                "Duplicate Project",
                ACCENT_TEAL,
                Color.WHITE
        );
        duplicateBtn.addActionListener(e -> handleDuplicate());

        JButton setActiveBtn = createStyledButton(
                "Open Project",
                CARD_DARK,
                TEXT_PRIMARY
        );
        setActiveBtn.addActionListener(e -> handleSetActive());

        JButton visBtn = createStyledButton(
                "Visibility",
                CARD_DARK,
                TEXT_PRIMARY
        );
        visBtn.addActionListener(e -> handleChangeVisibility());

        JButton verBtn = createStyledButton(
                "+ Save Version",
                CARD_DARK,
                TEXT_PRIMARY
        );
        verBtn.addActionListener(e -> handleAddVersion());

        // New Review Workflow button
        JButton reviewBtn = createStyledButton(
                "Review Workflow",
                ACCENT_PURPLE,
                Color.WHITE
        );

        reviewBtn.addActionListener(e -> handleReview());

        bottomPanel.add(newBtn);
        bottomPanel.add(templateBtn);
        bottomPanel.add(duplicateBtn);
        bottomPanel.add(setActiveBtn);
        bottomPanel.add(visBtn);
        bottomPanel.add(verBtn);
        //razan
        JButton importAssetBtn = createStyledButton("+ Import Asset", ACCENT_BLUE, Color.WHITE);
        importAssetBtn.addActionListener(e -> handleImportAsset());
        bottomPanel.add(importAssetBtn);
        bottomPanel.add(reviewBtn);

        JButton exportBtn = createStyledButton(
                "Export",
                ACCENT_TEAL,
                Color.WHITE
        );
        exportBtn.addActionListener(e -> handleExport());
        bottomPanel.add(exportBtn);

        JButton facadeBtn = createStyledButton(
                "Quick Social (Facade)",
                ACCENT_BLUE,
                Color.WHITE
        );
        facadeBtn.addActionListener(e -> handleQuickFacade());
        bottomPanel.add(facadeBtn);

        root.add(bottomPanel, BorderLayout.SOUTH);

        refreshTable();
        updateStatusHeader();
    }
    // -----------------------------------------
    // OPEN EDITING TOOLS
    // -----------------------------------------

    private void openEditingTools() {
        Project active = ProjectSessionManager.getInstance().getActiveProject();

        if (active == null) {
            JOptionPane.showMessageDialog(this, "Open a project first.");
            return;
        }

        JDialog dialog = new JDialog(
                this,
                "Editing Tools - " + active.getTitle(),
                true
        );

        dialog.setContentPane(
        new EditingPanel(
                active.getProjectId(),
                assetService,
                compositionService,
                editService
        )
);

        dialog.setSize(760, 460);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        refreshTable();
        showSelectedDetails();
    }
    // -----------------------------------------
// OPEN TIMELINE & COMPOSITION - MEMBER 3
// -----------------------------------------

private void openTimeline() {

    Project active =
            ProjectSessionManager.getInstance()
                    .getActiveProject();

    if (active == null) {

        JOptionPane.showMessageDialog(
                this,
                "Open a project first.");

        return;
    }

    JDialog dialog = new JDialog(
            this,
            "Timeline & Composition - "
                    + active.getTitle(),
            true
    );

    dialog.setContentPane(
            new TimelinePanel(
                    active.getProjectId(),
                    assetImportService,
                    compositionService
            )
    );

    dialog.setSize(1050, 700);

    dialog.setMinimumSize(
            new Dimension(850, 550));

    dialog.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE);

    dialog.setLocationRelativeTo(this);

    dialog.setVisible(true);

    refreshTable();

    showSelectedDetails();
}

    // -----------------------------------------
    // BUTTON STYLE
    // -----------------------------------------

    private JButton createStyledButton(
            String text,
            Color bg,
            Color fg) {
        JButton btn = new JButton(text);

        btn.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        btn.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(bg.brighter(), 1, true),
                        new EmptyBorder(8, 12, 8, 12)
                )
        );

        return btn;
    }

    // -----------------------------------------
    // CARD BORDER
    // -----------------------------------------

    private Border createCardBorder(String title) {

        TitledBorder tb = BorderFactory.createTitledBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                "  " + title + "  "
        );

        tb.setTitleColor(TEXT_MUTED);
        tb.setTitleFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        return tb;
    }

    // -----------------------------------------
    // DIALOG THEME
    // -----------------------------------------

    private void applyDarkDialogTheme() {

        UIManager.put("OptionPane.background", PANEL_DARK);
        UIManager.put("Panel.background", PANEL_DARK);
        UIManager.put(
                "OptionPane.messageForeground",
                TEXT_PRIMARY
        );
    }

    // -----------------------------------------
    // REFRESH PROJECT TABLE
    // -----------------------------------------

    private boolean canView(Project p) {
        if (p == null) {
            return false;
        }
        if (p.getVisibility() != ProjectVisibility.PRIVATE) {
            return true;
        }
        User current = ProjectSessionManager.getInstance().getCurrentUser();
        return current != null && current.getUserId().equals(p.getOwnerId());
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        for (Project p : projectService.listAllProjects()) {
            if (!canView(p)) {
                continue;
            }
            tableModel.addRow(new Object[]{
                    p.getProjectId(),
                    p.getTitle(),
                    p.getOwnerId(),
                    p.getVisibility(),
                    p.getStatus(),
                    p.getVersions().size(),
                    p.getCompositionStructure().size()
            });
        }

        if (tableModel.getRowCount() > 0 &&
                projectTable.getSelectedRow() == -1) {
            projectTable.setRowSelectionInterval(0, 0);
        } else if (tableModel.getRowCount() == 0) {
            detailsArea.setText("No visible projects for the current account.");
        }
    }

    // -----------------------------------------
    // UPDATE SESSION HEADER
    // -----------------------------------------

    private void updateStatusHeader() {

        Project active =
                ProjectSessionManager.getInstance()
                        .getActiveProject();

        User user =
                ProjectSessionManager.getInstance()
                        .getCurrentUser();

        String uName =
                (user != null) ? user.getName() : "Guest";

        String pName =
                (active != null)
                        ? active.getTitle() + " [" +
                          active.getProjectId() + "]"
                        : "None";

        activeProjectLabel.setText(
                "ACTIVE SESSION -> User: " + uName +
                        " | Opened Project: " + pName
        );
    }

    // -----------------------------------------
    // GET SELECTED PROJECT
    // -----------------------------------------

    private Project getSelectedProject() {

        int row = projectTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a project from the table first."
            );

            return null;
        }

        int modelRow = projectTable.convertRowIndexToModel(row);

        String id = (String) tableModel.getValueAt(modelRow, 0);

        return projectService.getProject(id);
    }

    // -----------------------------------------
    // SHOW SELECTED PROJECT DETAILS
    // -----------------------------------------

    private void showSelectedDetails() {

        int row = projectTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        int modelRow = projectTable.convertRowIndexToModel(row);

        String id = (String) tableModel.getValueAt(modelRow, 0);

        Project p = projectService.getProject(id);

        if (p == null) {
            return;
        }

        StringBuilder sb = new StringBuilder();

        sb.append("PROJECT DETAILS\n");
        sb.append("===============================\n");

        sb.append("Title      : ")
                .append(p.getTitle()).append("\n");

        sb.append("ID         : ")
                .append(p.getProjectId()).append("\n");

        sb.append("Owner      : ")
                .append(p.getOwnerId()).append("\n");

        sb.append("Visibility : ")
                .append(p.getVisibility()).append("\n");

        sb.append("Status     : ")
                .append(p.getStatus()).append("\n\n");

        sb.append("VERSION HISTORY\n");
        sb.append("-------------------------------\n");

        for (ProjectVersion v : p.getVersions()) {

            sb.append(" * ")
                    .append(v.getVersionLabel())
                    .append(" [")
                    .append(v.getVersionId())
                    .append("]\n   ")
                    .append(v.getNotes())
                    .append("\n");
        }

        sb.append("\nCOMPOSITION LAYERS\n");
        sb.append("-------------------------------\n");

        if (p.getCompositionStructure().isEmpty()) {

            sb.append(" (No layers added yet)\n");

        } else {

            for (String layer : p.getCompositionStructure()) {

                sb.append(" > ")
                        .append(layer)
                        .append("\n");
            }
        }
        //razan
        sb.append("\nIMPORTED ASSETS\n");
        sb.append("-------------------------------\n");
        List<Asset> assets = assetImportService.listAssets(p.getProjectId());
        if (assets.isEmpty()) {
            sb.append(" (No assets imported yet)\n");
        } else {
            for (Asset a : assets) {
                sb.append(" [").append(a.getType()).append("] ").append(a.getName())
                        .append(" (").append(a.getId()).append(")\n")
                        .append("   Meta   : ").append(a.getMetadataSummary()).append("\n")
                        .append("   Preview: ").append(a.getPreviewInfo()).append("\n");
            }
        }

        detailsArea.setText(sb.toString());
    }

    // -----------------------------------------
    // NEW PROJECT
    // -----------------------------------------

    private void handleNewProject() {

        String title = JOptionPane.showInputDialog(
                this,
                "Enter New Project Title:"
        );

        if (title != null && !title.isBlank()) {

            ProjectVisibility vis =
                    (ProjectVisibility) JOptionPane.showInputDialog(
                            this,
                            "Select Visibility:",
                            "Project Visibility",
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            ProjectVisibility.values(),
                            ProjectVisibility.TEAM
                    );

            if (vis != null) {

                Project created =
                        projectService.createProject(
                                title.trim(),
                                vis
                        );

                ProjectSessionManager.getInstance()
                        .setActiveProject(created);

                refreshTable();
                updateStatusHeader();
            }
        }
    }

    // -----------------------------------------
    // CREATE PROJECT FROM TEMPLATE
    // -----------------------------------------

    private void handleFromTemplate() {

        String[] templates = {"BLANK", "SOCIAL"};

        String chosen = (String) JOptionPane.showInputDialog(
                this,
                "Choose Prototype Template:",
                "Project Template Registry",
                JOptionPane.QUESTION_MESSAGE,
                null,
                templates,
                templates[1]
        );

        if (chosen != null) {

            String title = JOptionPane.showInputDialog(
                    this,
                    "Custom Project Title (optional):"
            );

            Project cloned =
                    projectService.createFromTemplate(
                            chosen,
                            title
                    );

            ProjectSessionManager.getInstance()
                    .setActiveProject(cloned);

            refreshTable();
            updateStatusHeader();
        }
    }

    // -----------------------------------------
    // DUPLICATE PROJECT
    // -----------------------------------------

    private void handleDuplicate() {

        Project selected = getSelectedProject();

        if (selected != null) {

            Project copy =
                    projectService.duplicateProject(
                            selected.getProjectId()
                    );

            copy.getCompositionStructure()
                    .add("Cloned Extra Layer (Independent)");

            refreshTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Cloned via Prototype Pattern!\n" +
                            "Original ID: " + selected.getProjectId() +
                            "\nNew Copy ID: " + copy.getProjectId()
            );
        }
    }

    // -----------------------------------------
    // OPEN PROJECT
    // -----------------------------------------

    private void handleSetActive() {
        Project selected = getSelectedProject();
        if (selected != null) {
            if (!canView(selected)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Access Denied: This project is PRIVATE to owner " + selected.getOwnerId() + ".",
                        "Private Project",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            ProjectSessionManager.getInstance().setActiveProject(selected);
            updateStatusHeader();
        }
    }

    // -----------------------------------------
    // CHANGE PROJECT VISIBILITY
    // -----------------------------------------

    private void handleChangeVisibility() {
        Project selected = getSelectedProject();
        if (selected != null) {
            User current = ProjectSessionManager.getInstance().getCurrentUser();
            if (current == null || !current.getUserId().equals(selected.getOwnerId())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Only the owner (" + selected.getOwnerId() + ") can change this project's visibility.",
                        "Permission Denied",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            ProjectVisibility vis =
                    (ProjectVisibility) JOptionPane.showInputDialog(
                            this,
                            "Select New Visibility:",
                            "Change Visibility",
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            ProjectVisibility.values(),
                            selected.getVisibility()
                    );
            if (vis != null) {
                selected.setVisibility(vis);
                refreshTable();
                showSelectedDetails();
            }
        }
    }

    // -----------------------------------------
    // ADD PROJECT VERSION
    // -----------------------------------------

    private void handleAddVersion() {

        Project selected = getSelectedProject();

        if (selected != null) {

            int nextNum = selected.getVersions().size() + 1;

            String notes = JOptionPane.showInputDialog(
                    this,
                    "Version Notes for v" + nextNum + ".0:"
            );

            if (notes != null && !notes.isBlank()) {

                projectService.addNewVersion(
                        selected.getProjectId(),
                        "v" + nextNum + ".0",
                        notes.trim()
                );

                refreshTable();
                showSelectedDetails();
            }
        }
    }
    //razan
    private void handleImportAsset() {
        Project target = getSelectedProject();
        if (target == null) {
            target = ProjectSessionManager.getInstance().getActiveProject();
        }
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Please select or open a project first.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import Asset into: " + target.getTitle());
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            try {
                Asset imported = assetImportService.importAsset(
                        target.getProjectId(),
                        chooser.getSelectedFile().getAbsolutePath()
                );
                showSelectedDetails();
                JOptionPane.showMessageDialog(this,
                        "Imported [" + imported.getType() + "] -> " + imported.getName() +
                                "\nMetadata: " + imported.getMetadataSummary(),
                        "Asset Imported", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Import failed: " + ex.getMessage(),
                        "Import Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    // -----------------------------------------
    // OPEN REVIEW PANEL
    // -----------------------------------------

    private void handleReview() {

        Project selected = getSelectedProject();

        if (selected == null) {
            return;
        }

        ReviewPanel reviewPanel = new ReviewPanel(
                this,
                selected,
                reviewOperations,
                reviewService,
                () -> {
                    refreshTable();
                    showSelectedDetails();
                }
        );

        reviewPanel.setVisible(true);

        // Refresh after closing Review Panel
        refreshTable();
        showSelectedDetails();
    }

    // -----------------------------------------
    // OPEN EXPORT PANEL
    // -----------------------------------------

    private void handleExport() {

        Project selected = getSelectedProject();

        if (selected == null) {
            return;
        }

        ExportPanel exportPanel = new ExportPanel(
                this,
                selected,
                exportService,
                () -> {
                    refreshTable();
                    showSelectedDetails();
                }
        );

        exportPanel.setVisible(true);

        refreshTable();
        showSelectedDetails();
        eventManager.notifyObservers("EXPORT_UPDATED", selected, "Export panel closed for " + selected.getTitle());
    }

    // -----------------------------------------
    // FACADE + OBSERVER BONUS WORKFLOW
    // -----------------------------------------

    private void handleQuickFacade() {
        Project selected = getSelectedProject();
        if (selected == null) {
            return;
        }
        try {
            String result = studioFacade.quickPackageForSocial(selected);
            JOptionPane.showMessageDialog(
                    this,
                    "Facade Workflow Executed & Observers Notified!\n\n" + result,
                    "Facade + Observer Bonus",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onProjectEvent(String eventType, Project project, String message) {
        refreshTable();
        updateStatusHeader();
        showSelectedDetails();
        detailsArea.append("\n[OBSERVER EVENT: " + eventType + "]\n -> " + message + "\n");
    }
}
