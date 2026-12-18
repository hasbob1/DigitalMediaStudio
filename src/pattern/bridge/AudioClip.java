package pattern.bridge;

import model.Asset;
import model.Clip;

public class AudioClip extends Clip {

    public AudioClip(String assetId, double startTime,
                     double duration, Renderer renderer) {

        super(assetId, Asset.AssetType.AUDIO,
              startTime, duration, renderer);
    }

    @Override
    public String render() {
        return "Audio clip rendering\n"
                + renderer.render(this);
    }
}