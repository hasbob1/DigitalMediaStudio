package service;

import model.Asset;
import model.Project;
import pattern.AssetImporter;
import pattern.AssetImporterFactory;
import pattern.LegacySampleReader;
import pattern.MediaAssetReader;
import pattern.ProjectSessionManager;
import pattern.SampleReaderAdapter;
import pattern.*;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AssetImportService {
    private final ProjectService projectService;
    private final AssetImporterFactory importerFactory;
    private final MediaAssetReader assetReader;
    private final Map<String, Asset> importedAssets = new LinkedHashMap<>();

    public AssetImportService(ProjectService projectService) {
        this.projectService = projectService;
        this.importerFactory = new AssetImporterFactory();
        this.assetReader = new SampleReaderAdapter(new LegacySampleReader());
    }

    public Asset importAsset(String projectId, String rawPath) {
        if (projectId == null || projectId.isBlank()) {
            throw new IllegalArgumentException("Project ID is required.");
        }
        if (projectService != null && projectService.getProject(projectId) == null) {
            throw new IllegalArgumentException("Project not found: " + projectId);
        }
        if (rawPath == null || rawPath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty.");
        }

        Path filePath = Path.of(rawPath.trim());
        String fileName = filePath.getFileName() != null ? filePath.getFileName().toString() : "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex <= 0 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("Invalid or missing file extension: " + fileName);
        }

        String extension = fileName.substring(dotIndex + 1);
        if (!assetReader.canRead(filePath)) {
            throw new IllegalStateException("Reader cannot process file: " + filePath);
        }

        AssetImporter importer = importerFactory.getImporterForExtension(extension);
        Asset asset = importer.importFile(projectId, filePath, assetReader);
        importedAssets.put(asset.getId(), asset);
        return asset;
    }

    public Asset importToActiveProject(String rawPath) {
        Project active = ProjectSessionManager.getInstance().getActiveProject();
        if (active == null) {
            throw new IllegalStateException("No active project found in session.");
        }
        return importAsset(active.getProjectId(), rawPath);
    }

    public Asset getAsset(String assetId) {
        return importedAssets.get(assetId);
    }

    public List<Asset> listAssets(String projectId) {
        return importedAssets.values().stream()
                .filter(asset -> asset.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public List<Asset> listAllAssets() {
        return new ArrayList<>(importedAssets.values());
    }
}