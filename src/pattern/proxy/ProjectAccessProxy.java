
package pattern.proxy;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.strategy.*;

import model.Project;
import model.User;
import model.Role;
import model.ReviewStatus;

import service.ReviewOperations;
import service.ProjectService;

/*
 * ProjectAccessProxy
 * El class da howa el Proxy fel Proxy Design Pattern.
 * Bycheck el user permissions abl ma yesma7
 * lel user yenafez ay operation.
 * Ba3d ma yet2aked en el user authorized,
 * byfawwed el operation lel Real Subject.
 */

public class ProjectAccessProxy implements ReviewOperations {

    private final ReviewOperations realSubject;
    private final ProjectService projectService;

    public ProjectAccessProxy(
            ReviewOperations realSubject,
            ProjectService projectService) {

        this.realSubject = realSubject;
        this.projectService = projectService;
    }

    // Check user permissions
    public boolean authorize(
            String action,
            User user,
            Project project) {

        if (user == null) {
            throw new SecurityException("User must be logged in");
        }

        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }

        switch (action.toLowerCase()) {

            case "submit":
                if (user.getRole() == Role.CREATOR &&
                    user.getUserId().equals(project.getOwnerId())) {
                    return true;
                }
                break;

            case "approve":
            case "reject":
                if (user.getRole() == Role.REVIEWER) {
                    return true;
                }
                break;

            case "publish":
                if (user.getRole() == Role.PUBLISHER &&
                    "Approved".equalsIgnoreCase(project.getStatus())) {
                    return true;
                }
                break;

            default:
                throw new IllegalArgumentException(
                    "Unknown action: " + action
                );
        }

        throw new SecurityException(
            "You are not authorized to perform: " + action
        );
    }

    // Creator submits the project
    @Override
    public void submit(String projectId) {

        Project project = projectService.getProject(projectId);
        User user = ProjectSessionManager.getInstance().getCurrentUser();

        authorize("submit", user, project);

        realSubject.submit(projectId);
    }

    // Reviewer approves the project
    @Override
    public void approve(String projectId, String comment) {

        Project project = projectService.getProject(projectId);
        User user = ProjectSessionManager.getInstance().getCurrentUser();

        authorize("approve", user, project);

        realSubject.approve(projectId, comment);
    }

    // Reviewer rejects the project
    @Override
    public void reject(String projectId, String comment) {

        Project project = projectService.getProject(projectId);
        User user = ProjectSessionManager.getInstance().getCurrentUser();

        authorize("reject", user, project);

        realSubject.reject(projectId, comment);
    }

    // Publisher publishes an approved project
    @Override
    public void publish(String projectId) {

        Project project = projectService.getProject(projectId);
        User user = ProjectSessionManager.getInstance().getCurrentUser();

        authorize("publish", user, project);

        realSubject.publish(projectId);
    }

    // Get project review status
    @Override
    public ReviewStatus getReviewStatus(String projectId) {

        return realSubject.getReviewStatus(projectId);
    }
}
