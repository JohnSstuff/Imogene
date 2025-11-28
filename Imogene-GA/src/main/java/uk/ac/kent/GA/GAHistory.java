package uk.ac.kent.GA;

import uk.ac.kent.gen.IndividualImage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class GAHistory {
    private final Deque<IndividualImage> history = new ArrayDeque<>();
    public int maxHistorySize = 500;

    public synchronized void addSnapshot(IndividualImage img) {
        if (img == null) return;
        history.addLast(img.copy());
        while (history.size() > maxHistorySize) history.removeFirst();
    }

    public synchronized IndividualImage getLatest() {
        if (history.isEmpty()) return null;
        return history.peekLast().copy();
    }

    public synchronized IndividualImage getAt(int index) {
        if (index < 0 || index >= history.size()) return null;
        int i = 0;
        for (IndividualImage img : history) {
            if (i == index) return img.copy();
            i++;
        }
        return null;
    }

    public synchronized List<IndividualImage> getAllCopies() {
        List<IndividualImage> list = new ArrayList<>();
        for (IndividualImage img : history) list.add(img.copy());
        return list;
    }

    public synchronized void clear() {
        history.clear();
    }

    public synchronized void setMaxSize(int max) {
        maxHistorySize = Math.max(1, max);
        while (history.size() > maxHistorySize) history.removeFirst();
    }

    public synchronized int size() {
        return history.size();
    }
}
