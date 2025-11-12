package graph;

import java.util.Objects;

public class Edge {
	private final Node from;
	private final Node to;
	private final double weight;

	public Edge(Node from, Node to, double weight) {
		if (weight < 0) {
			throw new IllegalArgumentException("Weight must be non-negative");
		}
		this.from = from;
		this.to = to;
		this.weight = weight;
	}

	public Node getFrom() {
		return from;
	}

	public Node getTo() {
		return to;
	}

	public double getWeight() {
		return weight;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Edge edge = (Edge) o;
		return Double.compare(edge.weight, weight) == 0 && Objects.equals(from, edge.from) && Objects.equals(to, edge.to);
	}

	@Override
	public int hashCode() {
		return Objects.hash(from, to, weight);
	}
}


