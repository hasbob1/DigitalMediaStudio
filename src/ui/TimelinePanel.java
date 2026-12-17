package ui;

import model.Asset;
import model.Clip;
import model.Composition;
import model.Scene;
import model.Track;
import model.Layer;

import service.AssetImportService;
import service.CompositionService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.tree.*;

import java.awt.*;

public class TimelinePanel extends JPanel {

    // =========================================
    // 1. THEME COLORS
    // =========================================

    private static final Color BG_DARK =
            new Color(22, 24, 30);

    private static final Color PANEL_DARK =
            new Color(32, 35, 44);

    private static final Color CARD_DARK =
            new Color(43, 47, 59);

    private static final Color ACCENT_PURPLE =
            new Color(124, 92, 255);

    private static final Color ACCENT_TEAL =
            new Color(28, 176, 146);

    private static final Color TEXT_PRIMARY =
            new Color(242, 244, 248);

    private static final Color TEXT_MUTED =
            new Color(158, 166, 184);

    private static final Color BORDER_COLOR =
            new Color(60, 65, 80);

    // =========================================
    // 2. SHARED SERVICES
    // =========================================

    private final String projectId;

    private final AssetImportService assetService;

    private final CompositionService compositionService;

    // =========================================
    // 3. GUI COMPONENTS
    // =========================================

    private final DefaultMutableTreeNode rootNode =
            new DefaultMutableTreeNode("Composition");

    private final DefaultTreeModel treeModel =
            new DefaultTreeModel(rootNode);

    private final JTree compositionTree =
            new JTree(treeModel);

    private final JTextArea inspectorArea =
            new JTextArea();

    private final JLabel statusLabel =
            new JLabel("Ready");

    // =========================================
    // 4. CONSTRUCTOR
    // =========================================

    public TimelinePanel(
            String projectId,
            AssetImportService assetService,
            CompositionService compositionService) {

        this.projectId = projectId;
        this.assetService = assetService;
        this.compositionService = compositionService;

        setLayout(new BorderLayout(12, 12));

        setBackground(BG_DARK);

        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(createHeader(), BorderLayout.NORTH);

        add(createMainContent(), BorderLayout.CENTER);

        add(createStatusBar(), BorderLayout.SOUTH);

        refreshTree();
    }

    // =========================================
    // 5. HEADER
    // =========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout(10, 10));

