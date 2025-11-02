package metrics;

public class Metrics {
    public long startTime;
    public long endTime;
    public long dfsVisits = 0;
    public long dfsEdges = 0;
    public long kahnPushes = 0;
    public long kahnPops = 0;
    public long relaxations = 0;

    public void startTimer() {
        startTime = System.nanoTime();
    }
    public void stopTimer() {
        endTime = System.nanoTime();
    }
    public long elapsedNanos() {
        return endTime - startTime;
    }

    public String toString() {
        return String.format("time(ns)=%d, dfsVisits=%d, dfsEdges=%d, kahnPushes=%d, kahnPops=%d, relaxations=%d",
                elapsedNanos(), dfsVisits, dfsEdges, kahnPushes, kahnPops, relaxations);
    }
}
