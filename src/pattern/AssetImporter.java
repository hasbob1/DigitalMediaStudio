package pattern;

import model.Asset;
import java.nio.file.Path;

public interface AssetImporter {
    boolean supportsExtension(String extension);
    Asset importFile(String projectId, Path filePath, MediaAssetReader reader);
}