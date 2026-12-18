package model;

public class Asset {
    private final String id;
    private final String projectId;
    private final AssetType type;
    private final String name;
    private final String sourcePath;
    private final String metadataSummary;
    private final String previewInfo;

    public Asset(
            String id,
            String projectId,
            AssetType type,
            String name,
            String sourcePath,
            String metadataSummary,
            String previewInfo
    ) {
        this.id = id;
        this.projectId = projectId;
        this.type = type;
        this.name = name;
        this.sourcePath = sourcePath;
        this.metadataSummary = metadataSummary;
        this.previewInfo = previewInfo;
    }

    public String getId() {
        return id;
    }

    public String getProjectId() {
        return projectId;
    }

    public AssetType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public String getMetadataSummary() {
        return metadataSummary;
    }

    public String getPreviewInfo() {
        return previewInfo;
    }

    public enum AssetType {
        IMAGE,
        AUDIO,
        VIDEO,
        TEXT,
        PDF
    }
    @Override
    public String toString() {
        return "Asset{" +
                "id='" + id + '\'' +
                ", projectId='" + projectId + '\'' +
                ", type=" + type +
                ", name='" + name + '\'' +
                ", sourcePath='" + sourcePath + '\'' +
                ", metadataSummary='" + metadataSummary + '\'' +
                ", previewInfo='" + previewInfo + '\'' +
                '}';
    }
}