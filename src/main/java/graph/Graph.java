package graph;

import java.util.*;

public class Graph {
    public final int n;
    private final List<List<Edge>> adj;

    public static class Edge {
        public final int to;
        public final long w;
        public Edge(int to, long w) { this.to = to; this.w = w; }
    }

    public Graph(int n) {
        this.n = n;
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    public void addEdge(int u, int v, long w) {
        adj.get(u).add(new Edge(v, w));
    }

    public List<Edge> neighbors(int u) {
        return Collections.unmodifiableList(adj.get(u));
    }

    public int size() { return n; }

    public List<List<Edge>> getAdjList() {
        List<List<Edge>> copy = new ArrayList<>();
        for (List<Edge> lst : adj) {
            copy.add(new ArrayList<>(lst));
        }
        return copy;
    }
}
