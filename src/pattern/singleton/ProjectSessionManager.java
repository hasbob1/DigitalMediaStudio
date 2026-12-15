package pattern.singleton;

import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Project;
import model.User;

public class
ProjectSessionManager {
    private static ProjectSessionManager instance;
    private User currentUser;
    private Project activeProject;

    private ProjectSessionManager() {
    }

    public static synchronized ProjectSessionManager getInstance() {
        if (instance == null) {
            instance = new ProjectSessionManager();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public Project getActiveProject() {
        return activeProject;
    }

    public void setActiveProject(Project activeProject) {
        this.activeProject = activeProject;
    }
}