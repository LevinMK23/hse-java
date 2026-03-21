package hse.java.lectures.lecture6.tasks.synchronizer;

import java.util.*;
import java.util.stream.Collectors;

public class Synchronizer {

    public static final int DEFAULT_TICKS_PER_WRITER = 10;
    private final List<StreamWriter> tasks;
    private final int ticksPerWriter;

    public Synchronizer(List<StreamWriter> tasks) {
        this(tasks, DEFAULT_TICKS_PER_WRITER);
    }

    public Synchronizer(List<StreamWriter> tasks, int ticksPerWriter) {
        this.tasks = tasks;
        this.ticksPerWriter = ticksPerWriter;
    }

    /**
     * Starts infinite writer threads and waits until each writer prints exactly ticksPerWriter ticks
     * in strict ascending id order.
     */
    public void execute() {
        List<Integer> collectedIds = tasks.stream().map(StreamWriter::getId).collect(Collectors.toList());
        StreamingMonitor monitor = new StreamingMonitor(collectedIds, ticksPerWriter);
        tasks.forEach(writer -> writer.attachMonitor(monitor));
        List<Thread> threads = new ArrayList<>();
        for (StreamWriter writer : tasks) {
            Thread worker = new Thread(writer, "stream-writer-" + writer.getId());
            worker.setDaemon(true);
            threads.add(worker);
            worker.start();
        }
        try {
            monitor.waitForEnd();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