        header.setBackground(PANEL_DARK);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                BORDER_COLOR, 1, true),
                        new EmptyBorder(12, 14, 12, 14)
                )
        );

        JPanel titles = new JPanel(
                new GridLayout(2, 1, 0, 4));

        titles.setOpaque(false);

        JLabel title = new JLabel(
                "STUDIO PRO | Timeline & Composition");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel(
                "Scenes, tracks, layers and Bridge rendering");

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        subtitle.setForeground(TEXT_MUTED);

        titles.add(title);
        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);

        JButton refreshButton = createButton(
                "Refresh", ACCENT_PURPLE);

        refreshButton.addActionListener(
                e -> refreshTree());

        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    // =========================================
    // 6. MAIN CONTENT
    // =========================================

    private JSplitPane createMainContent() {

        compositionTree.setBackground(PANEL_DARK);

        compositionTree.setForeground(TEXT_PRIMARY);

        compositionTree.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));

        compositionTree.setRowHeight(28);

        compositionTree.setRootVisible(true);

        compositionTree.setShowsRootHandles(true);

        compositionTree.getSelectionModel()
                .setSelectionMode(
                        TreeSelectionModel
                                .SINGLE_TREE_SELECTION);

        // Customize tree colors

        DefaultTreeCellRenderer renderer =
                new DefaultTreeCellRenderer();

        renderer.setBackgroundNonSelectionColor(
                PANEL_DARK);

        renderer.setBackgroundSelectionColor(
                ACCENT_PURPLE);

        renderer.setTextNonSelectionColor(
                TEXT_PRIMARY);

        renderer.setTextSelectionColor(Color.WHITE);

        renderer.setBorderSelectionColor(
                ACCENT_PURPLE);

        compositionTree.setCellRenderer(renderer);

        compositionTree.addTreeSelectionListener(
                e -> showSelectedDetails());

        JScrollPane treeScroll =
                new JScrollPane(compositionTree);

        treeScroll.setBorder(
                createCardBorder("Composition Tree"));

        treeScroll.getViewport()
                .setBackground(PANEL_DARK);

        // Inspector

        inspectorArea.setEditable(false);

        inspectorArea.setBackground(PANEL_DARK);

        inspectorArea.setForeground(TEXT_PRIMARY);

        inspectorArea.setFont(
                new Font("Consolas", Font.PLAIN, 13));

        inspectorArea.setBorder(
                new EmptyBorder(10, 12, 10, 12));

        inspectorArea.setLineWrap(true);

        inspectorArea.setWrapStyleWord(true);

        JScrollPane inspectorScroll =
                new JScrollPane(inspectorArea);

        inspectorScroll.setBorder(
                createCardBorder("Inspector"));

        inspectorScroll.getViewport()
                .setBackground(PANEL_DARK);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                treeScroll,
                inspectorScroll);

        splitPane.setResizeWeight(0.45);

        splitPane.setDividerLocation(420);

        splitPane.setDividerSize(8);

        splitPane.setBackground(BG_DARK);

        splitPane.setBorder(null);

        return splitPane;
    }

    // =========================================
    // 7. STATUS BAR
    // =========================================

    private JPanel createStatusBar() {

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setBackground(PANEL_DARK);

        panel.setBorder(
                new EmptyBorder(8, 12, 8, 12));

        statusLabel.setForeground(ACCENT_TEAL);

        statusLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(statusLabel, BorderLayout.WEST);

        return panel;
    }

    // =========================================
    // 8. REFRESH COMPOSITION TREE
    // =========================================

    private void refreshTree() {

        Composition composition =
                compositionService.getComposition(
                        projectId);

        rootNode.removeAllChildren();

        rootNode.setUserObject(
                new NodeData(
                        "Composition",
                        composition));

        int sceneCount = 0;
        int trackCount = 0;
        int layerCount = 0;
        int clipCount = 0;

        for (Scene scene : composition.getScenes()) {

            sceneCount++;

            DefaultMutableTreeNode sceneNode =
                    createNode(
                            "Scene: " + scene.getName(),
                            scene);

            rootNode.add(sceneNode);

            for (Track track : scene.getTracks()) {

                trackCount++;

                DefaultMutableTreeNode trackNode =
                        createNode(
                                "Track: " + track.getName(),
                                track);

                sceneNode.add(trackNode);

                for (Layer layer : track.getLayers()) {

                    layerCount++;

                    String state = layer.isEnabled()
                            ? "[ON] "
                            : "[OFF] ";

                    DefaultMutableTreeNode layerNode =
                            createNode(
                                    state + layer.getName(),
                                    layer);

                    trackNode.add(layerNode);

                    for (Clip clip : layer.getClips()) {

                        clipCount++;

                        Asset asset = assetService.getAsset(
                                clip.getAssetId());

                        String assetName = asset != null
                                ? asset.getName()
                                : clip.getAssetId();

                        String label =
                                "[" + clip.getType() + "] "
                                + assetName
                                + " ("
                                + clip.getStartTime()
                                + "s - "
                                + clip.getEndTime()
                                + "s)";

                        DefaultMutableTreeNode clipNode =
                                createNode(label, clip);

                        layerNode.add(clipNode);
                    }
                }
            }
        }

        treeModel.reload();

        // Expand the complete hierarchy

        for (int i = 0;
             i < compositionTree.getRowCount();
             i++) {

            compositionTree.expandRow(i);
        }

        compositionTree.setSelectionRow(0);

        showSelectedDetails();

        statusLabel.setText(
                "Scenes: " + sceneCount
                + " | Tracks: " + trackCount
                + " | Layers: " + layerCount
                + " | Clips: " + clipCount);
    }

    // =========================================
    // 9. CREATE TREE NODE
    // =========================================

    private DefaultMutableTreeNode createNode(
            String label,
            Object value) {

        return new DefaultMutableTreeNode(
                new NodeData(label, value));
    }

    // =========================================
    // 10. GET SELECTED DOMAIN OBJECT
    // =========================================

    private Object getSelectedObject() {

        DefaultMutableTreeNode selected =
                (DefaultMutableTreeNode)
                        compositionTree
                                .getLastSelectedPathComponent();

        if (selected == null) {

            return null;
        }

        Object userObject = selected.getUserObject();

        if (userObject instanceof NodeData data) {

            return data.value;
        }

        return null;
    }

    // =========================================
    // 11. SHOW SELECTED DETAILS
    // =========================================

    private void showSelectedDetails() {

        Object selected = getSelectedObject();

        if (selected == null) {

            inspectorArea.setText(
                    "Select an item from the composition tree.");

            return;
        }

        StringBuilder sb = new StringBuilder();

        if (selected instanceof Composition composition) {

            sb.append("COMPOSITION\n");
            sb.append("============================\n\n");

            sb.append("Composition ID: ")
                    .append(composition.getId())
                    .append("\n\n");

            sb.append("Project ID: ")
                    .append(composition.getProjectId())
                    .append("\n\n");

            sb.append("Scenes: ")
                    .append(composition.getScenes().size())
                    .append("\n");

            sb.append("Total clips: ")
                    .append(compositionService
                            .listClips(projectId).size())
                    .append("\n");

            if (composition.getScenes().isEmpty()) {

                sb.append("\nNo scenes added yet.");
            }

        } else if (selected instanceof Scene scene) {

            sb.append("SCENE\n");
            sb.append("============================\n\n");

            sb.append("Name: ")
                    .append(scene.getName())
                    .append("\n\n");

            sb.append("ID: ")
                    .append(scene.getId())
                    .append("\n\n");

            sb.append("Tracks: ")
                    .append(scene.getTracks().size());

        } else if (selected instanceof Track track) {

            sb.append("TRACK\n");
            sb.append("============================\n\n");

            sb.append("Name: ")
                    .append(track.getName())
                    .append("\n\n");

            sb.append("ID: ")
                    .append(track.getId())
                    .append("\n\n");

            sb.append("Layers: ")
                    .append(track.getLayers().size());

        } else if (selected instanceof Layer layer) {

            sb.append("LAYER\n");
            sb.append("============================\n\n");

            sb.append("Name: ")
                    .append(layer.getName())
                    .append("\n\n");

            sb.append("ID: ")
                    .append(layer.getId())
                    .append("\n\n");

            sb.append("Enabled: ")
                    .append(layer.isEnabled())
                    .append("\n\n");

            sb.append("Clips: ")
                    .append(layer.getClips().size());

        } else if (selected instanceof Clip clip) {

            Asset asset = assetService.getAsset(
                    clip.getAssetId());

            sb.append("TIMELINE CLIP\n");
            sb.append("============================\n\n");

            sb.append("Clip ID: ")
                    .append(clip.getId())
                    .append("\n\n");

            sb.append("Asset ID: ")
                    .append(clip.getAssetId())
                    .append("\n\n");

            sb.append("Asset name: ")
                    .append(asset != null
                            ? asset.getName()
                            : "Unknown")
                    .append("\n\n");

            sb.append("Media type: ")
                    .append(clip.getType())
                    .append("\n");

            sb.append("Start time: ")
                    .append(clip.getStartTime())
                    .append("s\n");

            sb.append("End time: ")
                    .append(clip.getEndTime())
                    .append("s\n");

            sb.append("Duration: ")
                    .append(clip.getDuration())
                    .append("s\n");

            sb.append("Source offset: ")
                    .append(clip.getSourceOffset())
                    .append("s\n\n");

            sb.append("Clip implementation: ")
                    .append(clip.getClass()
                            .getSimpleName())
                    .append("\n");

            sb.append("Renderer: ")
                    .append(clip.getRenderer()
                            .getClass()
                            .getSimpleName());
        }

        inspectorArea.setText(sb.toString());

        inspectorArea.setCaretPosition(0);
    }

    // =========================================
    // 12. BUTTON STYLING
    // =========================================

    private JButton createButton(
            String text,
            Color background) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        button.setBackground(background);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setOpaque(true);

        button.setContentAreaFilled(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                background.brighter(),
                                1, true),
                        new EmptyBorder(8, 12, 8, 12)
                )
        );

        return button;
    }

    // =========================================
    // 13. CARD BORDER
    // =========================================

    private Border createCardBorder(String title) {

        TitledBorder border =
                BorderFactory.createTitledBorder(
                        new LineBorder(
                                BORDER_COLOR, 1, true),
                        "  " + title + "  ");

        border.setTitleColor(TEXT_MUTED);

        border.setTitleFont(
                new Font("Segoe UI", Font.BOLD, 12));

        return border;
    }

    // =========================================
    // 14. TREE NODE DATA
    // =========================================

    private static class NodeData {

        private final String label;

        private final Object value;

        private NodeData(
                String label,
                Object value) {

            this.label = label;
            this.value = value;
        }

        @Override
        public String toString() {

            return label;
        }
    }
}
