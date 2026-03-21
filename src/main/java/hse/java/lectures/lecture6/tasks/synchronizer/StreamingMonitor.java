package hse.java.lectures.lecture6.tasks.synchronizer;

import java.util.*;
import java.util.stream.Collectors;

public class StreamingMonitor {
    private final List<Integer> orderedIds;
    private final Map<Integer, Integer> idToOrder;
    private final int ticksPerWriter;
    private final int[] ticksDonePerWriter;
    private int currentOrder;
    private boolean isFinished = false;

    public StreamingMonitor(List<Integer> orderedIds, int ticksPerWriter) {
        if (orderedIds == null || orderedIds.isEmpty() || ticksPerWriter < 0) {
            throw new IllegalArgumentException();
        }
        this.orderedIds = orderedIds.stream().sorted().collect(Collectors.toList());
        this.idToOrder = new HashMap<>();
        for (int i = 0; i < this.orderedIds.size(); i++) {
            idToOrder.put(this.orderedIds.get(i), i);
        }
        this.ticksPerWriter = ticksPerWriter;
        this.ticksDonePerWriter = new int[orderedIds.size()];
        this.currentOrder = 0;
        this.isFinished = false;
    }

    public synchronized boolean waitForTurn(int id) throws InterruptedException {
        int order = idToOrder.get(id);
        while (isFinished == false && (currentOrder != order || ticksDonePerWriter[order] >= ticksPerWriter)) {
            wait();
        }
        if (isFinished || ticksDonePerWriter[order] >= ticksPerWriter) {
            return false;
        }
        
        return true;
    }

    public synchronized void endTick(int id) {
        int order = idToOrder.get(id);
        ticksDonePerWriter[order]++;
        currentOrder = (currentOrder + 1) % orderedIds.size();
        boolean allDone = true;
        for (int ticks : ticksDonePerWriter) {
            if (ticks < ticksPerWriter) {
                allDone = false;
                break;
            }
        }
        if (allDone) {
            isFinished = true;
        }
        notifyAll();
    }

    public synchronized void waitForEnd() throws InterruptedException {
        while (!isFinished) {
            wait();
        }
    }
}
