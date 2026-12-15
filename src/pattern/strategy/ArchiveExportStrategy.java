package pattern.strategy;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;

import model.ExportJob;
import model.Project;

public class ArchiveExportStrategy implements ExportStrategy {

    @Override
    public String getPresetName() {
        return "Master Archive (4K Lossless ZIP)";
    }

    @Override
    public void export(Project project, ExportJob job) throws Exception {
        if (project == null) {
            throw new IllegalArgumentException("No project selected for Archive export.");
        }
        job.setProgress(30);
        job.setProgress(75);
        job.setOutputSummary("Exported Master Archive Bundle (3840x2160 ProRes + Project Assets ZIP) for [" + project.getTitle() + "]");
    }
}