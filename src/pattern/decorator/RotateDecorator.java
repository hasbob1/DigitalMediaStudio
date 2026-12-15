package pattern.decorator;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Asset;
import model.MediaState;

public class RotateDecorator extends MediaDecorator {
    private final int degrees;

    public RotateDecorator(MediaProcessor wrapped, int degrees) {
        super(wrapped);
        this.degrees = degrees;
    }

    @Override
    public MediaState process() {
        MediaState state = super.process();
        if (state.type() != Asset.AssetType.IMAGE && state.type() != Asset.AssetType.VIDEO) {
            throw new IllegalArgumentException("Rotate works on images and videos only.");
        }
        if (degrees % 90 != 0) {
            throw new IllegalArgumentException("Rotation must be a multiple of 90.");
        }
        return state.rotated(degrees);
    }
}