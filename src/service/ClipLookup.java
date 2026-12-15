package service;

import model.Asset;

// Temporary contract until the timeline module (Member 3) provides real clips
public interface ClipLookup {
    Asset findAsset(String clipId);
}