package pattern.factory;

import model.Asset;
import java.nio.file.Path;
import java.util.UUID;
import pattern.adapter.MediaAssetReader;

public class PdfImporter implements AssetImporter {
    @Override
    public boolean supportsExtension(String extension) {
        return "pdf".equalsIgnoreCase(extension);
    }

    @Override
    public Asset importFile(String projectId, Path filePath, MediaAssetReader reader) {
        String name = filePath.getFileName().toString();
        long sizeKb = filePath.toFile().exists() ? filePath.toFile().length() / 1024 : 0;
        return new Asset(
                "AST-" + UUID.randomUUID().toString().substring(0, 6),
                projectId,
                Asset.AssetType.PDF,
                name,
                filePath.toAbsolutePath().toString(),
                "PDF Document | Size: " + sizeKb + " KB",
                "PDF imported"
        );
    }
}