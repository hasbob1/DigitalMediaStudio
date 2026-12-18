package pattern.bridge;

import model.Asset;
import model.Clip;

public class TextClip extends Clip {

    public TextClip(String assetId, double startTime,
                    double duration, Renderer renderer) {

        super(assetId, Asset.AssetType.TEXT,
              startTime, duration, renderer);
    }

    @Override
    public String render() {
        return "Text clip rendering\n"
                + renderer.render(this);
    }
}