
package model;

import java.util.UUID;
import pattern.bridge.Renderer;

public abstract class Clip {

    private final String id;
    private final String assetId;
    private final Asset.AssetType type;

    private double startTime;
    private double sourceOffset;
    private double duration;

    protected Renderer renderer;

    protected Clip(String assetId, Asset.AssetType type,
                   double startTime, double duration,
                   Renderer renderer) {

        if (assetId == null || assetId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Asset ID cannot be empty."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                "Asset type cannot be null."
            );
        }

        this.id = "CLP-" + UUID.randomUUID().toString();
        this.assetId = assetId;
        this.type = type;
        this.sourceOffset = 0;

        setStartTime(startTime);
        setDuration(duration);
        setRenderer(renderer);
    }

    public String getId() {
        return id;
    }

    public String getAssetId() {
        return assetId;
    }

    public Asset.AssetType getType() {
        return type;
    }

    public double getStartTime() {
        return startTime;
    }

    public void setStartTime(double startTime) {
        if (!Double.isFinite(startTime) || startTime < 0) {
            throw new IllegalArgumentException(
                "Start time must be finite and non-negative."
            );
        }

        this.startTime = startTime;
    }

    public double getSourceOffset() {
        return sourceOffset;
    }

    public void setSourceOffset(double sourceOffset) {
        if (!Double.isFinite(sourceOffset)
                || sourceOffset < 0) {
            throw new IllegalArgumentException(
                "Source offset must be finite and non-negative."
            );
        }

        this.sourceOffset = sourceOffset;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        if (!Double.isFinite(duration) || duration <= 0) {
            throw new IllegalArgumentException(
                "Duration must be finite and positive."
            );
        }

        this.duration = duration;
    }

    public double getEndTime() {
        return startTime + duration;
    }

    public Renderer getRenderer() {
        return renderer;
    }

    public void setRenderer(Renderer renderer) {
        if (renderer == null) {
            throw new IllegalArgumentException(
                "Renderer cannot be null."
            );
        }

        this.renderer = renderer;
    }

    public abstract String render();
}
