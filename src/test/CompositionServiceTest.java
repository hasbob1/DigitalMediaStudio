
package test;

import model.*;
import service.*;
import pattern.bridge.*;

import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

public class CompositionServiceTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {

        // ==========================================
        // 1. SETUP
        // ==========================================

        ProjectService projectService =
                new ProjectService();

        AssetImportService assetService =
                new AssetImportService(projectService);

        CompositionService service =
                new CompositionService(
                        projectService, assetService);

        Project project = projectService.createProject(
                "Timeline Test Project",
                ProjectVisibility.TEAM);

        Project otherProject = projectService.createProject(
                "Other Test Project",
                ProjectVisibility.TEAM);

        String projectId = project.getProjectId();
        String otherProjectId = otherProject.getProjectId();

        Path videoFile = Files.createTempFile(
                "timeline-video-", ".mp4");

        Path audioFile = Files.createTempFile(
                "timeline-audio-", ".mp3");

        try {

            Asset video = assetService.importAsset(
                    projectId, videoFile.toString());

            Asset audio = assetService.importAsset(
                    projectId, audioFile.toString());

            Asset foreignAsset = assetService.importAsset(
                    otherProjectId, videoFile.toString());

            // ======================================
            // 2. COMPOSITION TESTS
            // ======================================

            Composition composition =
                    service.getComposition(projectId);

            check(composition != null,
                    "Composition created");

            check(composition ==
                    service.getComposition(projectId),
                    "Same composition returned");

            check(projectId.equals(
                    composition.getProjectId()),
                    "Correct project association");

            check(composition !=
                    service.getComposition(otherProjectId),
                    "Projects have separate compositions");

            expectFailure(
                    () -> service.getComposition("INVALID"),
                    "Invalid project rejected");

            // ======================================
            // 3. HIERARCHY TESTS
            // ======================================

            Scene scene = service.addScene(
                    projectId, "Main Scene");

            check(composition.getScenes().contains(scene),
                    "Scene added");

            Track track = service.addTrack(
                    projectId,
                    scene.getId(),
                    "Media Track");

            check(scene.getTracks().contains(track),
                    "Track added");

            Layer videoLayer = service.addLayer(
                    projectId,
                    track.getId(),
                    "Video Layer");

            Layer audioLayer = service.addLayer(
                    projectId,
                    track.getId(),
                    "Audio Layer");

            check(track.getLayers().size() == 2,
                    "Layers added");

            expectFailure(
                    () -> service.addScene(projectId, ""),
                    "Empty scene name rejected");

            expectFailure(
                    () -> service.findLayer(
                            otherProjectId,
                            videoLayer.getId()),
                    "Cross-project layer access rejected");

            // ======================================
            // 4. ADD CLIP TESTS
            // ======================================

            Clip videoClip = service.addClip(
                    projectId,
                    videoLayer.getId(),
                    video.getId(),
                    0, 10);

            check(videoClip instanceof VideoClip,
                    "Video asset creates VideoClip");

            check(videoLayer.getClips().contains(videoClip),
                    "Video clip added to layer");

            Clip audioClip = service.addClip(
                    projectId,
                    audioLayer.getId(),
                    audio.getId(),
                    0, 15);

            check(audioClip instanceof AudioClip,
                    "Audio asset creates AudioClip");

            check(audioClip.getStartTime()
                    == videoClip.getStartTime(),
                    "Simultaneous clips allowed across layers");

            check(videoClip.getAssetId().equals(video.getId()),
                    "Original asset reference preserved");

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            "INVALID-ASSET",
                            20, 5),
                    "Unknown asset rejected");

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            foreignAsset.getId(),
                            20, 5),
                    "Foreign project asset rejected");

            // ======================================
            // 5. TIMING VALIDATION
            // ======================================

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            video.getId(),
                            -1, 5),
                    "Negative start time rejected");

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            video.getId(),
                            20, 0),
                    "Zero duration rejected");

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            video.getId(),
                            20, -5),
                    "Negative duration rejected");

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            video.getId(),
                            Double.NaN, 5),
                    "NaN timing rejected");

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            video.getId(),
                            20, Double.POSITIVE_INFINITY),
                    "Infinite duration rejected");

            // ======================================
            // 6. OVERLAP TESTS
            // ======================================

            expectFailure(
                    () -> service.addClip(
                            projectId,
                            videoLayer.getId(),
                            video.getId(),
                            5, 10),
                    "Same-layer overlap rejected");

            Clip secondVideo = service.addClip(
                    projectId,
                    videoLayer.getId(),
                    video.getId(),
                    10, 5);

            check(secondVideo.getStartTime()
                    == videoClip.getEndTime(),
                    "Adjacent clips allowed");

            check(!secondVideo.getId().equals(
                    videoClip.getId()),
                    "Same asset can create distinct clips");

            // ======================================
            // 7. MOVE CLIP TESTS
            // ======================================

            service.moveClip(
                    projectId,
                    secondVideo.getId(),
                    20);

            check(secondVideo.getStartTime() == 20,
                    "Clip moved within layer");

            expectFailure(
                    () -> service.moveClip(
                            projectId,
                            secondVideo.getId(),
                            5),
                    "Overlapping move rejected");

            check(secondVideo.getStartTime() == 20,
                    "Failed move preserves original position");

            expectFailure(
                    () -> service.moveClip(
                            projectId,
                            secondVideo.getId(),
                            audioLayer.getId(),
                            5),
                    "Overlapping cross-layer move rejected");

            check(videoLayer.getClips().contains(secondVideo),
                    "Failed cross-layer move preserves layer");

            service.moveClip(
                    projectId,
                    secondVideo.getId(),
                    audioLayer.getId(),
                    20);

            check(!videoLayer.getClips().contains(secondVideo),
                    "Clip removed from source layer");

            check(audioLayer.getClips().contains(secondVideo),
                    "Clip added to destination layer");

            check(service.findClip(
                    projectId, secondVideo.getId())
                    == secondVideo,
                    "Clip identity preserved after move");

            // ======================================
            // 8. TRIM TESTS
            // ======================================

            service.trimClip(
                    projectId,
                    videoClip.getId(),
                    2, 6);

            check(videoClip.getSourceOffset() == 2,
                    "Source offset updated");

            check(videoClip.getDuration() == 6,
                    "Clip duration updated");

            check(videoClip.getEndTime() == 6,
                    "End time recalculated");

            expectFailure(
                    () -> service.trimClip(
                            projectId,
                            videoClip.getId(),
                            -2, 5),
                    "Negative source offset rejected");

            expectFailure(
                    () -> service.trimClip(
                            projectId,
                            videoClip.getId(),
                            0, 0),
                    "Invalid trim duration rejected");

            expectFailure(
                    () -> service.trimClip(
                            projectId,
                            audioClip.getId(),
                            0, 25),
                    "Overlapping trim rejected");

            check(audioClip.getDuration() == 15,
                    "Failed trim preserves duration");

            check(videoClip.getSourceOffset() == 2
                    && videoClip.getDuration() == 6,
                    "Failed trim preserves clip state");

            // ======================================
            // 9. LAYER REORDERING
            // ======================================

            service.reorderLayer(
                    projectId,
                    track.getId(),
                    audioLayer.getId(),
                    0);

            check(track.getLayers().get(0) == audioLayer,
                    "Layer reordered successfully");

            expectFailure(
                    () -> service.reorderLayer(
                            projectId,
                            track.getId(),
                            audioLayer.getId(),
                            99),
                    "Invalid layer index rejected");

            // ======================================
            // 10. ENABLE / DISABLE AND RENDER
            // ======================================

            service.setLayerEnabled(
                    projectId,
                    videoLayer.getId(),
                    false);

            check(!videoLayer.isEnabled(),
                    "Layer disabled");

            check(videoLayer.getClips().contains(videoClip),
                    "Disabled layer preserves clips");

            List<String> results =
                    service.renderComposition(projectId);

            check(results.size() == 2,
                    "Disabled layer excluded from rendering");

            check(results.stream().noneMatch(
                    result -> result.startsWith(
                            "Video clip rendering")
                            && result.contains(
                                    "Timeline start: 0.0s")),
                    "Disabled video clip not rendered");

            service.setLayerEnabled(
                    projectId,
                    videoLayer.getId(),
                    true);

            check(videoLayer.isEnabled(),
                    "Layer enabled again");

            check(service.renderComposition(projectId)
                    .size() == 3,
                    "All enabled clips rendered");

            // ======================================
            // 11. BRIDGE INTEGRATION
            // ======================================

            service.setClipRenderer(
                    projectId,
                    videoClip.getId(),
                    new MockRenderer());

            check(service.renderClip(
                    projectId, videoClip.getId())
                    .contains("[MOCK RENDER]"),
                    "Mock renderer selected through service");

            service.setClipRenderer(
                    projectId,
                    videoClip.getId(),
                    new PreviewRenderer());

            check(service.renderClip(
                    projectId, videoClip.getId())
                    .contains("[TIMELINE PREVIEW]"),
                    "Preview renderer selected through service");

            // ======================================
            // 12. MEMBER 4 INTEGRATION
            // ======================================

            ClipLookup lookup = service;

            check(lookup.findAsset(videoClip.getId()) == video,
                    "ClipLookup resolves original asset");

            check(lookup.findAsset(audioClip.getId()) == audio,
                    "ClipLookup resolves audio asset");

            check(lookup.findAsset("INVALID-CLIP") == null,
                    "Unknown clip lookup returns null");

            expectFailure(
                    () -> service.findClip(
                            otherProjectId,
                            videoClip.getId()),
                    "Cross-project clip access rejected");

            // ======================================
            // 13. REMOVAL TESTS
            // ======================================

            service.removeClip(
                    projectId, videoClip.getId());

            check(videoLayer.getClips().isEmpty(),
                    "Clip removed successfully");

            check(lookup.findAsset(videoClip.getId()) == null,
                    "Removed clip no longer resolves");

            check(assetService.getAsset(video.getId()) == video,
                    "Removing clip preserves original asset");

            expectFailure(
                    () -> service.removeClip(
                            projectId, videoClip.getId()),
                    "Removing unknown clip rejected");

            service.removeLayer(
                    projectId,
                    track.getId(),
                    audioLayer.getId());

            check(track.getLayers().size() == 1,
                    "Layer removed");

            check(lookup.findAsset(audioClip.getId()) == null,
                    "Removed layer clips no longer resolve");

            service.removeTrack(
                    projectId,
                    scene.getId(),
                    track.getId());

            check(scene.getTracks().isEmpty(),
                    "Track removed");

            service.removeScene(
                    projectId,
                    scene.getId());

            check(composition.getScenes().isEmpty(),
                    "Scene removed");

            // ======================================
            // 14. FINAL RESULTS
            // ======================================

            System.out.println();
            System.out.println("==============================");
            System.out.println("ALL COMPOSITION TESTS PASSED.");
            System.out.println("Total checks passed: " + passed);
            System.out.println("==============================");

        } finally {

            Files.deleteIfExists(videoFile);
            Files.deleteIfExists(audioFile);
        }
    }

    private static void check(
            boolean condition, String description) {

        if (!condition) {
            throw new AssertionError(
                    "FAIL: " + description);
        }

        passed++;

        System.out.println("PASS: " + description);
    }

    private static void expectFailure(
            Runnable operation, String description) {

        try {

            operation.run();

        } catch (IllegalArgumentException e) {

            passed++;

            System.out.println("PASS: " + description);

            return;
        }

        throw new AssertionError(
                "FAIL: " + description);
    }
}
