
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Composition {

    private final String id;
    private final String projectId;
    private final List<Scene> scenes;

    public Composition(String projectId) {
        this.id = "COMP-" + UUID.randomUUID().toString();
        this.projectId = projectId;
        this.scenes = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getProjectId() {
        return projectId;
    }

    public List<Scene> getScenes() {
        return Collections.unmodifiableList(scenes);
    }

    public void addScene(Scene scene) {
        if (scene == null) {
            throw new IllegalArgumentException(
                "Scene cannot be null."
            );
        }

        scenes.add(scene);
    }

    public boolean removeScene(String sceneId) {
        return scenes.removeIf(
            scene -> scene.getId().equals(sceneId)
        );
    }

    public Scene findScene(String sceneId) {
        for (Scene scene : scenes) {
            if (scene.getId().equals(sceneId)) {
                return scene;
            }
        }

        return null;
    }
}
