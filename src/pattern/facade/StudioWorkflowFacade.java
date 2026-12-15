package pattern.facade;

import model.ExportJob;
import model.Project;
import pattern.observer.StudioEventManager;
import pattern.singleton.ProjectSessionManager;
import pattern.strategy.SocialExportStrategy;
import service.AssetImportService;
import service.ExportService;
import service.ProjectService;

public class StudioWorkflowFacade {

    private final ProjectService projectService;
    private final AssetImportService assetImportService;
    private final ExportService exportService;
    private final StudioEventManager eventManager;

    public StudioWorkflowFacade(
            ProjectService projectService,
            AssetImportService assetImportService,
            ExportService exportService,
            StudioEventManager eventManager) {
        this.projectService = projectService;
        this.assetImportService = assetImportService;
        this.exportService = exportService;
        this.eventManager = eventManager;
    }

    // One-click workflow: Set Active Session -> Save Snapshot Version -> Export Social Package -> Notify Observers
    public String quickPackageForSocial(Project project) {
        if (project == null) {
            throw new IllegalArgumentException("Please select a project first.");
        }

        // 1. Activate project in Singleton session
        ProjectSessionManager.getInstance().setActiveProject(project);

        // 2. Save automatic snapshot version
        int nextVer = project.getVersions().size() + 1;
        String verLabel = "v" + nextVer + ".0";
        projectService.addNewVersion(
                project.getProjectId(),
                verLabel,
                "Auto-snapshot via StudioWorkflowFacade"
        );

        // 3. Switch Strategy to Social and run Export
        exportService.setStrategy(new SocialExportStrategy());
        ExportJob job = exportService.exportProject(project);

        int assetCount = assetImportService.listAssets(project.getProjectId()).size();
        String summary = "Saved " + verLabel + " | Assets: " + assetCount + " | " + job.getOutputSummary();

        // 4. Broadcast event to all Observers
        if (eventManager != null) {
            eventManager.notifyObservers("FACADE_SOCIAL_PACKAGE", project, summary);
        }

        return summary;
    }
}