# Composition Domain Model — Member 3

## Purpose

The composition domain model represents the hierarchical structure of a digital media editing project. It separates timeline data from the graphical user interface and rendering implementations.

## UML Class Diagram

```mermaid
classDiagram
direction TB

class Composition {
    -String id
    -String projectId
    -List~Scene~ scenes
    +getId() String
    +getProjectId() String
    +getScenes() List~Scene~
    +addScene(Scene scene) void
    +removeScene(String sceneId) boolean
    +findScene(String sceneId) Scene
}

class Scene {
    -String id
    -String name
    -List~Track~ tracks
    +getId() String
    +getName() String
    +setName(String name) void
    +getTracks() List~Track~
    +addTrack(Track track) void
    +removeTrack(String trackId) boolean
    +findTrack(String trackId) Track
}

class Track {
    -String id
    -String name
    -List~Layer~ layers
    +getId() String
    +getName() String
    +setName(String name) void
    +getLayers() List~Layer~
    +addLayer(Layer layer) void
    +removeLayer(String layerId) boolean
    +findLayer(String layerId) Layer
    +reorderLayer(String layerId, int newIndex) void
}

class Layer {
    -String id
    -String name
    -boolean enabled
    -List~Clip~ clips
    +getId() String
    +getName() String
    +setName(String name) void
    +isEnabled() boolean
    +setEnabled(boolean enabled) void
    +getClips() List~Clip~
    +addClip(Clip clip) void
    +removeClip(String clipId) boolean
    +findClip(String clipId) Clip
}

class Clip {
    <<abstract>>
    -String id
    -String assetId
    -AssetType type
    -double startTime
    -double sourceOffset
    -double duration
    #Renderer renderer
    +getId() String
    +getAssetId() String
    +getType() AssetType
    +getStartTime() double
    +setStartTime(double startTime) void
    +getSourceOffset() double
    +setSourceOffset(double sourceOffset) void
    +getDuration() double
    +setDuration(double duration) void
    +getEndTime() double
    +getRenderer() Renderer
    +setRenderer(Renderer renderer) void
    +render()* String
}

Composition "1" *-- "0..*" Scene : contains
Scene "1" *-- "0..*" Track : contains
Track "1" *-- "0..*" Layer : contains
Layer "1" *-- "0..*" Clip : contains
```

## Class Responsibilities

| Class | Responsibility |
|---|---|
| Composition | Maintains the scenes associated with a project ID. |
| Scene | Groups related tracks. |
| Track | Maintains an ordered collection of layers. |
| Layer | Contains clips and controls whether they participate in rendering. |
| Clip | Represents a media asset instance with independent timing and rendering behavior. |

## Relationships and Multiplicity

- One composition contains zero or more scenes.
- One scene contains zero or more tracks.
- One track contains zero or more layers.
- One layer contains zero or more clips.

The composition relationships describe the intended ownership hierarchy. CompositionService manages normal hierarchy operations, including moving clips between layers.

## Identification and Encapsulation

Each domain object has a unique UUID-based identifier.

Collection getters return unmodifiable views, preventing callers from directly modifying the underlying lists.

The models expose controlled methods for adding, removing, finding and updating their elements.

CompositionService coordinates these operations and performs project ownership, timing and overlap validation.

## Clip Timing

All timing values are measured in seconds.

- startTime: Position of the clip on the timeline.
- sourceOffset: Starting position within the original media asset.
- duration: Length of the selected media segment.
- endTime: Calculated as startTime + duration.

Moving a clip changes its timeline position. Trimming a clip changes its source offset and duration.

Neither operation changes the clip identifier or original asset identifier.

## Layer Management

Layers can be reordered within their parent track.

Disabling a layer preserves its clips and timing information but excludes those clips from composition rendering.

Removing a layer removes it from the composition hierarchy without deleting the original imported assets.

## Integration

Composition references its associated project through projectId.

Clip references its original imported asset through assetId.

These identifiers allow Member 3 to integrate with the existing project and asset services without duplicating their domain models.

The Clip class also participates in the Bridge design pattern, documented separately in bridge-uml.md.

## Scope and Limitations

Composition data is maintained in memory.

The ownership relationships represent the intended service-managed hierarchy rather than exclusive ownership enforced by Java itself.

The current asset metadata does not provide a numeric source duration for validating the maximum possible trim range.

Rendering is simulated, and persistent project storage is outside this module's implementation scope.