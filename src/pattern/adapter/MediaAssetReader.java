package pattern.adapter;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import java.nio.file.Path;

public interface MediaAssetReader {
    boolean canRead(Path filePath);
    String readMetadataSummary(Path filePath);
    String buildPreviewInfo(Path filePath);
}