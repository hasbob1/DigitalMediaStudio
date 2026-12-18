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
import java.awt.*;
import java.util.Locale;

public class TimelineCanvas extends JPanel {

    // =========================================
    // 1. THEME COLORS
    // =========================================

    private static final Color BG_DARK =
            new Color(22, 24, 30);

    private static final Color PANEL_DARK =
            new Color(32, 35, 44);

    private static final Color CARD_DARK =
            new Color(43, 47, 59);

    private static final Color TEXT_PRIMARY =
            new Color(242, 244, 248);

    private static final Color TEXT_MUTED =
            new Color(158, 166, 184);

    private static final Color BORDER_COLOR =
            new Color(60, 65, 80);

    // =========================================
    // 2. DRAWING DIMENSIONS
    // =========================================

    private static final int LABEL_WIDTH = 180;

    private static final int HEADER_HEIGHT = 32;

    private static final int GROUP_HEIGHT = 26;

    private static final int ROW_HEIGHT = 42;

    private static final int RIGHT_PADDING = 20;

    // =========================================
    // 3. SHARED SERVICES
    // =========================================

    private final String projectId;

    private final AssetImportService assetService;

    private final CompositionService compositionService;

    // =========================================
    // 4. CONSTRUCTOR
    // =========================================

    public TimelineCanvas(
            String projectId,
            AssetImportService assetService,
            CompositionService compositionService) {

        this.projectId = projectId;

        this.assetService = assetService;

        this.compositionService = compositionService;

        setBackground(BG_DARK);

        setFont(new Font(
                "Segoe UI", Font.PLAIN, 12));

        refreshTimeline();
    }

    // =========================================
    // 5. REFRESH TIMELINE
    // =========================================

    public void refreshTimeline() {

        Composition composition =
                compositionService.getComposition(
                        projectId);

        int height = HEADER_HEIGHT + 20;

        for (Scene scene : composition.getScenes()) {

            height += GROUP_HEIGHT;

            for (Track track : scene.getTracks()) {

                height += GROUP_HEIGHT;

                height += track.getLayers().size()
                        * ROW_HEIGHT;
            }
        }

        setPreferredSize(new Dimension(
                700,
                Math.max(160, height)));

        revalidate();

        repaint();
    }

    // =========================================
    // 6. CALCULATE TOTAL TIMELINE DURATION
    // =========================================

    private double getTimelineDuration(
            Composition composition) {

        double duration = 10.0;

        for (Scene scene : composition.getScenes()) {

            for (Track track : scene.getTracks()) {

                for (Layer layer : track.getLayers()) {

                    for (Clip clip : layer.getClips()) {

                        duration = Math.max(
                                duration,
                                clip.getEndTime());
                    }
                }
            }
        }

        return duration;
    }

    // =========================================
    // 7. DRAW TIMELINE
    // =========================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Composition composition =
                    compositionService.getComposition(
                            projectId);

            double duration =
                    getTimelineDuration(composition);

            int timelineWidth = Math.max(
                    100,
                    getWidth()
                    - LABEL_WIDTH
                    - RIGHT_PADDING);

            drawTimeRuler(
                    g2,
                    duration,
                    timelineWidth);

            int y = HEADER_HEIGHT;

            if (composition.getScenes().isEmpty()) {

                g2.setColor(TEXT_MUTED);

                g2.drawString(
                        "Add scenes, tracks, layers and clips "
                        + "to populate the timeline.",
                        15,
                        y + 30);

                return;
            }

