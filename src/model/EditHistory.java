package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class EditHistory {
    private record Change(String clipId, Edit edit) {}

    private final Deque<Change> undoStack = new ArrayDeque<>();
    private final Deque<Change> redoStack = new ArrayDeque<>();

    public void add(String clipId, Edit edit) {
        undoStack.addLast(new Change(clipId, edit));
        redoStack.clear();
    }

    public boolean undo() {
        if (undoStack.isEmpty()) return false;
        redoStack.addLast(undoStack.removeLast());
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) return false;
        undoStack.addLast(redoStack.removeLast());
        return true;
    }

    public List<Edit> editsFor(String clipId) {
        List<Edit> edits = new ArrayList<>();
        for (Change change : undoStack) {
            if (change.clipId().equals(clipId)) edits.add(change.edit());
        }
        return edits;
    }
}