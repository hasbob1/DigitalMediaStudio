package pattern.factory;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Asset;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

public class ImageImporter implements AssetImporter {
    private static final Set<String> EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp");

    @Override
    public boolean supportsExtension(String extension) {
        return extension != null && EXTENSIONS.contains(extension.toLowerCase());
    }

    @Override
    public Asset importFile(String projectId, Path filePath, MediaAssetReader reader) {
        String id = "AST-IMG-" + UUID.randomUUID().toString().substring(0, 6);
        String name = filePath.getFileName().toString();
        String meta = reader.readMetadataSummary(filePath) + " | [Simulated Image: 1920x1080]";
        String preview = reader.buildPreviewInfo(filePath);
        return new Asset(id, projectId, Asset.AssetType.IMAGE, name, filePath.toString(), meta, preview);
    }
}