            for (Scene scene : composition.getScenes()) {

                drawGroup(
                        g2,
                        "Scene: " + scene.getName(),
                        y);

                y += GROUP_HEIGHT;

                for (Track track : scene.getTracks()) {

                    drawGroup(
                            g2,
                            "Track: " + track.getName(),
                            y);

                    y += GROUP_HEIGHT;

                    for (Layer layer : track.getLayers()) {

                        drawLayer(
                                g2,
                                layer,
                                y,
                                duration,
                                timelineWidth);

                        y += ROW_HEIGHT;
                    }
                }
            }

        } finally {

            g2.dispose();
        }
    }

    // =========================================
    // 8. DRAW TIME RULER
    // =========================================

    private void drawTimeRuler(
            Graphics2D g2,
            double duration,
            int timelineWidth) {

        g2.setColor(PANEL_DARK);

        g2.fillRect(
                0, 0,
                getWidth(),
                HEADER_HEIGHT);

        g2.setColor(TEXT_MUTED);

        g2.drawString("Timeline (seconds)", 10, 20);

        int divisions = 5;

        for (int i = 0; i <= divisions; i++) {

            double fraction =
                    (double) i / divisions;

            double time = duration * fraction;

            int x = LABEL_WIDTH
                    + (int) Math.round(
                            fraction * timelineWidth);

            String label;

            if (time >= 1000000) {

                label = String.format(
                        Locale.US, "%.1e", time);

            } else {

                label = String.format(
                        Locale.US, "%.1f", time);
            }

            int labelWidth =
                    g2.getFontMetrics()
                            .stringWidth(label);

            int textX = Math.max(
                    LABEL_WIDTH,
                    Math.min(
                            x - labelWidth / 2,
                            getWidth() - labelWidth - 4));

            g2.setColor(TEXT_MUTED);

            g2.drawString(label, textX, 16);

            g2.setColor(BORDER_COLOR);

            g2.drawLine(
                    x,
                    21,
                    x,
                    HEADER_HEIGHT);
        }
    }

    // =========================================
    // 9. DRAW SCENE / TRACK GROUP
    // =========================================

    private void drawGroup(
            Graphics2D g2,
            String label,
            int y) {

        g2.setColor(CARD_DARK);

        g2.fillRect(
                0,
                y,
                getWidth(),
                GROUP_HEIGHT);

        g2.setColor(TEXT_PRIMARY);

        drawFittedText(
                g2,
                label,
                10,
                y + 18,
                getWidth() - 20);
    }

    // =========================================
    // 10. DRAW LAYER
    // =========================================

    private void drawLayer(
            Graphics2D g2,
            Layer layer,
            int y,
            double duration,
            int timelineWidth) {

        g2.setColor(PANEL_DARK);

        g2.fillRect(
                0,
                y,
                getWidth(),
                ROW_HEIGHT);

        g2.setColor(BORDER_COLOR);

        g2.drawLine(
                0,
                y + ROW_HEIGHT - 1,
                getWidth(),
                y + ROW_HEIGHT - 1);

        String label =
                (layer.isEnabled() ? "[ON] " : "[OFF] ")
                + layer.getName();

        g2.setColor(
                layer.isEnabled()
                        ? TEXT_PRIMARY
                        : TEXT_MUTED);

        drawFittedText(
                g2,
                label,
                10,
                y + 25,
                LABEL_WIDTH - 20);

        // Vertical time divisions

        for (int i = 0; i <= 5; i++) {

            int x = LABEL_WIDTH
                    + (int) Math.round(
                            (i / 5.0) * timelineWidth);

            g2.setColor(BORDER_COLOR);

            g2.drawLine(
                    x,
                    y,
                    x,
                    y + ROW_HEIGHT);
        }

        // Draw all clips in the layer

        for (Clip clip : layer.getClips()) {

            drawClip(
                    g2,
                    clip,
                    layer.isEnabled(),
                    y,
                    duration,
                    timelineWidth);
        }
    }

    // =========================================
    // 11. DRAW CLIP
    // =========================================

    private void drawClip(
            Graphics2D g2,
            Clip clip,
            boolean enabled,
            int y,
            double duration,
            int timelineWidth) {

        int x = LABEL_WIDTH
                + (int) Math.round(
                        (clip.getStartTime() / duration)
                        * timelineWidth);

        int width = Math.max(
                1,
                (int) Math.round(
                        (clip.getDuration() / duration)
                        * timelineWidth));

        Color clipColor = enabled
                ? getClipColor(clip)
                : new Color(90, 94, 105);

        g2.setColor(clipColor);

        g2.fillRoundRect(
                x,
                y + 6,
                width,
                ROW_HEIGHT - 12,
                8,
                8);

        Asset asset = assetService.getAsset(
                clip.getAssetId());

        String name = asset != null
                ? asset.getName()
                : clip.getAssetId();

        if (width > 20) {

            g2.setColor(Color.WHITE);

            drawFittedText(
                    g2,
                    name,
                    x + 5,
                    y + 25,
                    width - 10);
        }
    }

    // =========================================
    // 12. MEDIA TYPE COLORS
    // =========================================

    private Color getClipColor(Clip clip) {

        return switch (clip.getType()) {

            case VIDEO -> new Color(124, 92, 255);

            case AUDIO -> new Color(28, 150, 125);

            case IMAGE -> new Color(56, 139, 253);

            case TEXT -> new Color(170, 115, 45);

            case PDF -> new Color(220, 70, 70);
        };
    }

    // =========================================
    // 13. FIT TEXT INSIDE AVAILABLE WIDTH
    // =========================================

    private void drawFittedText(
            Graphics2D g2,
            String text,
            int x,
            int y,
            int maxWidth) {

        if (maxWidth <= 0) {
            return;
        }

        FontMetrics metrics = g2.getFontMetrics();

        if (metrics.stringWidth(text) <= maxWidth) {

            g2.drawString(text, x, y);

            return;
        }

        String shortened = text;

        while (!shortened.isEmpty()
                && metrics.stringWidth(
                        shortened + "...") > maxWidth) {

            shortened = shortened.substring(
                    0,
                    shortened.length() - 1);
        }

        if (!shortened.isEmpty()) {

            g2.drawString(
                    shortened + "...",
                    x,
                    y);
        }
    }
}