package graph;

import graph.scc.TarjanSCC;
import graph.topo.KahnTopo;
import graph.dagsp.DagShortestPaths;
import metrics.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestSimpleCases {

    @Test
    public void testSccSimpleCycle() {
        Graph g = new Graph(3);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);
        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        List<List<Integer>> comps = t.run();

        assertEquals(1, comps.size());
        assertEquals(3, comps.get(0).size());
    }

    // DAG without cycles (its not AI generated i write these comments by myself)
    @Test
    public void testDAG() {
        Graph g = new Graph(4);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 3, 1);

        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        List<List<Integer>> comps = t.run();

        assertEquals(4, comps.size());
        for (List<Integer> c : comps) {
            assertEquals(1, c.size());
        }

        KahnTopo topo = new KahnTopo(g, m);
        List<Integer> order = topo.topoOrder();
        assertEquals(4, order.size());
        assertEquals(0, order.get(0));
        assertEquals(3, order.get(3));
    }

    // graph with single-node loop
    @Test
    public void testSingleNodeCycle() {
        Graph g = new Graph(1);
        g.addEdge(0, 0, 1);

        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        List<List<Integer>> comps = t.run();

        assertEquals(1, comps.size());
        assertEquals(1, comps.get(0).size());
        assertEquals(0, comps.get(0).get(0));
    }

    //isolated nodes
    @Test
    public void testIsolatedNodes() {
        Graph g = new Graph(3);
        g.addEdge(0, 1, 1);
        //node 2 is isolated

        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        List<List<Integer>> comps = t.run();

        // SCC have to turn on isolated node
        boolean found2 = comps.stream().anyMatch(c -> c.contains(2));
        assertTrue(found2);
    }

    //shortest path в DAG
    @Test
    public void testShortestPathDAG() {
        Graph g = new Graph(4);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 2);
        g.addEdge(0, 2, 4);
        g.addEdge(2, 3, 1);

        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        t.run();

        KahnTopo topo = new KahnTopo(g, m);
        List<Integer> order = topo.topoOrder();

        DagShortestPaths dsp = new DagShortestPaths(g, order, m);
        long[] dist = dsp.shortestFrom(0);

        assertEquals(0, dist[0]);
        assertEquals(1, dist[1]);
        assertEquals(3, dist[2]);
        // 0->1->2
        assertEquals(4, dist[3]);
        // 0->1->2->3
    }

    //longest path в DAG
    @Test
    public void testLongestPathDAG() {
        Graph g = new Graph(4);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 2);
        g.addEdge(0, 2, 4);
        g.addEdge(2, 3, 1);

        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        t.run();

        KahnTopo topo = new KahnTopo(g, m);
        List<Integer> order = topo.topoOrder();

        DagShortestPaths dsp = new DagShortestPaths(g, order, m);
        DagShortestPaths.Result res = dsp.longestFrom(0);

        assertEquals(4, res.length);
        // 0->2->3
        assertArrayEquals(new Integer[]{0, 2, 3}, res.path.toArray(new Integer[0]));
    }
}
