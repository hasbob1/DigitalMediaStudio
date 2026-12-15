package pattern.decorator;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.proxy.*;
import pattern.strategy.*;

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