package pattern;

public class LegacySampleReader {
    public String inspectFile(String rawPath) {
        return "Simulated metadata for: " + rawPath;
    }

    public String fetchSimulatedPreview(String rawPath) {
        return "[Simulated Preview] Ready for " + rawPath;
    }
}