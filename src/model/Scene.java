
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Scene {

    private final String id;
    private String name;
    private final List<Track> tracks;

    public Scene(String name) {
        this.id = "SCN-" + UUID.randomUUID().toString();
        this.tracks = new ArrayList<>();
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
                "Scene name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    public List<Track> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    public void addTrack(Track track) {
        if (track == null) {
            throw new IllegalArgumentException(
                "Track cannot be null."
            );
        }

        tracks.add(track);
    }

    public boolean removeTrack(String trackId) {
        return tracks.removeIf(
            track -> track.getId().equals(trackId)
        );
    }

    public Track findTrack(String trackId) {
        for (Track track : tracks) {
            if (track.getId().equals(trackId)) {
                return track;
            }
        }

        return null;
    }
}
