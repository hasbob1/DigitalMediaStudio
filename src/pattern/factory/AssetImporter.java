package pattern.factory;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Asset;
import java.nio.file.Path;

public interface AssetImporter {
    boolean supportsExtension(String extension);
    Asset importFile(String projectId, Path filePath, MediaAssetReader reader);
}