package pattern;

import java.nio.file.Path;

public interface MediaAssetReader {
    boolean canRead(Path filePath);
    String readMetadataSummary(Path filePath);
    String buildPreviewInfo(Path filePath);
}