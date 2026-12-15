package pattern;

import model.MediaState;

public abstract class MediaDecorator implements MediaProcessor {
    private final MediaProcessor wrapped;

    protected MediaDecorator(MediaProcessor wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public MediaState process() {
        return wrapped.process();
    }
}