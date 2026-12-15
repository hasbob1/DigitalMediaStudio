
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
 * ReviewServiceTest
 * El test da bycheck en el ReviewService
 * men 5elal el Proxy.
 * Byet2aked en el Creator ye3mel Submit,
 * we el Reviewer ye3mel Approve.
 */

public class ReviewServiceTest {

    public static void main(String[] args) {

        ProjectService projectService = new ProjectService();

        ReviewService realSubject =
                new ReviewService(projectService);

        ReviewOperations reviewService =
                new ProjectAccessProxy(realSubject, projectService);

        Project project =
                ProjectSessionManager.getInstance().getActiveProject();

        User creator = projectService.getAllUsers().get(0);

        ProjectSessionManager.getInstance().setCurrentUser(creator);

        reviewService.submit(project.getProjectId());

        System.out.println("After Submit: " + project.getStatus());

        User reviewer = projectService.getAllUsers().get(1);

        ProjectSessionManager.getInstance().setCurrentUser(reviewer);

        reviewService.approve(project.getProjectId(), "Looks good!");

        System.out.println("After Approve: " + project.getStatus());

        System.out.println("Review History Size: " +
                realSubject.getReviewHistory(project.getProjectId()).size());
    }
}
