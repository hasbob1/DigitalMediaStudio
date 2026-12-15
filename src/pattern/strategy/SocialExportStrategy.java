package pattern.strategy;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;

import model.ExportJob;
import model.Project;

public class SocialExportStrategy implements ExportStrategy {

    @Override
    public String getPresetName() {
        return "Social Media (1080x1920 MP4)";
    }

    @Override
    public void export(Project project, ExportJob job) throws Exception {
        if (project == null) {
            throw new IllegalArgumentException("No project selected for Social export.");
        }
        job.setProgress(40);
        job.setProgress(80);
        job.setOutputSummary("Exported Vertical MP4 (1080x1920, 9:16, 30fps, H.264) for [" + project.getTitle() + "]");
    }
}