package graph.dagsp;

import graph.Graph;
import metrics.Metrics;

import java.util.*;


public class DagShortestPaths {
    private final Graph g;
    private final List<Integer> topo;
    private final Metrics metrics;

    public DagShortestPaths(Graph g, List<Integer> topo, Metrics metrics) {
        this.g = g;
        this.topo = topo;
        this.metrics = metrics;
    }

    public static final long INF = Long.MAX_VALUE / 4;


    public long[] shortestFrom(int s) {
        int n = g.size();
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[s] = 0;
        metrics.startTimer();

        for (int v : topo) {
            if (dist[v] == INF) continue;
            for (Graph.Edge e : g.neighbors(v)) {
                metrics.relaxations++;
                if (dist[e.to] > dist[v] + e.w) {
                    dist[e.to] = dist[v] + e.w;
                }
            }
        }
        metrics.stopTimer();
        return dist;
    }


    public Result longestFrom(int s) {
        int n = g.size();
        long[] dp = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dp, Long.MIN_VALUE / 4);
        Arrays.fill(parent, -1);
        dp[s] = 0;
        metrics.startTimer();
        for (int v : topo) {
            if (dp[v] == Long.MIN_VALUE / 4) continue;
            for (Graph.Edge e : g.neighbors(v)) {
                metrics.relaxations++;
                if (dp[e.to] < dp[v] + e.w) {
                    dp[e.to] = dp[v] + e.w;
                    parent[e.to] = v;
                }
            }
        }
        metrics.stopTimer();


        long best = Long.MIN_VALUE / 4;
        int bestV = -1;
        for (int i = 0; i < n; i++) {
            if (dp[i] > best) {
                best = dp[i];
                bestV = i;
            }
        }
        List<Integer> path = new ArrayList<>();
        if (bestV != -1 && dp[bestV] != Long.MIN_VALUE / 4) {
            int cur = bestV;
            while (cur != -1) {
                path.add(cur);
                cur = parent[cur];
            }
            Collections.reverse(path);
        }
        return new Result(best, path);
    }

    public static class Result {
        public final long length;
        public final List<Integer> path;
        public Result(long length, List<Integer> path) {
            this.length = length;
            this.path = path;
        }
    }
}
