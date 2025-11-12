package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Graph {
	private final List<Node> nodes;
	private final List<Edge> edges;
	private final Map<Node, List<Edge>> adjacency;

	public Graph() {
		this.nodes = new ArrayList<>();
		this.edges = new ArrayList<>();
		this.adjacency = new HashMap<>();
	}

	public List<Node> getNodes() {
		return Collections.unmodifiableList(nodes);
	}

	public List<Edge> getEdges() {
		return Collections.unmodifiableList(edges);
	}

	public void addNode(Node node) {
		if (!adjacency.containsKey(node)) {
			nodes.add(node);
			adjacency.put(node, new ArrayList<>());
		}
	}

	public void addEdge(Node from, Node to, double weight) {
		if (!adjacency.containsKey(from) || !adjacency.containsKey(to)) {
			throw new IllegalArgumentException("Both nodes must exist in the graph");
		}
		Edge edge = new Edge(from, to, weight);
		edges.add(edge);
		adjacency.get(from).add(edge);
	}

	public List<Edge> getOutgoing(Node node) {
		return adjacency.getOrDefault(node, List.of());
	}

	public Set<Node> getNeighbors(Node node) {
		List<Edge> outgoing = adjacency.getOrDefault(node, List.of());
		Set<Node> result = new HashSet<>();
		for (Edge e : outgoing) {
			result.add(e.getTo());
		}
		return result;
	}

	public void clear() {
		nodes.clear();
		edges.clear();
		adjacency.clear();
	}
}


