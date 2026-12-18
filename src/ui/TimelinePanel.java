package ui;

import model.Asset;
import model.Clip;
import model.Composition;
import model.Scene;
import model.Track;
import model.Layer;

import service.AssetImportService;
import service.CompositionService;

import pattern.bridge.Renderer;
import pattern.bridge.MockRenderer;
import pattern.bridge.PreviewRenderer;

import java.util.List;
import java.util.Objects;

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

    private static final Color ACCENT_RED =
        new Color(180, 65, 80);     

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

    private final TimelineCanvas timelineCanvas;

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

        this.timelineCanvas = new TimelineCanvas(
        projectId,
        assetService,
        compositionService);

        setLayout(new BorderLayout(12, 12));

        setBackground(BG_DARK);

        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topSection = new JPanel(
        new BorderLayout(0, 10));

        topSection.setOpaque(false);

        topSection.add(
        createHeader(),
        BorderLayout.NORTH);

        JPanel toolbars = new JPanel(
        new GridLayout(3, 1, 0, 4));

toolbars.setOpaque(false);

toolbars.add(createToolbar());

toolbars.add(createTimingToolbar());

toolbars.add(createRenderingToolbar());

topSection.add(
        toolbars,
        BorderLayout.SOUTH);

        add(topSection, BorderLayout.NORTH);

        add(createTimelineContent(), BorderLayout.CENTER);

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
        e -> refreshAndSelect(getSelectedObject()));
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    // =========================================
    // 6. MAIN CONTENT
    // =========================================

// =========================================
// COMPOSITION TOOLBAR
// =========================================

private JPanel createToolbar() {

    JPanel toolbar = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8));

    toolbar.setBackground(PANEL_DARK);

    toolbar.setBorder(
            new LineBorder(BORDER_COLOR, 1, true));

    JButton addSceneButton = createButton(
            "+ Scene", ACCENT_PURPLE);

    JButton addTrackButton = createButton(
            "+ Track", ACCENT_PURPLE);

    JButton addLayerButton = createButton(
            "+ Layer", ACCENT_PURPLE);

    JButton addClipButton = createButton(
            "+ Clip", ACCENT_TEAL);

    JButton removeButton = createButton(
            "Remove Selected", ACCENT_RED);

    addSceneButton.addActionListener(
            e -> handleAddScene());

    addTrackButton.addActionListener(
            e -> handleAddTrack());

    addLayerButton.addActionListener(
            e -> handleAddLayer());

    addClipButton.addActionListener(
            e -> handleAddClip());

    removeButton.addActionListener(
            e -> handleRemoveSelected());

    toolbar.add(addSceneButton);
    toolbar.add(addTrackButton);
    toolbar.add(addLayerButton);
    toolbar.add(addClipButton);
    toolbar.add(removeButton);

    return toolbar;
}
private JPanel createTimingToolbar() {

    JPanel toolbar = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8));

    toolbar.setBackground(PANEL_DARK);

    toolbar.setBorder(
            new LineBorder(BORDER_COLOR, 1, true));

    JButton moveButton = createButton(
            "Move Clip", ACCENT_TEAL);

    JButton trimButton = createButton(
            "Trim Clip", ACCENT_TEAL);

    JButton layerUpButton = createButton(
            "Layer Up", ACCENT_PURPLE);

    JButton layerDownButton = createButton(
            "Layer Down", ACCENT_PURPLE);

    JButton toggleLayerButton = createButton(
            "Toggle Layer", ACCENT_PURPLE);

    moveButton.addActionListener(
            e -> handleMoveClip());

    trimButton.addActionListener(
            e -> handleTrimClip());

    layerUpButton.addActionListener(
            e -> handleReorderLayer(-1));

    layerDownButton.addActionListener(
            e -> handleReorderLayer(1));

    toggleLayerButton.addActionListener(
            e -> handleToggleLayer());

    toolbar.add(moveButton);
    toolbar.add(trimButton);
    toolbar.add(layerUpButton);
    toolbar.add(layerDownButton);
    toolbar.add(toggleLayerButton);

    return toolbar;
}
private JPanel createRenderingToolbar() {

    JPanel toolbar = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8));

    toolbar.setBackground(PANEL_DARK);

    toolbar.setBorder(
            new LineBorder(BORDER_COLOR, 1, true));

    JButton mockButton = createButton(
            "Use Mock Renderer", ACCENT_PURPLE);

    JButton previewButton = createButton(
            "Use Preview Renderer", ACCENT_PURPLE);

    JButton renderClipButton = createButton(
            "Render Clip", ACCENT_TEAL);

    JButton renderCompositionButton = createButton(
            "Render Composition", ACCENT_TEAL);

    mockButton.addActionListener(
            e -> handleSetRenderer(
                    new MockRenderer()));

    previewButton.addActionListener(
            e -> handleSetRenderer(
                    new PreviewRenderer()));

    renderClipButton.addActionListener(
            e -> handleRenderClip());

    renderCompositionButton.addActionListener(
            e -> handleRenderComposition());

    toolbar.add(mockButton);
    toolbar.add(previewButton);
    toolbar.add(renderClipButton);
    toolbar.add(renderCompositionButton);

    return toolbar;
}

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

         treeScroll.setBackground(PANEL_DARK);
        treeScroll.setViewportBorder(null);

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

