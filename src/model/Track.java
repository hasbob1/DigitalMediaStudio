
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Track {

    private final String id;
    private String name;
    private final List<Layer> layers;

    public Track(String name) {
        this.id = "TRK-" + UUID.randomUUID().toString();
        this.layers = new ArrayList<>();
        setName(name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Track name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    public List<Layer> getLayers() {
        return Collections.unmodifiableList(layers);
    }

    public void addLayer(Layer layer) {
        if (layer == null) {
            throw new IllegalArgumentException(
                "Layer cannot be null."
            );
        }

        layers.add(layer);
    }

    public boolean removeLayer(String layerId) {
        return layers.removeIf(
            layer -> layer.getId().equals(layerId)
        );
    }

    public Layer findLayer(String layerId) {
        for (Layer layer : layers) {
            if (layer.getId().equals(layerId)) {
                return layer;
            }
        }

        return null;
    }

    public void reorderLayer(String layerId, int newIndex) {
        Layer layer = findLayer(layerId);

        if (layer == null) {
            throw new IllegalArgumentException(
                "Layer not found."
            );
        }

        if (newIndex < 0 || newIndex >= layers.size()) {
            throw new IllegalArgumentException(
                "Invalid layer position."
            );
        }

        layers.remove(layer);
        layers.add(newIndex, layer);
    }
}
