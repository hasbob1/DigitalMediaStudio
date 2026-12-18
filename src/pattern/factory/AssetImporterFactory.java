package pattern.factory;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import java.util.List;

public class AssetImporterFactory {
    private final List<AssetImporter> importers;

    public AssetImporterFactory() {
        this.importers = List.of(
                new ImageImporter(),
                new AudioImporter(),
                new VideoImporter(),
                new TextImporter(),
                new PdfImporter()
        );
    }

    public AssetImporter getImporterForExtension(String extension) {
        if (extension == null || extension.isBlank()) {
            throw new IllegalArgumentException("Missing file extension.");
        }
        String cleanExt = extension.toLowerCase();
        return importers.stream()
                .filter(importer -> importer.supportsExtension(cleanExt))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported asset extension: " + cleanExt));
    }
}