Assignment 4:Smart City
1. Overview
   This project implements algorithms for Smart City / Smart Campus Scheduling.
   It includes:
   Strongly Connected Components (SCC) using Tarjan algorithm
   Topological sorting using Kahn's algorithm
   Shortest paths and longest (critical) path in DAGs
   The project reads graph datasets from json files (data/tasks.json and others) and outputs SCCs, condensation, topological order and paths.
2. Project Structure

   pom.xml — Maven file with dependencies and compiler settings

   README.md — report and project documentation

   data/ — folder with JSON files for tests
   tasks.json — main example
   dataset_small_1.json … dataset_small_3.json — small graphs
   dataset_medium_1.json … dataset_medium_3.json — medium graphs
   dataset_large_1.json … dataset_large_3.json — large graphs

   src/main/java/app/
   Main.java — main class to run all algorithms

   src/main/java/graph/
   Graph.java — graph data structure

   src/main/java/graph/scc/
   TarjanSCC.java — strongly connected components algorithm

   src/main/java/graph/topo/
   KahnTopo.java — topological sort using Kahn's algorithm

   src/main/java/graph/dagsp/
   DagShortestPaths.java — shortest and critical path in DAG

   src/main/java/metrics/
   Metrics.java — simple counters and timer for algorithms

   src/test/java/graph/
   TestSimpleCases.java — tests for SCC and other simple cases
3. Datasets

![Datasets table](data/table.png)

4. Algorithms and usage


      1) SCC (Tarjan)
Finds strongly connected components in the graph
Outputs list of components and their sizes
Condenses SCC into DAG

      2) Topological Sorting (Kahn)
Computes topological order of condensed DAG
Outputs order of components and derived order of original tasks after SCC compression

      3) Shortest and Longest paths in DAG
Computes single-source shortest paths using edge weights
Computes longest path (critical path)
Outputs path length and nodes in the path


5. Metrics
   For each stage metrics are collected:

   1. SCC: dfsVisits, dfsEdges

   2. Topo: kahnPushes, kahnPops

   3. DAG-SP: relaxations

   4. Time measured in nanoseconds
   

6. Analysis

* SCC is fast on small and medium graphs, for large graphs time increases proportionally with nodes and cycles
* Topological sort is linear in number of nodes + edges
* Shortest and longest path computations depends on DAG size and topo order
* Critical path correctly detects longest path in DAG even with SCC compression
* For graphs with many SCCs, condensation reduces size and makes DAG-SP faster

7. Conclusion (when to use each method/pattern; practical recommendations)

   1. SCC (Strongly Connected Components): We use it when you have a graph with cycles and you need to compress cycles into single nodes and its good for detecting loops.
   2. Topological Sort: Use it on a DAG to get an order of tasks where all dependencies are satisfied.
   3. Shortest Paths in DAG: Use single-source shortest path when you want the minimum total weight/time from one node to others.
   

      (i dont have any recommendations)
 
