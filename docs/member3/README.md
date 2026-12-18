# Member 3 — Timeline, Tracks, Layers & Composition

## 1. Module Overview

The Timeline and Composition module provides the hierarchical structure and management operations required to organize media clips within a digital media editing project.

The module allows users to construct compositions, organize scenes and tracks, manage layers, manipulate clip timing and switch rendering implementations dynamically.

**Assigned design pattern:** Bridge — Structural Design Pattern.

## 2. Implemented Features

### Composition Management

- Project-specific compositions.
- Creation and removal of scenes.
- Creation and removal of tracks.
- Creation and removal of layers.
- Creation and removal of clips.
- Nested composition hierarchy.
- Unique identifiers for all timeline elements.

### Timeline Operations

- Move clips within the same layer.
- Move clips between layers.
- Trim clip duration and source offset.
- Reorder layers within tracks.
- Enable and disable layers.
- Validate timing values.
- Prevent overlapping clips within the same layer.
- Preserve original imported assets when removing clips.

### Graphical User Interface

- Interactive composition tree.
- Selected-element inspector.
- Composition management toolbar.
- Clip timing and layer management controls.
- Graphical timeline with automatic time scaling.
- Color-coded media types.
- Visual representation of disabled layers.
- Renderer selection and simulated rendering output.

### Bridge Design Pattern

- Four concrete clip types.
- Two interchangeable rendering implementations.
- Runtime renderer switching.
- Individual clip rendering.
- Complete composition rendering.
- Exclusion of disabled layers from rendering.

## 3. Module Architecture

```mermaid
flowchart TD
    Workspace["WorkspaceFrame"]
    Panel["TimelinePanel"]
    Canvas["TimelineCanvas"]
    Service["CompositionService"]
    ProjectService["ProjectService"]
    AssetService["AssetImportService"]
    EditService["EditService"]
    Lookup["ClipLookup"]
    Models["Composition Domain Models"]
    Clip["Clip Abstraction"]
    Renderer["Renderer Interface"]
    Mock["MockRenderer"]
    Preview["PreviewRenderer"]

    Workspace --> Panel
    Panel --> Canvas
    Panel --> Service
    Panel --> AssetService
    Canvas --> Service
    Canvas --> AssetService
    Service --> ProjectService
    Service --> AssetService
    Service --> Models
    Models --> Clip
    Clip --> Renderer
    Mock -. implements .-> Renderer
    Preview -. implements .-> Renderer
    EditService --> Lookup
    Service -. implements .-> Lookup
```

The module separates presentation, business logic, domain data and rendering behavior.

TimelinePanel provides user interaction, while TimelineCanvas displays the graphical timeline.

CompositionService coordinates composition operations and validation.

Domain models maintain timeline state independently of the graphical user interface.

Rendering behavior is delegated through the Renderer interface.

## 4. Source File Organization

| Package | Files |
|---|---|
| model | Composition.java, Scene.java, Track.java, Layer.java, Clip.java |
| pattern.bridge | Renderer.java, MockRenderer.java, PreviewRenderer.java, VideoClip.java, AudioClip.java, ImageClip.java, TextClip.java |
| service | CompositionService.java |
| ui | TimelinePanel.java, TimelineCanvas.java |
| test | BridgeTest.java, CompositionServiceTest.java, EditingIntegrationTest.java |

Necessary integration changes were also made to WorkspaceFrame.java and EditingPanel.java to connect the timeline module with the existing application and editing services.

## 5. Composition Domain Model

The composition hierarchy follows this structure:

```text
Composition
└── Scene
    └── Track
        └── Layer
            └── Clip
```

Each parent can contain multiple children.

A composition belongs to a project through its projectId.

A clip references an imported asset through its assetId.

Every clip maintains independent timing and rendering properties, allowing multiple clips to reference the same original asset.

See [Composition Domain UML](composition-uml.md) for the detailed class diagram.

## 6. CompositionService

CompositionService acts as the central coordinator for timeline operations.

### Main Service Operations

| Operation | Purpose |
|---|---|
| getComposition(projectId) | Retrieve or initialize a project's composition. |
| addScene() | Create a scene within a composition. |
| removeScene() | Remove a scene from a composition. |
| addTrack() | Create a track within a scene. |
| removeTrack() | Remove a track from a scene. |
| addLayer() | Create a layer within a track. |
| removeLayer() | Remove a layer from a track. |
| addClip() | Create a clip referencing an imported asset. |
| removeClip() | Remove a clip from its layer. |
| moveClip() | Change clip position or destination layer. |
| trimClip() | Update source offset and duration. |
| reorderLayer() | Change layer ordering. |
| setLayerEnabled() | Enable or disable a layer. |
| setClipRenderer() | Replace a clip's rendering implementation. |
| renderClip() | Render an individual enabled clip. |
| renderComposition() | Render clips belonging to enabled layers. |
| listClips() | Retrieve the clips belonging to a project. |
| findAsset() | Resolve a clip identifier to its original asset. |

