package pattern.strategy;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;

import model.ExportJob;
import model.Project;

public class WebExportStrategy implements ExportStrategy {

    @Override
    public String getPresetName() {
        return "Web Streaming (1920x1080 MP4/WebM)";
    }

    @Override
    public void export(Project project, ExportJob job) throws Exception {
        if (project == null) {
            throw new IllegalArgumentException("No project selected for Web export.");
        }
        job.setProgress(50);
        job.setProgress(90);
        job.setOutputSummary("Exported Web-Optimized HD Stream (1920x1080, 16:9, Fast-Start) for [" + project.getTitle() + "]");
    }
}