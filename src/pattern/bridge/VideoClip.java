package pattern.bridge;

import model.Asset;
import model.Clip;

public class VideoClip extends Clip {

    public VideoClip(String assetId, double startTime,
                     double duration, Renderer renderer) {

        super(assetId, Asset.AssetType.VIDEO,
              startTime, duration, renderer);
    }

    @Override
    public String render() {
        return "Video clip rendering\n"
                + renderer.render(this);
    }
}