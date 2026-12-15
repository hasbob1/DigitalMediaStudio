package pattern.adapter;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import java.nio.file.Path;

public class SampleReaderAdapter implements MediaAssetReader {
    private final LegacySampleReader legacyReader;

    public SampleReaderAdapter(LegacySampleReader legacyReader) {
        this.legacyReader = legacyReader;
    }

    @Override
    public boolean canRead(Path filePath) {
        return filePath != null && !filePath.toString().isBlank();
    }

    @Override
    public String readMetadataSummary(Path filePath) {
        return legacyReader.inspectFile(filePath.toString());
    }

    @Override
    public String buildPreviewInfo(Path filePath) {
        return legacyReader.fetchSimulatedPreview(filePath.toString());
    }
}