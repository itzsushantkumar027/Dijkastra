package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class Dijkstra {
	public static class Result {
		public final Map<Node, Double> distanceByNode;
		public final Map<Node, Node> previousByNode;

		public Result(Map<Node, Double> distanceByNode, Map<Node, Node> previousByNode) {
			this.distanceByNode = distanceByNode;
			this.previousByNode = previousByNode;
		}

		public List<Node> buildPath(Node target) {
			List<Node> path = new ArrayList<>();
			Node current = target;
			while (current != null) {
				path.add(current);
				current = previousByNode.get(current);
			}
			Collections.reverse(path);
			return path;
		}
	}

	public static Result shortestPaths(Graph graph, Node start) {
		Map<Node, Double> dist = new HashMap<>();
		Map<Node, Node> prev = new HashMap<>();
		Set<Node> visited = new HashSet<>();

		for (Node n : graph.getNodes()) {
			dist.put(n, Double.POSITIVE_INFINITY);
			prev.put(n, null);
		}
		dist.put(start, 0.0);

		PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> Double.compare(dist.get(a), dist.get(b)));
		pq.add(start);

		while (!pq.isEmpty()) {
			Node u = pq.poll();
			if (visited.contains(u)) continue;
			visited.add(u);

			for (Edge e : graph.getOutgoing(u)) {
				Node v = e.getTo();
				double alt = dist.get(u) + e.getWeight();
				if (alt < dist.get(v)) {
					dist.put(v, alt);
					prev.put(v, u);
					pq.add(v);
				}
			}
		}

		return new Result(dist, prev);
	}
}


