
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Layer {

    private final String id;
    private String name;
    private boolean enabled;
    private final List<Clip> clips;

    public Layer(String name) {
        this.id = "LYR-" + UUID.randomUUID().toString();
        this.enabled = true;
        this.clips = new ArrayList<>();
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
                "Layer name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<Clip> getClips() {
        return Collections.unmodifiableList(clips);
    }

    public void addClip(Clip clip) {
        if (clip == null) {
            throw new IllegalArgumentException(
                "Clip cannot be null."
            );
        }

        clips.add(clip);
    }

    public boolean removeClip(String clipId) {
        return clips.removeIf(
            clip -> clip.getId().equals(clipId)
        );
    }

    public Clip findClip(String clipId) {
        for (Clip clip : clips) {
            if (clip.getId().equals(clipId)) {
                return clip;
            }
        }

        return null;
    }
}