The service validates project existence, asset ownership, timing values and overlapping clips before performing relevant modifications.

## 7. Bridge Design Pattern

### Problem

Different media clip types require rendering behavior that may vary independently of the clip itself.

Using inheritance alone would require separate subclasses for every combination of media type and rendering implementation.

### Solution

The abstract Clip class maintains a reference to the Renderer interface.

Concrete clip classes delegate rendering to the assigned renderer rather than implementing the rendering process directly.

### Pattern Participants

| Bridge Role | Implementation |
|---|---|
| Abstraction | Clip |
| Refined Abstractions | VideoClip, AudioClip, ImageClip, TextClip |
| Implementor | Renderer |
| Concrete Implementors | MockRenderer, PreviewRenderer |
| Clients | CompositionService, TimelinePanel |

### Example

```java
Clip clip = new VideoClip(
        "AST-001",
        0.0,
        5.0,
        new MockRenderer()
);

System.out.println(clip.render());

clip.setRenderer(new PreviewRenderer());

System.out.println(clip.render());
```

The same VideoClip object can use both rendering implementations without changing its identifier, asset reference or timing.

### Benefits

- Independent extension of clip types and renderers.
- Reduced coupling between media abstractions and rendering behavior.
- Runtime renderer switching.
- Reusable rendering implementations.
- Avoidance of combination-specific subclasses.

Four clip types and two rendering implementations provide eight supported rendering combinations.

See [Bridge UML Class Diagram](bridge-uml.md) for the detailed pattern structure.

## 8. Validation Rules

The module enforces the following rules through its normal service operations:

- Projects must exist before accessing their compositions.
- Assets must exist before creating clips.
- Assets must belong to the target project.
- Scene, track and layer names cannot be empty.
- Timeline start times must be finite and non-negative.
- Source offsets must be finite and non-negative.
- Clip durations must be finite and positive.
- Calculated timing ranges must remain finite.
- Clips cannot overlap within the same layer.
- Adjacent clips are permitted.
- Layer reorder indices must be valid.
- Renderer references cannot be null.

Validation is performed before modifying clip timing or moving clips between layers.

## 9. Integration with Other Modules

### Member 1 — Project Management

CompositionService uses the existing ProjectService to validate project identifiers.

Each project maintains an independent composition.

The Timeline window uses the active project from the existing Singleton session manager.

### Member 2 — Asset Management

CompositionService uses the shared AssetImportService to retrieve imported assets.

Clips reference existing asset identifiers rather than duplicating asset objects.

Removing a clip does not delete its original asset.

### Member 4 — Editing Operations

CompositionService implements the existing ClipLookup interface.

EditService can resolve real timeline clip identifiers to their original assets.

Multiple clips referencing the same asset can maintain independent editing histories.

Moving, trimming or switching the renderer of a clip preserves its identity.

## 10. Running the Application

Requirements:

- Java Development Kit 21.
- PowerShell or a compatible terminal.

From the project root, compile the Java source files:

```powershell
$files = Get-ChildItem -Path src -Recurse -Filter *.java |
    Select-Object -ExpandProperty FullName

javac -d out $files
```

Launch the application:

```powershell
java -cp out Main
```

Open a project, import media assets and select the Timeline button to access the module.

## 11. Testing

The module includes three dedicated automated test suites.

| Test Suite | Coverage | Result |
|---|---|---|
| BridgeTest | Clip types, renderer combinations and runtime switching | Passed |
| CompositionServiceTest | Hierarchy, operations, validation and project isolation | 63/63 checks passed |
| EditingIntegrationTest | Asset resolution, clip identity and independent editing histories | 33/33 checks passed |

Run the dedicated tests using:

```powershell
java -cp out test.BridgeTest
java -cp out test.CompositionServiceTest
java -cp out test.EditingIntegrationTest
```

Existing review and publishing regression tests were also executed successfully.

Manual GUI testing covered composition creation, removal, movement, trimming, layer ordering, layer visibility, graphical timeline updates and rendering controls.

## 12. Design Decisions and Limitations

- Composition data is maintained in memory.
- Rendering is simulated using textual summaries rather than actual multimedia processing.
- Timing values are represented in seconds.
- Overlapping clips are prevented within the same layer.
- Clips in different layers may overlap.
- The graphical timeline is a visualization; editing operations are performed using toolbar controls.
- Maximum trim duration cannot be validated against actual source media length because numeric source duration is unavailable.
- Editing effects and rendering summaries are separate simulated behaviors.
- Public model mutation methods do not enforce every service-level validation rule.
- Existing project duplication, template management, version management and legacy workspace composition displays remain outside the scope of this contribution.

## 13. Conclusion

The Timeline and Composition module provides a structured and extensible foundation for organizing digital media projects.

The Bridge pattern separates clip abstractions from rendering implementations, allowing both hierarchies to evolve independently.

The module integrates with existing project, asset and editing services while maintaining separate domain models, business logic and graphical presentation.