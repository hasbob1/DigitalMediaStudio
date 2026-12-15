package pattern.decorator;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Asset;
import model.MediaState;

public class TextOverlayDecorator extends MediaDecorator {
    private final String text;

    public TextOverlayDecorator(MediaProcessor wrapped, String text) {
        super(wrapped);
        this.text = text;
    }

    @Override
    public MediaState process() {
        MediaState state = super.process();
        if (state.type() == Asset.AssetType.AUDIO) {
            throw new IllegalArgumentException("Text overlay does not work on audio.");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be empty.");
        }
        return state.withText(text.trim());
    }
}