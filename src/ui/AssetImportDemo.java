package ui;

import model.Asset;
import model.Project;
import model.ProjectVisibility;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;
import service.AssetImportService;
import service.ProjectService;

import java.util.List;

public class AssetImportDemo {
    public static void main(String[] args) {
        ProjectService projectService = new ProjectService();
        AssetImportService importService = new AssetImportService(projectService);

        Project activeProject = ProjectSessionManager.getInstance().getActiveProject();
        if (activeProject == null) {
            activeProject = projectService.createProject("Media Studio Demo", ProjectVisibility.TEAM);
            ProjectSessionManager.getInstance().setActiveProject(activeProject);
        }

        System.out.println("Active Project: " + activeProject.getTitle() + " (" + activeProject.getProjectId() + ")");

        String[] sampleFiles = {
                "assets/banner.png",
                "assets/voiceover.mp3",
                "assets/intro.mp4",
                "assets/script.txt"
        };

        for (String file : sampleFiles) {
            try {
                Asset imported = importService.importToActiveProject(file);
                System.out.println("Imported -> " + imported);
            } catch (Exception ex) {
                System.out.println("Failed [" + file + "] -> " + ex.getMessage());
            }
        }

        List<Asset> projectAssets = importService.listAssets(activeProject.getProjectId());
        System.out.println("Total assets in project: " + projectAssets.size());
    }
}