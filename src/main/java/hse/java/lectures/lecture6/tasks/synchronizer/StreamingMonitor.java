package hse.java.lectures.lecture6.tasks.synchronizer;

import lombok.Getter;

import java.util.List;
import java.util.concurrent.CountDownLatch;

public class StreamingMonitor {
    @Getter
    private final CountDownLatch latch;
    private final List<Integer> order;
    private int currentInd;

    public StreamingMonitor(List<StreamWriter> tasks, int ticksPerWriter) {
        this.order = tasks.stream().map(StreamWriter::getId).sorted().toList();
        this.currentInd = 0;
        this.latch = new CountDownLatch(order.size() * ticksPerWriter);
    }

    void nextTurn() {
        currentInd = (currentInd + 1) % order.size();
        latch.countDown();
    }

    int getCurrentId() {
        return order.get(currentInd);
    }

    boolean isLimitReached() {
        return latch.getCount() == 0;
    }
}
