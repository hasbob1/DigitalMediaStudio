package service;

import model.*;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import java.util.*;

public class ProjectService {
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private final List<User> users = new ArrayList<>();
    private final ProjectTemplateRegistry templateRegistry = new ProjectTemplateRegistry();

    public ProjectService() {
        seedDemoData();
    }

    private void seedDemoData() {
        User u1 = new User("USR-1", "Ola (Creator)", Role.CREATOR);
        User u2 = new User("USR-2", "Ahmed (Reviewer)", Role.REVIEWER);
        User u3 = new User("USR-3", "Mona (Publisher)", Role.PUBLISHER);
        users.addAll(Arrays.asList(u1, u2, u3));
        ProjectSessionManager.getInstance().setCurrentUser(u1);
        Project p1 = createProject("Product Launch Promo", ProjectVisibility.TEAM);
        Project p2 = createFromTemplate("SOCIAL", "Instagram Reels Ad");
        ProjectSessionManager.getInstance().setActiveProject(p1);
    }

    public List<User> getAllUsers() {
        return users;
    }

    public Project createProject(String title, ProjectVisibility visibility) {
        User current = ProjectSessionManager.getInstance().getCurrentUser();
        String ownerId = (current != null) ? current.getUserId() : "USR-1";
        String id = "PRJ-" + UUID.randomUUID().toString().substring(0, 6);
        Project project = new Project(id, title, ownerId, visibility);
        projects.put(id, project);
        return project;
    }

    public Project createFromTemplate(String templateKey, String customTitle) {
        Project cloned = templateRegistry.getClone(templateKey);
        if (customTitle != null && !customTitle.isBlank()) {
            cloned.setTitle(customTitle);
        }
        User current = ProjectSessionManager.getInstance().getCurrentUser();
        if (current != null) {
            cloned.setOwnerId(current.getUserId());
        }
        projects.put(cloned.getProjectId(), cloned);
        return cloned;
    }

    public Project duplicateProject(String projectId) {
        Project original = projects.get(projectId);
        if (original == null) {
            throw new IllegalArgumentException("Project not found: " + projectId);
        }
        Project copy = original.clone();
        projects.put(copy.getProjectId(), copy);
        return copy;
    }

    public Project getProject(String projectId) {
        return projects.get(projectId);
    }

    public List<Project> listAllProjects() {
        return new ArrayList<>(projects.values());
    }

    public void addNewVersion(String projectId, String label, String notes) {
        Project p = projects.get(projectId);
        if (p != null) {
            String verId = "VER-" + UUID.randomUUID().toString().substring(0, 5);
            p.getVersions().add(new ProjectVersion(verId, label, notes));
        }
    }
}