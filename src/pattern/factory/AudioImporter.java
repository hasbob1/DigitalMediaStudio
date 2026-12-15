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

public class AudioImporter implements AssetImporter {
    private static final Set<String> EXTENSIONS = Set.of("mp3", "wav", "aac", "ogg");

    @Override
    public boolean supportsExtension(String extension) {
        return extension != null && EXTENSIONS.contains(extension.toLowerCase());
    }

    @Override
    public Asset importFile(String projectId, Path filePath, MediaAssetReader reader) {
        String id = "AST-AUD-" + UUID.randomUUID().toString().substring(0, 6);
        String name = filePath.getFileName().toString();
        String meta = reader.readMetadataSummary(filePath) + " | [Simulated Audio: 44.1kHz, 01:30]";
        String preview = reader.buildPreviewInfo(filePath);
        return new Asset(id, projectId, Asset.AssetType.AUDIO, name, filePath.toString(), meta, preview);
    }
}