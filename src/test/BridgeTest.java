
package test;

import model.Clip;
import pattern.bridge.*;

public class BridgeTest {

    public static void main(String[] args) {

        Renderer mock = new MockRenderer();
        Renderer preview = new PreviewRenderer();

        Clip[] clips = {
            new VideoClip("AST-001", 0, 10, mock),
            new AudioClip("AST-002", 5, 15, mock),
            new ImageClip("AST-003", 10, 5, mock),
            new TextClip("AST-004", 15, 5, mock)
        };

        for (Clip clip : clips) {

            String originalId = clip.getId();
            String originalAssetId = clip.getAssetId();
            double originalStart = clip.getStartTime();
            double originalDuration = clip.getDuration();

            // Test the first rendering implementation.
            clip.setRenderer(mock);
            String mockResult = clip.render();

            check(mockResult.contains("[MOCK RENDER]"),
                  "Mock rendering failed.");

            System.out.println(mockResult);
            System.out.println();

            // Switch rendering implementation at runtime.
            clip.setRenderer(preview);
            String previewResult = clip.render();

            check(previewResult.contains("[TIMELINE PREVIEW]"),
                  "Preview rendering failed.");

            check(!mockResult.equals(previewResult),
                  "Renderers must produce different results.");

            // Ensure switching does not modify clip state.
            check(originalId.equals(clip.getId()),
                  "Clip ID changed.");

            check(originalAssetId.equals(clip.getAssetId()),
                  "Asset ID changed.");

            check(originalStart == clip.getStartTime(),
                  "Start time changed.");

            check(originalDuration == clip.getDuration(),
                  "Duration changed.");

            System.out.println(previewResult);
            System.out.println();
        }

        // Test invalid renderer.
        try {
            clips[0].setRenderer(null);

            throw new AssertionError(
                "Null renderer should be rejected."
            );

        } catch (IllegalArgumentException e) {
            System.out.println(
                "PASS: Null renderer rejected."
            );
        }

        System.out.println(
            "ALL BRIDGE TESTS PASSED."
        );
    }

    private static void check(boolean condition,
                              String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
