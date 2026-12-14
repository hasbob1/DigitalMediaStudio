package pattern;

import model.MediaState;

public class BaseMediaProcessor implements MediaProcessor {
    private final MediaState original;

    public BaseMediaProcessor(MediaState original) {
        this.original = original;
    }

    @Override
    public MediaState process() {
        return original;
    }
}