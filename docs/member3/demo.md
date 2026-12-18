# Demonstration Scenario — Member 3

## Objective

Demonstrate the Timeline and Composition module, its integration with existing application services, and the Bridge structural design pattern.

## 1. Project and Asset Preparation

1. Launch the DigitalMediaStudio application.
2. Open the Product Launch Promo project.
3. Import the following assets:
   - intro.mp4
   - voiceover.mp3
   - banner.png
   - script.txt
4. Open the Timeline window.

## 2. Composition Creation

Create a scene named Main Scene and a track named Media Track.

Create the following layers and clips:

| Layer | Asset | Start Time | Duration |
|---|---|---:|---:|
| Video Layer | intro.mp4 | 0s | 10s |
| Audio Layer | voiceover.mp3 | 0s | 15s |
| Image Layer | banner.png | 5s | 5s |
| Text Layer | script.txt | 10s | 5s |

Demonstrate the composition tree, element inspector and graphical timeline.

Expected result: one scene, one track, four layers and four clips.

## 3. Clip Movement and Trimming

Select the video clip.

1. Click Move Clip.
2. Set the timeline start to 3 seconds.
3. Click Trim Clip.
4. Set the source offset to 2 seconds.
5. Set the duration to 5 seconds.

Expected result:

- Timeline start: 3 seconds.
- Timeline end: 8 seconds.
- Source offset: 2 seconds.
- Duration: 5 seconds.
- Clip identity and original asset reference remain unchanged.

## 4. Bridge Design Pattern Demonstration

Select the video clip.

1. Click Use Mock Renderer.
2. Click Render Clip.
3. Observe the simulated rendering summary.
4. Close the rendering dialog.
5. Click Use Preview Renderer.
6. Click Render Clip again.
7. Observe the timeline and source-range summary.

Repeat the renderer selection process using the audio clip.

Expected result: both clip types support both rendering implementations without requiring different combination-specific subclasses.

The renderer changes independently of the clip's identity and timing.

## 5. Layer Management

1. Select Audio Layer.
2. Click Layer Up.
3. Click Toggle Layer.
4. Observe the updated layer ordering and disabled state.
5. Click Render Composition.

Expected result: the disabled audio layer remains in the composition but its clip is excluded from rendering. Three enabled clips are rendered.

## 6. Validation

Attempt to add another video clip to Video Layer with a start time of 4 seconds and a duration of 3 seconds.

Expected result: the operation is rejected because it overlaps the existing video clip.

The existing composition remains unchanged.

## 7. Editing Integration

1. Close the Timeline window.
2. Open Editing Tools.
3. Select the existing video clip.
4. Apply a Grayscale effect.
5. Return to the Timeline window.
6. Move the video clip to another valid position.
7. Reopen Editing Tools.
8. Verify that the editing history remains associated with the same clip.
9. Demonstrate undo and redo.

Expected result: timeline operations preserve clip identity and its associated editing history.

## 8. Project Isolation

1. Create a separate project.
2. Open its Timeline window.
3. Verify that its composition is empty.
4. Return to Product Launch Promo.
5. Verify that the original composition remains available.

Expected result: compositions are maintained independently for each project during the application session.

## 9. Removal Operations

Select the text clip and click Remove Selected.

Expected result: the clip is removed from the composition without deleting its original imported asset.

## 10. Conclusion

The demonstration illustrates the composition hierarchy, timeline management, validation, project isolation and integration with existing editing services.

The Bridge pattern allows media clip abstractions and rendering implementations to vary independently.

Rendering is simulated through textual output rather than actual multimedia processing.

## Supporting Documentation

- [Implementation Documentation](README.md)
- [Bridge UML Diagram](bridge-uml.md)
- [Composition Domain UML Diagram](composition-uml.md)
- [Testing Evidence](testing.md)