package service;

import model.ExportJob;
import model.JobStatus;
import model.Project;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import java.util.ArrayList;
import java.util.List;

public class ExportService {

    private ExportStrategy strategy;
    private final List<ExportJob> exportJobs;

    public ExportService() {
        this.strategy = new WebExportStrategy();
        this.exportJobs = new ArrayList<>();
    }

    public void setStrategy(ExportStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Export strategy cannot be null.");
        }
        this.strategy = strategy;
    }

    public ExportStrategy getStrategy() {
        return strategy;
    }

    public ExportJob exportProject(Project project) {
        String projectId = (project != null) ? project.getProjectId() : "UNKNOWN";
        ExportJob job = new ExportJob(projectId, strategy.getPresetName());
        exportJobs.add(job);

        try {
            job.setStatus(JobStatus.RUNNING);
            job.setProgress(10);

            strategy.export(project, job);

            job.setProgress(100);
            job.setStatus(JobStatus.COMPLETED);
        } catch (Exception e) {
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(e.getMessage() != null ? e.getMessage() : "Export failed.");
        }

        return job;
    }

    public ExportJob exportProject(Project project, ExportStrategy customStrategy) {
        setStrategy(customStrategy);
        return exportProject(project);
    }

    public List<ExportJob> getAllJobs() {
        return new ArrayList<>(exportJobs);
    }

    public List<ExportJob> getJobsForProject(String projectId) {
        List<ExportJob> result = new ArrayList<>();
        for (ExportJob job : exportJobs) {
            if (job.getProjectId().equals(projectId)) {
                result.add(job);
            }
        }
        return result;
    }
}