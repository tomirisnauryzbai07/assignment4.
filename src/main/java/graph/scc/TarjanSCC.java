package graph.scc;

import graph.Graph;
import metrics.Metrics;

import java.util.*;


public class TarjanSCC {
    private final Graph g;
    private final int n;
    private final int[] index;
    private final int[] low;
    private final boolean[] onStack;
    private final Deque<Integer> stack;
    private int idx = 0;
    private final List<List<Integer>> comps = new ArrayList<>();
    private final Metrics metrics;

    public TarjanSCC(Graph g, Metrics metrics) {
        this.g = g;
        this.n = g.size();
        this.index = new int[n];
        Arrays.fill(index, -1);
        this.low = new int[n];
        this.onStack = new boolean[n];
        this.stack = new ArrayDeque<>();
        this.metrics = metrics;
    }

    public List<List<Integer>> run() {
        metrics.startTimer();
        for (int v = 0; v < n; v++) {
            if (index[v] == -1) dfs(v);
        }
        metrics.stopTimer();
        return comps;
    }

    private void dfs(int v) {
        index[v] = idx;
        low[v] = idx;
        idx++;
        stack.push(v);
        onStack[v] = true;
        metrics.dfsVisits++;

        for (Graph.Edge e : g.neighbors(v)) {
            metrics.dfsEdges++;
            int to = e.to;
            if (index[to] == -1) {
                dfs(to);
                low[v] = Math.min(low[v], low[to]);
            } else if (onStack[to]) {
                low[v] = Math.min(low[v], index[to]);
            }
        }

        if (low[v] == index[v]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int w = stack.pop();
                onStack[w] = false;
                comp.add(w);
                if (w == v) break;
            }
            comps.add(comp);
        }
    }
}
