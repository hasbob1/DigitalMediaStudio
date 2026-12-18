package test;

import model.Asset;
import model.Clip;
import model.Edit;
import model.Layer;
import model.MediaState;
import model.Project;
import model.ProjectVisibility;
import model.Scene;
import model.Track;

import service.AssetImportService;
import service.ClipLookup;
import service.CompositionService;
import service.EditService;
import service.ProjectService;

import java.nio.file.Files;
import java.nio.file.Path;

public class EditingIntegrationTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {

        // 1. Initialize shared services

        ProjectService projectService = new ProjectService();

        AssetImportService assetService =
                new AssetImportService(projectService);

        CompositionService compositionService =
                new CompositionService(
                        projectService,
                        assetService);

        EditService editService =
                new EditService(compositionService);

        // 2. Create test projects

        Project project = projectService.createProject(
                "Editing Integration Test",
                ProjectVisibility.TEAM);

        Project otherProject = projectService.createProject(
                "Other Project",
                ProjectVisibility.TEAM);

        String projectId = project.getProjectId();

        // Temporary file for simulated asset importing

        Path imageFile = Files.createTempFile(
                "editing-test-", ".png");

        try {

            // 3. Import one original asset

            Asset asset = assetService.importAsset(
                    projectId,
                    imageFile.toString());

            check(asset != null,
                    "Asset imported successfully");

            // 4. Create composition hierarchy

            Scene scene = compositionService.addScene(
                    projectId,
                    "Test Scene");

            Track track = compositionService.addTrack(
                    projectId,
                    scene.getId(),
                    "Test Track");

            Layer layer = compositionService.addLayer(
                    projectId,
                    track.getId(),
                    "Image Layer");

            // 5. Create two clips using the same asset

            Clip clipA = compositionService.addClip(
                    projectId,
                    layer.getId(),
                    asset.getId(),
                    0,
                    5);

            Clip clipB = compositionService.addClip(
                    projectId,
                    layer.getId(),
                    asset.getId(),
                    5,
                    5);

            check(!clipA.getId().equals(clipB.getId()),
                    "Clips have independent identities");

            check(clipA.getAssetId().equals(
                    clipB.getAssetId()),
                    "Both clips reference the same asset");

            check(compositionService.listClips(
                    projectId).size() == 2,
                    "Both clips returned by listClips");

            check(compositionService.listClips(
                    otherProject.getProjectId()).isEmpty(),
                    "Other project has no timeline clips");

            // 6. Verify ClipLookup integration

            ClipLookup lookup = compositionService;

            check(lookup.findAsset(clipA.getId()) == asset,
                    "Clip A resolves original asset");

            check(lookup.findAsset(clipB.getId()) == asset,
                    "Clip B resolves original asset");

            // 7. Verify initial editing state

            check(editService.getEditStack(
                    clipA.getId()).isEmpty(),
                    "Clip A initially has no effects");

            check(editService.getEditStack(
                    clipB.getId()).isEmpty(),
                    "Clip B initially has no effects");

            MediaState originalB =
                    editService.getResult(clipB.getId());

            // 8. Apply Grayscale to Clip A

            MediaState editedA = editService.applyEdit(
                    projectId,
                    clipA.getId(),
                    new Edit.Grayscale());

            check(editedA != null,
                    "Decorator processes real timeline clip");

            check(editService.getEditStack(
                    clipA.getId()).size() == 1,
                    "Clip A has one effect");

            check(!editedA.filters().isEmpty(),
                    "Grayscale appears in processed state");

            check(editService.getEditStack(
                    clipB.getId()).isEmpty(),
                    "Clip B remains unaffected");

            check(editService.getResult(
                    clipB.getId()).filters().equals(
                    originalB.filters()),
                    "Clip B retains original filters");

            // 9. Apply rotation to Clip B

            MediaState editedB = editService.applyEdit(
                    projectId,
                    clipB.getId(),
                    new Edit.Rotate(90));

            check(editedB.rotation() == 90,
                    "Clip B rotation applied");

            check(editService.getEditStack(
                    clipB.getId()).size() == 1,
                    "Clip B has independent edit stack");

            check(editService.getResult(
                    clipA.getId()).rotation() == 0,
                    "Clip A rotation remains unchanged");

            // 10. Verify undo

            check(editService.undo(projectId),
                    "Undo succeeds");

            check(editService.getEditStack(
                    clipB.getId()).isEmpty(),
                    "Undo removes latest Clip B effect");

            check(editService.getResult(
                    clipB.getId()).rotation() == 0,
                    "Undo restores original rotation");

            check(editService.getEditStack(
                    clipA.getId()).size() == 1,
                    "Undo preserves Clip A effect");

            // 11. Verify redo

            check(editService.redo(projectId),
                    "Redo succeeds");

            check(editService.getResult(
                    clipB.getId()).rotation() == 90,
                    "Redo restores Clip B rotation");

            // 12. Verify project isolation

            expectFailure(() -> editService.applyEdit(
                    otherProject.getProjectId(),
                    clipA.getId(),
                    new Edit.Grayscale()),
                    "Cross-project editing rejected");

            // 13. Reject asset IDs as clip IDs

            expectFailure(() -> editService.getResult(
                    asset.getId()),
                    "Asset ID cannot substitute for clip ID");

            // 14. Verify edits survive timeline movement

            compositionService.moveClip(
                    projectId,
                    clipA.getId(),
                    15);

            check(clipA.getStartTime() == 15,
                    "Edited clip moved successfully");

            check(editService.getEditStack(
                    clipA.getId()).size() == 1,
                    "Moving clip preserves editing history");

            // 15. Verify edits survive trimming

            compositionService.trimClip(
                    projectId,
                    clipA.getId(),
                    1,
                    3);

            check(clipA.getDuration() == 3,
                    "Edited clip trimmed successfully");

            check(editService.getEditStack(
                    clipA.getId()).size() == 1,
                    "Trimming clip preserves editing history");

            // 16. Verify clip removal

            compositionService.removeClip(
                    projectId,
                    clipA.getId());

            expectFailure(() -> editService.getResult(
                    clipA.getId()),
                    "Removed clip cannot be edited");

            check(assetService.getAsset(
                    asset.getId()) == asset,
                    "Original asset preserved");

            check(editService.getResult(
                    clipB.getId()).rotation() == 90,
                    "Remaining clip retains its effect");

            check(compositionService.listClips(
                    projectId).size() == 1,
                    "Removed clip excluded from clip list");

            System.out.println();
            System.out.println("==============================");
            System.out.println(
                    "ALL EDITING INTEGRATION TESTS PASSED.");
            System.out.println(
                    "Total checks passed: " + passed);
            System.out.println("==============================");

        } finally {

            Files.deleteIfExists(imageFile);
        }
    }

    private static void check(
            boolean condition,
            String message) {

        if (!condition) {

            throw new AssertionError(
                    "FAILED: " + message);
        }

        passed++;

        System.out.println("PASS: " + message);
    }

    private static void expectFailure(
            Runnable action,
            String message) {

        try {

            action.run();

        } catch (IllegalArgumentException e) {

            passed++;

            System.out.println("PASS: " + message);

            return;
        }

        throw new AssertionError(
                "FAILED: " + message);
    }
}
