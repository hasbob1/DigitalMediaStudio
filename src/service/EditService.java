package service;

import model.*;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditService {
    private final ClipLookup clips;
    private final Map<String, EditHistory> histories = new HashMap<>();

    public EditService(ClipLookup clips) {
        this.clips = clips;
    }

    public MediaState applyEdit(String projectId, String clipId, Edit edit) {
        Asset asset = requireAsset(clipId);
        if (!asset.getProjectId().equals(projectId)) {
            throw new IllegalArgumentException("Clip does not belong to project: " + projectId);
        }
        // process() validates the edit, so an invalid one never enters the history
        MediaState result = edit.wrap(buildChain(clipId)).process();
        historyOf(projectId).add(clipId, edit);
        return result;
    }

    public boolean undo(String projectId) {
        return historyOf(projectId).undo();
    }

    public boolean redo(String projectId) {
        return historyOf(projectId).redo();
    }

    public List<Edit> getEditStack(String clipId) {
        return historyOf(requireAsset(clipId).getProjectId()).editsFor(clipId);
    }

    public MediaState getResult(String clipId) {
        return buildChain(clipId).process();
    }

    private MediaProcessor buildChain(String clipId) {
        MediaProcessor processor = new BaseMediaProcessor(MediaState.from(requireAsset(clipId)));
        for (Edit edit : getEditStack(clipId)) {
            processor = edit.wrap(processor);
        }
        return processor;
    }

    private Asset requireAsset(String clipId) {
        Asset asset = clips.findAsset(clipId);
        if (asset == null) {
            throw new IllegalArgumentException("Clip not found: " + clipId);
        }
        return asset;
    }

    private EditHistory historyOf(String projectId) {
        return histories.computeIfAbsent(projectId, id -> new EditHistory());
    }
}