
package service;

import model.*;
import java.util.*;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

/*
 * ReviewService
 * El class da howa el Real Subject fel Proxy Pattern.
 * Mas2ool 3an tanfeez el review operations.
 * El Creator ye2dar ye3mel Submit.
 * El Reviewer ye2dar ye3mel Approve aw Reject.
 * El Publisher ye2dar ye3mel Publish ba3d el Approval.
 * Kaman bysagel kol review fel review history.
 */

public class ReviewService implements ReviewOperations {

    private final ProjectService projectService;
    private final List<ReviewRecord> reviewHistory = new ArrayList<>();

    public ReviewService(ProjectService projectService) {
        this.projectService = projectService;
    }

    // Creator submits the project for review
    @Override
    public void submit(String projectId) {

        Project project = projectService.getProject(projectId);

        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }

        if (!"Draft".equalsIgnoreCase(project.getStatus()) &&
            !"Rejected".equalsIgnoreCase(project.getStatus())) {
            throw new IllegalStateException(
                "Project cannot be submitted now"
            );
        }

        project.setStatus("Submitted");
    }

    // Reviewer approves the project
    @Override
    public void approve(String projectId, String comment) {

        Project project = projectService.getProject(projectId);

        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }

        if (!"Submitted".equalsIgnoreCase(project.getStatus())) {
            throw new IllegalStateException(
                "Project must be submitted first"
            );
        }

        project.setStatus("Approved");

        User currentUser =
            ProjectSessionManager.getInstance().getCurrentUser();

        reviewHistory.add(
            new ReviewRecord(
                projectId,
                currentUser.getUserId(),
                ReviewStatus.APPROVED,
                comment
            )
        );
    }

    // Reviewer rejects the project
    @Override
    public void reject(String projectId, String comment) {

        Project project = projectService.getProject(projectId);

        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }

        if (!"Submitted".equalsIgnoreCase(project.getStatus())) {
            throw new IllegalStateException(
                "Project must be submitted first"
            );
        }

        project.setStatus("Rejected");

        User currentUser =
            ProjectSessionManager.getInstance().getCurrentUser();

        reviewHistory.add(
            new ReviewRecord(
                projectId,
                currentUser.getUserId(),
                ReviewStatus.REJECTED,
                comment
            )
        );
    }

    // Publisher publishes an approved project
    @Override
    public void publish(String projectId) {

        Project project = projectService.getProject(projectId);

        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }

        if (!"Approved".equalsIgnoreCase(project.getStatus())) {
            throw new IllegalStateException(
                "Project must be approved before publishing"
            );
        }

        project.setStatus("Published");
    }

    // Get the current review status
    @Override
    public ReviewStatus getReviewStatus(String projectId) {

        Project project = projectService.getProject(projectId);

        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }

        return ReviewStatus.valueOf(
            project.getStatus().toUpperCase()
        );
    }

    // Get all review records for a specific project
    public List<ReviewRecord> getReviewHistory(String projectId) {

        List<ReviewRecord> result = new ArrayList<>();

        for (ReviewRecord record : reviewHistory) {

            if (record.getProjectId().equals(projectId)) {
                result.add(record);
            }
        }

        return result;
    }
}
