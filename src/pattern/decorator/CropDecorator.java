package pattern.decorator;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Asset;
import model.MediaState;

public class CropDecorator extends MediaDecorator {
    private final int width;
    private final int height;

    public CropDecorator(MediaProcessor wrapped, int width, int height) {
        super(wrapped);
        this.width = width;
        this.height = height;
    }

    @Override
    public MediaState process() {
        MediaState state = super.process();
        if (state.type() != Asset.AssetType.IMAGE && state.type() != Asset.AssetType.VIDEO) {
            throw new IllegalArgumentException("Crop works on images and videos only.");
        }
        if (width <= 0 || height <= 0 || width > state.width() || height > state.height()) {
            throw new IllegalArgumentException("Invalid crop size: " + width + "x" + height);
        }
        return state.withSize(width, height);
    }
}