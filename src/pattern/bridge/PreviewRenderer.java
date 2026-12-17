package pattern.bridge;

import model.Clip;

public class PreviewRenderer implements Renderer {

    @Override
    public String render(Clip clip) {
        return "[TIMELINE PREVIEW]"
                + "\nMedia type: " + clip.getType()
                + "\nTimeline start: "
                + clip.getStartTime() + "s"
                + "\nTimeline end: "
                + clip.getEndTime() + "s"
                + "\nSource range: "
                + clip.getSourceOffset() + "s - "
                + (clip.getSourceOffset()
                + clip.getDuration()) + "s"
                + "\nPreview ready.";
    }
}