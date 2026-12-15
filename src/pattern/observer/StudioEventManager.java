package pattern.observer;

import model.Project;
import java.util.ArrayList;
import java.util.List;

public class StudioEventManager {

    private final List<ProjectObserver> observers = new ArrayList<>();

    public void attach(ProjectObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(ProjectObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String eventType, Project project, String message) {
        for (ProjectObserver observer : observers) {
            observer.onProjectEvent(eventType, project, message);
        }
    }
}