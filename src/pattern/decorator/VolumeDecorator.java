package pattern.decorator;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Asset;
import model.MediaState;

public class VolumeDecorator extends MediaDecorator {
    private final int volume;

    public VolumeDecorator(MediaProcessor wrapped, int volume) {
        super(wrapped);
        this.volume = volume;
    }

    @Override
    public MediaState process() {
        MediaState state = super.process();
        if (state.type() != Asset.AssetType.AUDIO && state.type() != Asset.AssetType.VIDEO) {
            throw new IllegalArgumentException("Volume works on audio and videos only.");
        }
        if (volume < 0 || volume > 200) {
            throw new IllegalArgumentException("Volume must be between 0 and 200.");
        }
        return state.withVolume(volume);
    }
}