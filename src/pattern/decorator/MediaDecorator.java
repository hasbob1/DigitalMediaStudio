package pattern.decorator;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.proxy.*;
import pattern.strategy.*;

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