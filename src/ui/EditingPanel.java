package ui;

import model.Asset;
import model.Edit;
import model.MediaState;
import service.AssetImportService;
import service.EditService;

import javax.swing.*;
import java.awt.*;

public class EditingPanel extends JPanel {
    private static final Color BACKGROUND = new Color(32, 35, 44);

    private final String projectId;
    private final AssetImportService assetService;
    private final EditService editService;

    private final JComboBox<String> assetCombo = new JComboBox<>();
    private final DefaultListModel<String> effects = new DefaultListModel<>();
    private final JTextArea preview = new JTextArea();

    public EditingPanel(String projectId, AssetImportService assetService, EditService editService) {
        this.projectId = projectId;
        this.assetService = assetService;
        this.editService = editService;

        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = row();
        JLabel label = new JLabel("Asset:");
        label.setForeground(Color.WHITE);
        top.add(label);
        top.add(assetCombo);
        top.add(button("Import Samples", this::importSamples));
        add(top, BorderLayout.NORTH);

        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 0));
        center.setBackground(BACKGROUND);
        center.add(titled("Applied effects", new JList<>(effects)));
        center.add(titled("Simulated preview", preview));
        add(center, BorderLayout.CENTER);

        JPanel tools = row();
        tools.add(button("Crop", this::crop));
        tools.add(button("Rotate 90", () -> apply(new Edit.Rotate(90))));
        tools.add(button("Volume", this::volume));
        tools.add(button("Text", this::text));
        tools.add(button("Grayscale", () -> apply(new Edit.Grayscale())));
        tools.add(button("Undo", () -> { editService.undo(projectId); refresh(); }));
        tools.add(button("Redo", () -> { editService.redo(projectId); refresh(); }));
        add(tools, BorderLayout.SOUTH);

        assetCombo.addActionListener(e -> refresh());
        loadAssets();
    }

    private JPanel row() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(BACKGROUND);
        return panel;
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    private JScrollPane titled(String title, JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setColumnHeaderView(new JLabel(" " + title));
        return scroll;
    }

    private void importSamples() {
        if (assetCombo.getItemCount() > 0) return;
        for (String file : new String[]{"assets/banner.png", "assets/voiceover.mp3",
                "assets/intro.mp4", "assets/script.txt"}) {
            assetService.importAsset(projectId, file);
        }
        loadAssets();
    }

    private void loadAssets() {
        assetCombo.removeAllItems();
        for (Asset asset : assetService.listAssets(projectId)) {
            assetCombo.addItem(asset.getId() + " - " + asset.getName());
        }
        refresh();
    }

    private String selectedId() {
        String item = (String) assetCombo.getSelectedItem();
        return item == null ? null : item.split(" - ")[0];
    }

    private void crop() {
        String input = JOptionPane.showInputDialog(this, "Crop size (width x height):", "800x600");
        if (input == null) return;
        try {
            String[] parts = input.toLowerCase().split("x");
            apply(new Edit.Crop(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())));
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            JOptionPane.showMessageDialog(this, "Use the format 800x600.");
        }
    }

    private void volume() {
        String input = JOptionPane.showInputDialog(this, "Volume (0-200):", "50");
        if (input == null) return;
        try {
            apply(new Edit.Volume(Integer.parseInt(input.trim())));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a whole number.");
        }
    }

    private void text() {
        String input = JOptionPane.showInputDialog(this, "Overlay text:");
        if (input != null) apply(new Edit.TextOverlay(input));
    }

    private void apply(Edit edit) {
        String id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Import and select an asset first.");
            return;
        }
        try {
            editService.applyEdit(projectId, id, edit);
            refresh();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void refresh() {
        effects.clear();
        preview.setText("");
        String id = selectedId();
        if (id == null) return;
        for (Edit edit : editService.getEditStack(id)) {
            effects.addElement(edit.toString());
        }
        MediaState state = editService.getResult(id);
        preview.setText("Type    : " + state.type()
                + "\nSize    : " + state.width() + " x " + state.height()
                + "\nRotation: " + state.rotation()
                + "\nVolume  : " + state.volume() + "%"
                + "\nTexts   : " + state.texts()
                + "\nFilters : " + state.filters());
    }
}