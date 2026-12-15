package model;

import java.util.ArrayList;
import java.util.List;

public record MediaState(
        Asset.AssetType type,
        int width,
        int height,
        int rotation,
        int volume,
        List<String> texts,
        List<String> filters
) {
    public MediaState {
        texts = List.copyOf(texts);
        filters = List.copyOf(filters);
    }

    // Asset has no numeric size yet, so these are simulated defaults
    public static MediaState from(Asset asset) {
        boolean visual = asset.getType() == Asset.AssetType.IMAGE
                || asset.getType() == Asset.AssetType.VIDEO;
        return new MediaState(asset.getType(),
                visual ? 1920 : 0, visual ? 1080 : 0,
                0, 100, List.of(), List.of());
    }

    public MediaState withSize(int newWidth, int newHeight) {
        return new MediaState(type, newWidth, newHeight, rotation, volume, texts, filters);
    }

    public MediaState rotated(int degrees) {
        int newRotation = Math.floorMod(rotation + degrees, 360);
        boolean swap = Math.floorMod(degrees, 180) == 90;
        return new MediaState(type, swap ? height : width, swap ? width : height,
                newRotation, volume, texts, filters);
    }

    public MediaState withVolume(int newVolume) {
        return new MediaState(type, width, height, rotation, newVolume, texts, filters);
    }

    public MediaState withText(String text) {
        List<String> updated = new ArrayList<>(texts);
        updated.add(text);
        return new MediaState(type, width, height, rotation, volume, updated, filters);
    }

    public MediaState withFilter(String filter) {
        List<String> updated = new ArrayList<>(filters);
        updated.add(filter);
        return new MediaState(type, width, height, rotation, volume, texts, updated);
    }
}