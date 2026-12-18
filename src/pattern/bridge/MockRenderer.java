package pattern.bridge;

import model.Clip;

public class MockRenderer implements Renderer {

    @Override
    public String render(Clip clip) {
        return "[MOCK RENDER]"
                + "\nClip ID: " + clip.getId()
                + "\nAsset ID: " + clip.getAssetId()
                + "\nMedia type: " + clip.getType()
                + "\nDuration: " + clip.getDuration() + "s"
                + "\nRendering completed successfully.";
    }
}