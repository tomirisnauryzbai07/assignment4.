package app;

import com.google.gson.*;
import graph.Graph;
import graph.scc.TarjanSCC;
import graph.topo.KahnTopo;
import graph.dagsp.DagShortestPaths;
import metrics.Metrics;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws Exception {
        String path = "data/tasks.json";
        if (args.length > 0) path = args[0];
        String json = Files.readString(Paths.get(path), StandardCharsets.UTF_8);
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        boolean directed = root.has("directed") && root.get("directed").getAsBoolean();
        int n = root.get("n").getAsInt();
        Graph g = new Graph(n);

        JsonArray edges = root.getAsJsonArray("edges");
        for (JsonElement el : edges) {
            JsonObject o = el.getAsJsonObject();
            int u = o.get("u").getAsInt();
            int v = o.get("v").getAsInt();
            long w = o.has("w") ? o.get("w").getAsLong() : 1;
            g.addEdge(u, v, w);
        }
        int source = root.has("source") ? root.get("source").getAsInt() : 0;
        String weightModel = root.has("weight_model") ? root.get("weight_model").getAsString() : "edge";

        System.out.println("Input: n=" + n + ", directed=" + directed + ", source=" + source + ", weight_model=" + weightModel);

        Metrics metrics = new Metrics();

        TarjanSCC tarjan = new TarjanSCC(g, metrics);
        List<List<Integer>> comps = tarjan.run();
        for (int i = 0; i < comps.size(); i++) {
            List<Integer> c = comps.get(i);
            System.out.println("comp " + i + " size=" + c.size() + " nodes=" + c);
        }
        System.out.println("SCC metrics: " + metrics);

        Map<Integer, Integer> compOf = new HashMap<>();
        for (int i = 0; i < comps.size(); i++) {
            for (int v : comps.get(i)) compOf.put(v, i);
        }
        Graph cond = new Graph(comps.size());
        for (int u = 0; u < g.size(); u++) {
            for (Graph.Edge e : g.neighbors(u)) {
                int cu = compOf.get(u);
                int cv = compOf.get(e.to);
                if (cu != cv) {
                    cond.addEdge(cu, cv, e.w);
                }
            }
        }
        System.out.println("\nCondensation graph has " + cond.size() + " nodes.");

        Metrics metricsTopo = new Metrics();
        KahnTopo topo = new KahnTopo(cond, metricsTopo);
        List<Integer> compOrder = topo.topoOrder();
        System.out.println(compOrder);
        System.out.println("Topo metrics: " + metricsTopo);


        List<Integer> derivedTasksOrder = new ArrayList<>();
        for (int compId : compOrder) {

            derivedTasksOrder.addAll(comps.get(compId));
        }
        System.out.println("\nDerived order of original tasks after SCC compression:");
        System.out.println(derivedTasksOrder);


        Metrics metricsDag = new Metrics();
        KahnTopo topoForDag = new KahnTopo(cond, metricsDag);
        List<Integer> topoOrderCond = topoForDag.topoOrder();


        DagShortestPaths dsp = new DagShortestPaths(cond, topoOrderCond, metricsDag);
        int sourceComp = compOf.getOrDefault(source, 0);
        long[] shortest = dsp.shortestFrom(sourceComp);
        System.out.println("Shortest distances from component " + sourceComp + ": " + Arrays.toString(shortest));
        DagShortestPaths.Result longest = dsp.longestFrom(sourceComp);
        System.out.println("Longest path length (critical) = " + longest.length);
        System.out.println("Critical path (in components) = " + longest.path);


        List<Integer> criticalOriginal = longest.path.stream()
                .flatMap(c -> comps.get(c).stream())
                .collect(Collectors.toList());
        System.out.println("Critical path (original nodes compressed order) = " + criticalOriginal);

        System.out.println("\nMetrics (DAG-SP): " + metricsDag);

        System.out.println("\nDone.");
    }
}
