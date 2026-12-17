package pattern.bridge;

import model.Asset;
import model.Clip;

public class ImageClip extends Clip {

    public ImageClip(String assetId, double startTime,
                     double duration, Renderer renderer) {

        super(assetId, Asset.AssetType.IMAGE,
              startTime, duration, renderer);
    }

    @Override
    public String render() {
        return "Image clip rendering\n"
                + renderer.render(this);
    }
}