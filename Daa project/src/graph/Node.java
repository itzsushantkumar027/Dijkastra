package graph;

import java.awt.Point;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Objects;

public class Node {
	private static final AtomicInteger nextId = new AtomicInteger(1);

	private final int id;
	private final Point position;

	public Node(Point position) {
		this.id = nextId.getAndIncrement();
		this.position = new Point(position);
	}

	public int getId() {
		return id;
	}

	public Point getPosition() {
		return new Point(position);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Node node = (Node) o;
		return id == node.id;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		return "Node{" + "id=" + id + '}';
	}
}


