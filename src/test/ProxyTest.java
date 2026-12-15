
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
 * ProxyTest
 * El test da bycheck en el Proxy Design Pattern.
 * Byet2aked en el Proxy byesma7 lel users
 * elly 3andhom permissions.
 * We bymana3 el users elly malhomsh permissions.
 */

public class ProxyTest {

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

        // Creator submits the project
        ProjectSessionManager.getInstance().setCurrentUser(creator);

        proxy.submit(project.getProjectId());

        System.out.println("Creator Submit: " + project.getStatus());

        // Creator tries to approve
        try {

            proxy.approve(project.getProjectId(), "Trying to approve");

            System.out.println("ERROR: Creator should not approve!");

        } catch (SecurityException e) {

            System.out.println("Creator Approve: BLOCKED (Correct)");
        }

        // Reviewer approves the project
        ProjectSessionManager.getInstance().setCurrentUser(reviewer);

        proxy.approve(project.getProjectId(), "Looks good!");

        System.out.println("Reviewer Approve: " + project.getStatus());
    }
}
