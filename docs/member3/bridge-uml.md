# Bridge Design Pattern — Member 3

## Pattern Classification

Structural Design Pattern — Bridge

## Purpose

Separate timeline clip abstractions from rendering implementations so that both hierarchies can evolve independently.

## UML Class Diagram

```mermaid
classDiagram
direction TB

class Clip {
    <<abstract>>
    -String id
    -String assetId
    -AssetType type
    -double startTime
    -double sourceOffset
    -double duration
    #Renderer renderer
    +getRenderer() Renderer
    +setRenderer(Renderer renderer) void
    +getEndTime() double
    +render()* String
}

class VideoClip {
    +render() String
}

class AudioClip {
    +render() String
}

class ImageClip {
    +render() String
}

class TextClip {
    +render() String
}

class Renderer {
    <<interface>>
    +render(Clip clip) String
}

class MockRenderer {
    +render(Clip clip) String
}

class PreviewRenderer {
    +render(Clip clip) String
}

Clip <|-- VideoClip
Clip <|-- AudioClip
Clip <|-- ImageClip
Clip <|-- TextClip

Clip --> "1" Renderer : delegates rendering

Renderer <|.. MockRenderer
Renderer <|.. PreviewRenderer

note for Clip "Abstraction"
note for Renderer "Implementor"
```

## Pattern Participants

| Role | Class |
|---|---|
| Abstraction | Clip |
| Refined Abstractions | VideoClip, AudioClip, ImageClip, TextClip |
| Implementor | Renderer |
| Concrete Implementors | MockRenderer, PreviewRenderer |
| Clients | CompositionService, TimelinePanel |

## Implementation

The abstract Clip class maintains a reference to the Renderer interface. Each concrete clip delegates rendering to its assigned renderer.

The renderer can be replaced at runtime through setRenderer(), without changing the clip's identifier, asset reference or timeline timing.

## Benefits

- Independent extension of clip types and rendering implementations.
- Runtime renderer switching.
- Reduced coupling between clip and rendering logic.
- Avoidance of combination-specific subclasses.
- Preservation of clip identity when changing renderers.

## Demonstration

The implementation supports four clip types and two rendering implementations, providing eight possible combinations.

MockRenderer produces simulated rendering summaries, while PreviewRenderer produces timeline and source-range summaries.

BridgeTest verifies all eight combinations and runtime renderer switching.

## Scope

Rendering is simulated rather than actual multimedia processing. The diagram focuses on the Bridge participants and omits unrelated application classes and routine accessors for readability.