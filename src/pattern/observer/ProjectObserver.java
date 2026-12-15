package pattern.observer;

import model.Project;

public interface ProjectObserver {
    void onProjectEvent(String eventType, Project project, String message);
}