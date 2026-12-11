package model;

import java.time.LocalDateTime;

public class ProjectVersion implements Cloneable {
    private String versionId;
    private String versionLabel;
    private String notes;
    private LocalDateTime createdAt;

    public ProjectVersion(String versionId, String versionLabel, String notes) {
        this.versionId = versionId;
        this.versionLabel = versionLabel;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
    }

    public String getVersionId() {
        return versionId;
    }

    public String getVersionLabel() {
        return versionLabel;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public ProjectVersion clone() {
        try {
            return (ProjectVersion) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}