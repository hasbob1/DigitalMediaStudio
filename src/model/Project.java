package model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Project implements Cloneable {
    private String projectId;
    private String title;
    private String ownerId;
    private ProjectVisibility visibility;
    private String status;
    private List<ProjectVersion> versions;
    private List<String> compositionStructure;

    public Project(String projectId, String title, String ownerId, ProjectVisibility visibility) {
        this.projectId = projectId;
        this.title = title;
        this.ownerId = ownerId;
        this.visibility = visibility;
        this.status = "Draft";
        this.versions = new ArrayList<>();
        this.compositionStructure = new ArrayList<>();
        this.versions.add(new ProjectVersion("VER-" + UUID.randomUUID().toString().substring(0, 5), "v1.0", "Initial version"));
    }

    @Override
    public Project clone() {
        try {
            Project cloned = (Project) super.clone();
            cloned.projectId = "PRJ-" + UUID.randomUUID().toString().substring(0, 6);
            cloned.title = this.title + " (Copy)";
            cloned.status = "Draft";
            cloned.versions = new ArrayList<>();
            for (ProjectVersion v : this.versions) {
                cloned.versions.add(v.clone());
            }
            cloned.compositionStructure = new ArrayList<>(this.compositionStructure);
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public String getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public ProjectVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(ProjectVisibility visibility) {
        this.visibility = visibility;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ProjectVersion> getVersions() {
        return versions;
    }

    public List<String> getCompositionStructure() {
        return compositionStructure;
    }
}