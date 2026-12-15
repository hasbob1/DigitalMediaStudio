package pattern.adapter;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

public class LegacySampleReader {
    public String inspectFile(String rawPath) {
        return "Simulated metadata for: " + rawPath;
    }

    public String fetchSimulatedPreview(String rawPath) {
        return "[Simulated Preview] Ready for " + rawPath;
    }
}