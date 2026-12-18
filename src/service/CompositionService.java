
package service;

import model.Asset;
import model.Clip;
import model.Composition;
import model.Scene;
import model.Track;
import model.Layer;
import pattern.bridge.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CompositionService implements ClipLookup {

    private final ProjectService projectService;
    private final AssetImportService assetImportService;

    private final Map<String, Composition> compositions =
            new LinkedHashMap<>();

    public CompositionService(
            ProjectService projectService,
            AssetImportService assetImportService) {

        this.projectService = Objects.requireNonNull(
                projectService, "Project service is required.");

        this.assetImportService = Objects.requireNonNull(
                assetImportService, "Asset service is required.");
    }

    // ==========================================
    // 1. COMPOSITION MANAGEMENT
    // ==========================================

    public Composition getComposition(String projectId) {

        validateProject(projectId);

        return compositions.computeIfAbsent(
                projectId, Composition::new);
    }

    private void validateProject(String projectId) {

        if (projectId == null || projectId.isBlank()) {
            throw new IllegalArgumentException(
                    "Project ID is required.");
        }

        if (projectService.getProject(projectId) == null) {
            throw new IllegalArgumentException(
                    "Project not found: " + projectId);
        }
    }

    // ==========================================
    // 2. SCENE MANAGEMENT
    // ==========================================

    public Scene addScene(String projectId, String name) {

        Composition composition = getComposition(projectId);

        Scene scene = new Scene(name);
        composition.addScene(scene);

        return scene;
    }

    public void removeScene(
            String projectId, String sceneId) {

        Composition composition = getComposition(projectId);

        if (!composition.removeScene(sceneId)) {
            throw new IllegalArgumentException(
                    "Scene not found: " + sceneId);
        }
    }

    public Scene findScene(
            String projectId, String sceneId) {

        Scene scene = getComposition(projectId)
                .findScene(sceneId);

        if (scene == null) {
            throw new IllegalArgumentException(
                    "Scene not found: " + sceneId);
        }

        return scene;
    }

    // ==========================================
    // 3. TRACK MANAGEMENT
    // ==========================================

    public Track addTrack(
            String projectId,
            String sceneId,
            String name) {

        Scene scene = findScene(projectId, sceneId);

        Track track = new Track(name);
        scene.addTrack(track);

        return track;
    }

    public void removeTrack(
            String projectId,
            String sceneId,
            String trackId) {

        Scene scene = findScene(projectId, sceneId);

        if (!scene.removeTrack(trackId)) {
            throw new IllegalArgumentException(
                    "Track not found: " + trackId);
        }
    }

    public Track findTrack(
            String projectId, String trackId) {

        Composition composition = getComposition(projectId);

        for (Scene scene : composition.getScenes()) {

            Track track = scene.findTrack(trackId);

            if (track != null) {
                return track;
            }
        }

        throw new IllegalArgumentException(
                "Track not found: " + trackId);
    }

    // ==========================================
    // 4. LAYER MANAGEMENT
    // ==========================================

    public Layer addLayer(
            String projectId,
            String trackId,
            String name) {

        Track track = findTrack(projectId, trackId);

        Layer layer = new Layer(name);
        track.addLayer(layer);

        return layer;
    }

    public void removeLayer(
            String projectId,
            String trackId,
            String layerId) {

        Track track = findTrack(projectId, trackId);

        if (!track.removeLayer(layerId)) {
            throw new IllegalArgumentException(
                    "Layer not found: " + layerId);
        }
    }

    public Layer findLayer(
            String projectId, String layerId) {

        Composition composition = getComposition(projectId);

        for (Scene scene : composition.getScenes()) {

            for (Track track : scene.getTracks()) {

                Layer layer = track.findLayer(layerId);

                if (layer != null) {
                    return layer;
                }
            }
        }

        throw new IllegalArgumentException(
                "Layer not found: " + layerId);
    }

    public void reorderLayer(
            String projectId,
            String trackId,
            String layerId,
            int newIndex) {

        Track track = findTrack(projectId, trackId);

        track.reorderLayer(layerId, newIndex);
    }

    public void setLayerEnabled(
            String projectId,
            String layerId,
            boolean enabled) {

        Layer layer = findLayer(projectId, layerId);

        layer.setEnabled(enabled);
    }

    // ==========================================
    // 5. ADD CLIP
    // ==========================================

    public Clip addClip(
            String projectId,
            String layerId,
            String assetId,
            double startTime,
            double duration) {

        return addClip(
                projectId,
                layerId,
                assetId,
                startTime,
                duration,
                new PreviewRenderer());
    }

    public Clip addClip(
            String projectId,
            String layerId,
            String assetId,
            double startTime,
            double duration,
            Renderer renderer) {

        Layer layer = findLayer(projectId, layerId);

        Asset asset = assetImportService.getAsset(assetId);

        if (asset == null) {
            throw new IllegalArgumentException(
                    "Asset not found: " + assetId);
        }

        if (!projectId.equals(asset.getProjectId())) {
            throw new IllegalArgumentException(
                    "Asset belongs to another project.");
        }

        validateTiming(startTime, 0, duration);

        validateOverlap(
                layer, null, startTime, duration);

        Clip clip = createClip(
                asset, startTime, duration, renderer);

        layer.addClip(clip);

        return clip;
    }

    private Clip createClip(
            Asset asset,
            double startTime,
            double duration,
            Renderer renderer) {

        return switch (asset.getType()) {

            case VIDEO -> new VideoClip(
                    asset.getId(),
                    startTime, duration, renderer);

            case AUDIO -> new AudioClip(
                    asset.getId(),
                    startTime, duration, renderer);

            case IMAGE -> new ImageClip(
                    asset.getId(),
                    startTime, duration, renderer);

            case TEXT -> new TextClip(
                    asset.getId(),
                    startTime, duration, renderer);
            case PDF -> new TextClip(
                    asset.getId(),
                    startTime, duration, renderer);
        };
    }

    // ==========================================
    // 6. FIND AND REMOVE CLIPS
    // ==========================================

    public Clip findClip(
            String projectId, String clipId) {

        Layer layer = findClipLayer(projectId, clipId);

        return layer.findClip(clipId);
    }

    private Layer findClipLayer(
            String projectId, String clipId) {

        Composition composition = getComposition(projectId);

        for (Scene scene : composition.getScenes()) {

            for (Track track : scene.getTracks()) {

                for (Layer layer : track.getLayers()) {

                    if (layer.findClip(clipId) != null) {
                        return layer;
                    }
                }
            }
        }

        throw new IllegalArgumentException(
                "Clip not found: " + clipId);
    }

    public void removeClip(
            String projectId, String clipId) {

        Layer layer = findClipLayer(projectId, clipId);

        layer.removeClip(clipId);
    }

    // ==========================================
    // 7. MOVE CLIPS
    // ==========================================

    public void moveClip(
            String projectId,
            String clipId,
            double newStartTime) {

        Layer layer = findClipLayer(projectId, clipId);

        Clip clip = layer.findClip(clipId);

        validateTiming(
                newStartTime,
                clip.getSourceOffset(),
                clip.getDuration());

        validateOverlap(
                layer,
                clipId,
                newStartTime,
                clip.getDuration());

        clip.setStartTime(newStartTime);
    }

    public void moveClip(
            String projectId,
            String clipId,
            String targetLayerId,
            double newStartTime) {

        Layer sourceLayer =
                findClipLayer(projectId, clipId);

        Layer targetLayer =
                findLayer(projectId, targetLayerId);

        Clip clip = sourceLayer.findClip(clipId);

        validateTiming(
                newStartTime,
                clip.getSourceOffset(),
                clip.getDuration());

        validateOverlap(
                targetLayer,
                clipId,
                newStartTime,
                clip.getDuration());

        if (sourceLayer != targetLayer) {

            sourceLayer.removeClip(clipId);
            targetLayer.addClip(clip);
        }

        clip.setStartTime(newStartTime);
    }

    // ==========================================
    // 8. TRIM CLIPS
    // ==========================================

    public void trimClip(
            String projectId,
            String clipId,
            double newSourceOffset,
            double newDuration) {

        Layer layer = findClipLayer(projectId, clipId);

        Clip clip = layer.findClip(clipId);

        validateTiming(
                clip.getStartTime(),
                newSourceOffset,
                newDuration);

        validateOverlap(
                layer,
                clipId,
                clip.getStartTime(),
                newDuration);

        clip.setSourceOffset(newSourceOffset);
        clip.setDuration(newDuration);
    }

    // ==========================================
    // 9. TIMING VALIDATION
    // ==========================================

    private void validateTiming(
            double startTime,
            double sourceOffset,
            double duration) {

        if (!Double.isFinite(startTime)
                || startTime < 0) {

            throw new IllegalArgumentException(
                    "Invalid start time.");
        }

        if (!Double.isFinite(sourceOffset)
                || sourceOffset < 0) {

            throw new IllegalArgumentException(
                    "Invalid source offset.");
        }

        if (!Double.isFinite(duration)
                || duration <= 0) {

            throw new IllegalArgumentException(
                    "Duration must be positive.");
        }

        if (!Double.isFinite(startTime + duration)
                || !Double.isFinite(sourceOffset + duration)) {

            throw new IllegalArgumentException(
                    "Invalid clip time range.");
        }
    }

    private void validateOverlap(
            Layer layer,
            String excludedClipId,
            double startTime,
            double duration) {

        double endTime = startTime + duration;

        for (Clip existing : layer.getClips()) {

            if (existing.getId().equals(excludedClipId)) {
                continue;
            }

            boolean overlaps =
                    startTime < existing.getEndTime()
                    && endTime > existing.getStartTime();

            if (overlaps) {
                throw new IllegalArgumentException(
                        "Clip overlaps another clip "
                        + "in the same layer.");
            }
        }
    }

    // ==========================================
    // 10. BRIDGE RENDERING
    // ==========================================

    public void setClipRenderer(
            String projectId,
            String clipId,
            Renderer renderer) {

        Clip clip = findClip(projectId, clipId);

        clip.setRenderer(renderer);
    }

    public String renderClip(
            String projectId, String clipId) {

        Layer layer = findClipLayer(projectId, clipId);

        if (!layer.isEnabled()) {
            return "Layer is disabled.";
        }

        return layer.findClip(clipId).render();
    }

    public List<String> renderComposition(
            String projectId) {

        Composition composition = getComposition(projectId);

        List<String> results = new ArrayList<>();

        for (Scene scene : composition.getScenes()) {

            for (Track track : scene.getTracks()) {

                for (Layer layer : track.getLayers()) {

                    if (!layer.isEnabled()) {
                        continue;
                    }

                    List<Clip> orderedClips =
                            new ArrayList<>(layer.getClips());

                    orderedClips.sort(
                            java.util.Comparator.comparingDouble(
                                    Clip::getStartTime));

                    for (Clip clip : orderedClips) {
                        results.add(clip.render());
                    }
                }
            }
        }

        return results;
    }

    // ==========================================
    // 11. MEMBER 4 INTEGRATION
    // ==========================================
public List<Clip> listClips(String projectId) {

    Composition composition = getComposition(projectId);

    List<Clip> clips = new ArrayList<>();

    for (Scene scene : composition.getScenes()) {

        for (Track track : scene.getTracks()) {

            for (Layer layer : track.getLayers()) {

                clips.addAll(layer.getClips());
            }
        }
    }

    return List.copyOf(clips);
}



    @Override
    public Asset findAsset(String clipId) {

        for (Composition composition : compositions.values()) {

            for (Scene scene : composition.getScenes()) {

                for (Track track : scene.getTracks()) {

                    for (Layer layer : track.getLayers()) {

                        Clip clip = layer.findClip(clipId);

                        if (clip != null) {

                            return assetImportService.getAsset(
                                    clip.getAssetId());
                        }
                    }
                }
            }
        }

        return null;
    }
}