inspectorScroll.setBackground(PANEL_DARK);
inspectorScroll.setViewportBorder(null);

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

if (splitPane.getUI()
        instanceof javax.swing.plaf.basic.BasicSplitPaneUI ui) {

    ui.getDivider().setBackground(BG_DARK);
    ui.getDivider().setBorder(null);
}

return splitPane;
    }

    private JSplitPane createTimelineContent() {

    JScrollPane timelineScroll =
            new JScrollPane(timelineCanvas);

    timelineScroll.setBorder(
            createCardBorder("Graphical Timeline"));

    timelineScroll.getViewport()
            .setBackground(BG_DARK);

    JSplitPane content = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            createMainContent(),
            timelineScroll);

    content.setResizeWeight(0.65);

    content.setDividerLocation(300);

    content.setDividerSize(8);

    content.setBackground(BG_DARK);

    content.setBorder(null);

    return content;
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

                timelineCanvas.refreshTimeline();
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

    private Object getSelectedParentObject() {

    DefaultMutableTreeNode selected =
            (DefaultMutableTreeNode)
                    compositionTree
                            .getLastSelectedPathComponent();

    if (selected == null) {
        return null;
    }

    if (!(selected.getParent()
            instanceof DefaultMutableTreeNode parent)) {

        return null;
    }

    if (parent.getUserObject()
            instanceof NodeData data) {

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

    private void handleAddScene() {

    String name = JOptionPane.showInputDialog(
            this,
            "Enter scene name:",
            "New Scene");

    if (name == null) {
        return;
    }

    try {

        Scene scene = compositionService.addScene(
                projectId,
                name);

        refreshAndSelect(scene);

        statusLabel.setText(
                "Scene added: " + scene.getName());

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

    private void handleAddTrack() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Scene scene)) {

        showError("Select a scene first.");

        return;
    }

    String name = JOptionPane.showInputDialog(
            this,
            "Enter track name:",
            "New Track");

    if (name == null) {
        return;
    }

    try {

        Track track = compositionService.addTrack(
                projectId,
                scene.getId(),
                name);

        refreshAndSelect(track);

        statusLabel.setText(
                "Track added: " + track.getName());

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void handleAddClip() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Layer layer)) {

        showError("Select a layer first.");

        return;
    }

    List<Asset> assets =
            assetService.listAssets(projectId);

    if (assets.isEmpty()) {

        showError(
                "No imported assets found.\n"
                + "Import an asset through the workspace first.");

        return;
    }

    JComboBox<AssetOption> assetCombo =
            new JComboBox<>();

    for (Asset asset : assets) {

        assetCombo.addItem(
                new AssetOption(asset));
    }

    // Suggest a start time after the last clip.

    double suggestedStart = 0;

    for (Clip clip : layer.getClips()) {

        suggestedStart = Math.max(
                suggestedStart,
                clip.getEndTime());
    }

    JTextField startField = new JTextField(
            String.valueOf(suggestedStart));

    JTextField durationField =
            new JTextField("5.0");

    JPanel form = new JPanel(
            new GridLayout(0, 1, 6, 6));

    form.add(new JLabel("Imported asset:"));
    form.add(assetCombo);

    form.add(new JLabel("Start time (seconds):"));
    form.add(startField);

    form.add(new JLabel("Duration (seconds):"));
    form.add(durationField);

    int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add Timeline Clip",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    AssetOption option =
            (AssetOption) assetCombo.getSelectedItem();

    if (option == null) {

        showError("Select an asset.");

        return;
    }

    try {

        double startTime = Double.parseDouble(
                startField.getText().trim());

        double duration = Double.parseDouble(
                durationField.getText().trim());

        Clip clip = compositionService.addClip(
                projectId,
                layer.getId(),
                option.asset.getId(),
                startTime,
                duration);

        refreshAndSelect(clip);

        statusLabel.setText(
                "Clip added: " + option.asset.getName());

    } catch (NumberFormatException e) {

        showError("Enter valid numeric timing values.");

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}


private void handleAddLayer() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Track track)) {

        showError("Select a track first.");

        return;
    }

    String name = JOptionPane.showInputDialog(
            this,
            "Enter layer name:",
            "New Layer");

    if (name == null) {
        return;
    }

    try {

        Layer layer = compositionService.addLayer(
                projectId,
                track.getId(),
                name);

        refreshAndSelect(layer);

        statusLabel.setText(
                "Layer added: " + layer.getName());

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}
private void handleRemoveSelected() {

    Object selected = getSelectedObject();

    Object parent = getSelectedParentObject();

    if (selected == null
            || selected instanceof Composition) {

        showError(
                "Select a scene, track, layer or clip to remove.");

        return;
    }

    String itemName;

    if (selected instanceof Scene scene) {

        itemName = "scene: " + scene.getName();

    } else if (selected instanceof Track track) {

        itemName = "track: " + track.getName();

    } else if (selected instanceof Layer layer) {

        itemName = "layer: " + layer.getName();

    } else if (selected instanceof Clip clip) {

        Asset asset = assetService.getAsset(
                clip.getAssetId());

        itemName = "clip: "
                + (asset != null
                ? asset.getName()
                : clip.getId());

    } else {

        showError("Unsupported selection.");

        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Remove " + itemName + "?\n"
            + "Any nested timeline elements will also be removed.\n"
            + "Original imported assets will be preserved.",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    try {

        if (selected instanceof Scene scene) {

            compositionService.removeScene(
                    projectId,
                    scene.getId());

        } else if (selected instanceof Track track
                && parent instanceof Scene scene) {

            compositionService.removeTrack(
                    projectId,
                    scene.getId(),
                    track.getId());

        } else if (selected instanceof Layer layer
                && parent instanceof Track track) {

            compositionService.removeLayer(
                    projectId,
                    track.getId(),
                    layer.getId());

        } else if (selected instanceof Clip clip) {

            compositionService.removeClip(
                    projectId,
                    clip.getId());

        } else {

            throw new IllegalArgumentException(
                    "Invalid composition hierarchy.");
        }

        refreshAndSelect(parent);

        statusLabel.setText(
                "Removed " + itemName);

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void handleTrimClip() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Clip clip)) {

        showError("Select a clip first.");
        return;
    }

    JTextField offsetField = new JTextField(
            String.valueOf(clip.getSourceOffset()));

    JTextField durationField = new JTextField(
            String.valueOf(clip.getDuration()));

    JPanel form = new JPanel(
            new GridLayout(0, 1, 6, 6));

    form.add(new JLabel("Source offset (seconds):"));
    form.add(offsetField);

    form.add(new JLabel("New duration (seconds):"));
    form.add(durationField);

    int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Trim Clip",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    try {

        double offset = Double.parseDouble(
                offsetField.getText().trim());

        double duration = Double.parseDouble(
                durationField.getText().trim());

        compositionService.trimClip(
                projectId,
                clip.getId(),
                offset,
                duration);

        refreshAndSelect(clip);

        statusLabel.setText(
                "Clip trimmed successfully.");

    } catch (NumberFormatException e) {

        showError("Enter valid numeric timing values.");

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}
private void handleReorderLayer(int direction) {

    Object selected = getSelectedObject();

    Object parent = getSelectedParentObject();

    if (!(selected instanceof Layer layer)
            || !(parent instanceof Track track)) {

        showError("Select a layer first.");
        return;
    }

    int currentIndex =
            track.getLayers().indexOf(layer);

    int newIndex = currentIndex + direction;

    if (newIndex < 0
            || newIndex >= track.getLayers().size()) {

        showError(
                "The layer cannot move further "
                + "in this direction.");

        return;
    }

    try {

        compositionService.reorderLayer(
                projectId,
                track.getId(),
                layer.getId(),
                newIndex);

        refreshAndSelect(layer);

        statusLabel.setText(
                "Layer reordered successfully.");

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}
private void handleToggleLayer() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Layer layer)) {

        showError("Select a layer first.");
        return;
    }

    try {

        boolean newState = !layer.isEnabled();

        compositionService.setLayerEnabled(
                projectId,
                layer.getId(),
                newState);

        refreshAndSelect(layer);

        statusLabel.setText(
                "Layer "
                + (newState ? "enabled." : "disabled."));

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void handleMoveClip() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Clip clip)) {

        showError("Select a clip first.");
        return;
    }

    Object parent = getSelectedParentObject();

    JComboBox<LayerOption> layerCombo =
            new JComboBox<>();

    Composition composition =
            compositionService.getComposition(projectId);

    for (Scene scene : composition.getScenes()) {

        for (Track track : scene.getTracks()) {

            for (Layer layer : track.getLayers()) {

                LayerOption option = new LayerOption(
                        layer,
                        scene.getName() + " / "
                        + track.getName() + " / "
                        + layer.getName());

                layerCombo.addItem(option);

                if (layer == parent) {
                    layerCombo.setSelectedItem(option);
                }
            }
        }
    }

    JTextField startField = new JTextField(
            String.valueOf(clip.getStartTime()));

    JPanel form = new JPanel(
            new GridLayout(0, 1, 6, 6));

    form.add(new JLabel("Target layer:"));
    form.add(layerCombo);

    form.add(new JLabel("New start time (seconds):"));
    form.add(startField);

    int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Move Clip",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    LayerOption option =
            (LayerOption) layerCombo.getSelectedItem();

    if (option == null) {

        showError("Select a target layer.");
        return;
    }

    try {

        double newStartTime = Double.parseDouble(
                startField.getText().trim());

        compositionService.moveClip(
                projectId,
                clip.getId(),
                option.layer.getId(),
                newStartTime);

        refreshAndSelect(clip);

        statusLabel.setText(
                "Clip moved successfully.");

    } catch (NumberFormatException e) {

        showError("Enter a valid numeric start time.");

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void handleSetRenderer(Renderer renderer) {

    Object selected = getSelectedObject();

    if (!(selected instanceof Clip clip)) {

        showError("Select a clip first.");
        return;
    }

    try {

        compositionService.setClipRenderer(
                projectId,
                clip.getId(),
                renderer);

        refreshAndSelect(clip);

        statusLabel.setText(
                "Renderer changed to "
                + renderer.getClass().getSimpleName());

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void handleRenderClip() {

    Object selected = getSelectedObject();

    if (!(selected instanceof Clip clip)) {

        showError("Select a clip first.");
        return;
    }

    try {

        String output =
                compositionService.renderClip(
                        projectId,
                        clip.getId());

        showRenderOutput(
                "Clip Rendering Result",
                output);

        statusLabel.setText(
                "Clip rendering request completed.");

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void handleRenderComposition() {

    try {

        List<String> results =
                compositionService.renderComposition(
                        projectId);

        if (results.isEmpty()) {

            showRenderOutput(
                    "Composition Rendering Result",
                    "No enabled clips to render.");

            return;
        }

        StringBuilder output = new StringBuilder();

        output.append("COMPOSITION RENDERING\n");
        output.append("==============================\n\n");

        output.append("Project ID: ")
                .append(projectId)
                .append("\n");

        output.append("Rendered clips: ")
                .append(results.size())
                .append("\n\n");

        for (int i = 0; i < results.size(); i++) {

            output.append("CLIP ")
                    .append(i + 1)
                    .append("\n");

            output.append("------------------------------\n");

            output.append(results.get(i))
                    .append("\n\n");
        }

        showRenderOutput(
                "Composition Rendering Result",
                output.toString());

        statusLabel.setText(
                "Rendered " + results.size()
                + " enabled clips.");

    } catch (IllegalArgumentException e) {

        showError(e.getMessage());
    }
}

private void showRenderOutput(
        String title,
        String output) {

    JTextArea outputArea = new JTextArea(
            output, 18, 55);

    outputArea.setEditable(false);

    outputArea.setBackground(PANEL_DARK);

    outputArea.setForeground(TEXT_PRIMARY);

    outputArea.setFont(
            new Font("Consolas", Font.PLAIN, 13));

    outputArea.setBorder(
            new EmptyBorder(10, 10, 10, 10));

    outputArea.setCaretPosition(0);

    JScrollPane scrollPane =
            new JScrollPane(outputArea);

    JOptionPane.showMessageDialog(
            this,
            scrollPane,
            title,
            JOptionPane.INFORMATION_MESSAGE);
}

private void showError(String message) {

    JOptionPane.showMessageDialog(
            this,
            message,
            "Timeline Error",
            JOptionPane.ERROR_MESSAGE);
}
private void refreshAndSelect(Object target) {

    refreshTree();

    if (target == null) {
        return;
    }

    java.util.Enumeration<?> nodes =
            rootNode.depthFirstEnumeration();

    while (nodes.hasMoreElements()) {

        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode)
                        nodes.nextElement();

        if (node.getUserObject()
                instanceof NodeData data
                && data.value == target) {

            TreePath path = new TreePath(
                    node.getPath());

            compositionTree.setSelectionPath(path);

            compositionTree.scrollPathToVisible(path);

            return;
        }
    }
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
    
    private static class LayerOption {

    private final Layer layer;

    private final String label;

    private LayerOption(
            Layer layer,
            String label) {

        this.layer = Objects.requireNonNull(layer);
        this.label = label;
    }

    @Override
    public String toString() {

        return label;
    }
}

    private static class AssetOption {

    private final Asset asset;

    private AssetOption(Asset asset) {

        this.asset = Objects.requireNonNull(asset);
    }

    @Override
    public String toString() {

        return "[" + asset.getType() + "] "
                + asset.getName()
                + " (" + asset.getId() + ")";
    }
}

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
