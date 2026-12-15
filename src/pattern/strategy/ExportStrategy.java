package pattern.strategy;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;

import model.ExportJob;
import model.Project;

public interface ExportStrategy {
    String getPresetName();
    void export(Project project, ExportJob job) throws Exception;
}