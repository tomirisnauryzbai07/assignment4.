package graph.topo;

import graph.Graph;
import metrics.Metrics;

import java.util.*;


public class KahnTopo {
    private final Graph g;
    private final Metrics metrics;

    public KahnTopo(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    public List<Integer> topoOrder() {
        int n = g.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (Graph.Edge e : g.neighbors(u)) {
                indeg[e.to]++;
            }
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) {
                q.add(i);
                metrics.kahnPushes++;
            }
        }
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int v = q.remove();
            metrics.kahnPops++;
            order.add(v);
            for (Graph.Edge e : g.neighbors(v)) {
                indeg[e.to]--;
                if (indeg[e.to] == 0) {
                    q.add(e.to);
                    metrics.kahnPushes++;
                }
            }
        }

        return order;
    }
}
