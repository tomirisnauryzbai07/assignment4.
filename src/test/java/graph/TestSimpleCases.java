package graph;

import graph.scc.TarjanSCC;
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
}
