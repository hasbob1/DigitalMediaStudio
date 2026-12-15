
package test;

import model.*;
import service.*;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

/*
 * ReviewPublishTest
 * El test da bycheck el full Review Workflow.
 * Creator -> Submit
 * Reviewer -> Approve
 * Publisher -> Publish
 * We bycheck en ay role ghalat yetmana3.
 */

public class ReviewPublishTest {

    public static void main(String[] args) {

        ProjectService projectService = new ProjectService();

        ReviewService realSubject =
            new ReviewService(projectService);

        ReviewOperations proxy =
            new ProjectAccessProxy(realSubject, projectService);

        Project project =
            ProjectSessionManager.getInstance().getActiveProject();

        User creator = projectService.getAllUsers().get(0);
        User reviewer = projectService.getAllUsers().get(1);
        User publisher = projectService.getAllUsers().get(2);

        // Step 1: Creator submits project
        ProjectSessionManager.getInstance().setCurrentUser(creator);

        proxy.submit(project.getProjectId());

        System.out.println("After Submit: " + project.getStatus());

        // Step 2: Reviewer approves project
        ProjectSessionManager.getInstance().setCurrentUser(reviewer);

        proxy.approve(project.getProjectId(), "Looks good!");

        System.out.println("After Approve: " + project.getStatus());

        // Step 3: Creator tries to publish (should fail)
        ProjectSessionManager.getInstance().setCurrentUser(creator);

        try {
            proxy.publish(project.getProjectId());
            System.out.println("ERROR: Creator should not publish!");
        } catch (SecurityException e) {
            System.out.println("Creator Publish: BLOCKED (Correct)");
        }

        // Step 4: Publisher publishes project
        ProjectSessionManager.getInstance().setCurrentUser(publisher);

        proxy.publish(project.getProjectId());

        System.out.println("After Publish: " + project.getStatus());

        // Step 5: Print review history
        System.out.println(
            "Review History Size: " +
            realSubject.getReviewHistory(project.getProjectId()).size()
        );
    }
}
