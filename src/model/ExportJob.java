
package model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ExportJob {

    private String jobId;
    private String projectId;
    private String exportType;
    private JobStatus status;
    private int progress;
    private String errorMessage;
    private String outputSummary;
    private LocalDateTime createdAt;

    public ExportJob(String projectId, String exportType) {
        this.jobId = "JOB-" + UUID.randomUUID().toString().substring(0, 8);
        this.projectId = projectId;
        this.exportType = exportType;
        this.status = JobStatus.QUEUED;
        this.progress = 0;
        this.errorMessage = "";
        this.outputSummary = "";
        this.createdAt = LocalDateTime.now();
    }

    public String getJobId() {
        return jobId;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getExportType() {
        return exportType;
    }

    public JobStatus getStatus() {
        return status;
    }

    public int getProgress() {
        return progress;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getOutputSummary() {
        return outputSummary;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public void setProgress(int progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("Progress must be between 0 and 100");
        }
        this.progress = progress;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setOutputSummary(String outputSummary) {
        this.outputSummary = outputSummary;
    }
}
