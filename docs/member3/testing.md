# Testing and Verification - Member 3

## 1. Automated Testing

The Timeline and Composition module includes three dedicated automated test suites.

| Test Suite | Result |
|---|---|
| BridgeTest | Passed |
| CompositionServiceTest | 63/63 checks passed |
| EditingIntegrationTest | 33/33 checks passed |

Existing regression tests for review and publishing functionality were also executed successfully.

### Automated Test Coverage

- Project isolation.
- Invalid project and asset identifiers.
- Cross-project asset ownership validation.
- Invalid timing values.
- Same-layer overlap prevention.
- Adjacent clip placement.
- Moving clips within and between layers.
- Layer reorder boundaries.
- Clip and hierarchy removal.
- Preservation of original imported assets.
- All eight clip and renderer combinations.
- Runtime renderer switching.
- Independent editing histories for clips referencing the same asset.
- Preservation of clip identity after movement and trimming.

## 2. Manual GUI Testing

### 2.1 Composition Hierarchy

The composition tree represents the hierarchical relationship between compositions, scenes, tracks, layers and clips.

![Composition hierarchy](screenshots/Composition.png)

### 2.2 Graphical Timeline

The graphical timeline displays media clips according to their start times, durations, layer positions and media types.

![Graphical timeline](screenshots/Timeline.png)

### 2.3 Clip Movement

The Move Clip operation allows users to change a clip's timeline position or move it to another layer while preserving its identity and asset reference.

![Move clip](screenshots/Move%20Clip.png)

### 2.4 Clip Trimming

The Trim Clip operation allows users to modify the source offset and duration of a clip.

![Trim clip](screenshots/Trim%20Clip.png)

### 2.5 Layer Reordering

Layers can be moved upward or downward within their parent track.

![Layer reordering](screenshots/Layer%20Up%20or%20down%20reordering.png)

### 2.6 Layer Enable and Disable

Layers can be enabled or disabled without deleting their clips. Disabled layers are excluded from composition rendering.

![Layer disabling](screenshots/Toggle%20Layer%20Disabling.png)

## 3. Bridge Design Pattern Verification

The Bridge pattern separates media clip abstractions from rendering implementations.

The supported clip abstractions are:

- VideoClip
- AudioClip
- ImageClip
- TextClip

The supported rendering implementations are:

- MockRenderer
- PreviewRenderer

### 3.1 MockRenderer

MockRenderer provides a simulated rendering summary containing clip and asset information.

![MockRenderer](screenshots/MockRenderer.png)

### 3.2 PreviewRenderer

PreviewRenderer provides timeline timing and source-range information.

![PreviewRenderer](screenshots/RenderingPreview.png)

### 3.3 Rendering Result

Rendering is delegated to the selected Renderer implementation without requiring a separate subclass for every clip and renderer combination.

![Rendering result](screenshots/RenderingResult.png)

## 4. Composition Rendering

Composition rendering traverses the composition hierarchy and renders clips belonging to enabled layers.

Clips are processed according to the composition hierarchy and their timeline positions within each layer.

![Composition rendering](screenshots/CompositionRendering.png)

![Additional composition rendering evidence](screenshots/CompositionRendering2.png)

## 5. Validation and Integration

The automated tests verify that:

- Negative start times and source offsets are rejected.
- Zero and negative durations are rejected.
- Non-finite timing values are rejected.
- Overlapping clips within the same layer are rejected.
- Clips cannot reference assets belonging to another project.
- Failed movement and trimming operations preserve the existing valid state.
- Timeline operations preserve clip identity and associated editing history.
- Removing a clip does not delete its original imported asset.

## 6. Additional Testing Screenshots

The following screenshots provide supplementary evidence collected during module testing.

![Additional testing screenshot 1](screenshots/Screenshot%202026-12-18%20043858.png)

![Additional testing screenshot 2](screenshots/Screenshot%202026-12-18%20043921.png)

![Additional testing screenshot 3](screenshots/Screenshot%202026-12-18%20043937.png)

![Additional testing screenshot 4](screenshots/Screenshot%202026-12-18%20043952.png)

![Additional testing screenshot 5](screenshots/Screenshot%202026-12-18%20044005.png)

## 7. Limitations

- Rendering is simulated through textual output rather than actual multimedia processing.
- Composition state is maintained in memory during the application session.
- The graphical timeline is a visualization of the composition state.
- Timeline editing operations are performed through toolbar controls rather than drag-and-drop interactions.
- Source media duration validation is limited by the available asset metadata.

## 8. Conclusion

The automated tests and manual testing evidence cover the Timeline and Composition module, including composition hierarchy, timeline operations, layer management, validation, runtime renderer switching and integration with existing project, asset and editing services.

The Bridge pattern enables media clip abstractions and rendering implementations to vary independently, improving extensibility and reducing coupling.

## Related Documentation

- [Implementation Documentation](README.md)
- [Bridge UML Diagram](bridge-uml.md)
- [Composition Domain UML Diagram](composition-uml.md)
- [Demonstration Scenario](demo.md)