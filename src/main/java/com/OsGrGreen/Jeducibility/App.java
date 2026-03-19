package com.OsGrGreen.Jeducibility;


import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.nio.dot.DOTImporter;

import org.jgrapht.nio.dot.DOTExporter;

import java.io.FileWriter;
import java.io.FileReader;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class App 
{
  public static void main( String[] args ) throws Exception
  {
    Graph<Integer, DefaultEdge> graph =
      new DefaultDirectedGraph<>(DefaultEdge.class);

    DOTImporter<Integer, DefaultEdge> importer =
      new DOTImporter<>();

    importer.setVertexFactory(id -> Integer.parseInt(id));


    Map<Integer, Integer> node_to_start = new HashMap<>();
    importer.addVertexAttributeConsumer((pair, attr) -> {
        int val = pair.getFirst();
        String name = pair.getSecond();
        String value = attr.getValue();

        if (name.equals("label")) {
        Pattern p = Pattern.compile("Start:\\s*(\\d+)");
        Matcher m = p.matcher(value);
        if (m.find()) {
        node_to_start.put(val, Integer.parseInt(m.group(1)));
        }
        }
        });

    importer.importGraph(graph, new FileReader(args[0]));

    boolean made_change = true;
    int size = graph.vertexSet().size();
    int edges = graph.edgeSet().size();
    if (graph.containsVertex(-1)) graph.removeVertex(-1);
    while(made_change) {
      //boolean collapse = collapse(graph, node_to_start, size);
      boolean t1 = TOneTransformation(graph, size);
      boolean t2 = TTwoTransformation(graph, size);
      
      made_change = t1 || t2;// || collapse;
    }

    // Print graph
    System.out.println("Original vertices: " + size);
    System.out.println("Original edges: " + edges);
    System.out.println("");
    System.out.println("Vertices: " + graph.vertexSet().size());
    System.out.println("Edges: " + graph.edgeSet());
    System.out.println("Num edges: " + graph.edgeSet().size());

    if (args[1].equals("-p")) {
      DOTExporter<Integer, DefaultEdge> exporter = new DOTExporter<>();
      exporter.setVertexIdProvider(v -> v.toString());
      exporter.exportGraph(graph, new FileWriter("output.dot"));
    }
  }

  private static boolean collapse(Graph<Integer, DefaultEdge> g, Map<Integer, Integer> node_to_start, int size) {
    for (Integer i : new HashSet<>(g.vertexSet())) {
      int source_start = node_to_start.get(i);

      Set<DefaultEdge> outgoing = new HashSet<>(g.outgoingEdgesOf(i));
      for (DefaultEdge out : outgoing) {
        int target = g.getEdgeTarget(out);
        int target_start = node_to_start.get(target);
        if (source_start == target_start) {
          for (DefaultEdge target_edge : new HashSet<>(g.outgoingEdgesOf(target))) {
            int tgtTarget = g.getEdgeTarget(target_edge);
            if (tgtTarget != i) g.addEdge(i, tgtTarget);
            g.removeEdge(target, tgtTarget);
          }

          for (DefaultEdge incoming : new HashSet<>(g.incomingEdgesOf(target))) {
            int pred = g.getEdgeSource(incoming);  
            if (pred != i) g.addEdge(pred, i);
            g.removeEdge(pred, target);
          }

          g.removeVertex(target);

          return true;
        }
      }
    }
    return false; 
  }


  private static boolean TOneTransformation(Graph<Integer, DefaultEdge> g, int size) {
    boolean made_change = false;
    for (int i = 0; i < size; i++) {
      DefaultEdge e = g.getEdge(i, i);
      if (e != null){
        g.removeEdge(e);
        made_change = true;
        break;
      }

    }
    // Choose random node with a self-loop
    // Remove that self-loop
    // Return true if possible, false otherwise...
    return made_change;
  }

  private static boolean TTwoTransformation(Graph<Integer, DefaultEdge> g, int size) {
    // Choose the first node with only a single predecessor
    // Move edges from node to predecessor
    // Remove node

    // Return true if possible, false otherwise...
    boolean made_change = false;

    for (int i = 0; i < size; i++) {
      if (!g.containsVertex(i)) continue;
      int num_preds = g.inDegreeOf(i);
      if (num_preds == 1){
        Set<DefaultEdge> incoming = g.incomingEdgesOf(i);
        DefaultEdge incoming_edge = incoming.toArray(new DefaultEdge[0])[0];
        int pred = g.getEdgeSource(incoming_edge);
        Set<DefaultEdge> outgoing = new HashSet<>(g.outgoingEdgesOf(i));
        g.removeEdge(incoming_edge);
        for (DefaultEdge target_edge : outgoing) {
          int target = g.getEdgeTarget(target_edge);
          g.addEdge(pred, target);
          g.removeEdge(i, target);
        }
        g.removeVertex(i);
        made_change = true;
        break;
      }
    }

    return made_change;
  }

}
