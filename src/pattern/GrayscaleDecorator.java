package pattern;

import model.Asset;
import model.MediaState;

public class GrayscaleDecorator extends MediaDecorator {

    public GrayscaleDecorator(MediaProcessor wrapped) {
        super(wrapped);
    }

    @Override
    public MediaState process() {
        MediaState state = super.process();
        if (state.type() != Asset.AssetType.IMAGE && state.type() != Asset.AssetType.VIDEO) {
            throw new IllegalArgumentException("Grayscale works on images and videos only.");
        }
        return state.withFilter("Grayscale");
    }
}