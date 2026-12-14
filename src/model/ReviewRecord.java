
package model;

import java.time.LocalDateTime;

public class ReviewRecord {

    private String projectId;
    private String reviewerId;
    private ReviewStatus status;
    private String comment;
    private LocalDateTime reviewDate;

    public ReviewRecord(String projectId, String reviewerId,
                        ReviewStatus status, String comment) {
        this.projectId = projectId;
        this.reviewerId = reviewerId;
        this.status = status;
        this.comment = comment;
        this.reviewDate = LocalDateTime.now();
    }

    public String getProjectId() {
        return projectId;
    }

    public String getReviewerId() {
        return reviewerId;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getReviewDate() {
        return reviewDate;
    }
}
