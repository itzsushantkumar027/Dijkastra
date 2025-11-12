package graph;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GraphPanel extends JPanel {
	public enum ToolMode { ADD_NODE, ADD_EDGE, SET_START, SET_END, NONE }

	private static final int NODE_RADIUS = 18;
	private static final Color NODE_COLOR = new Color(70, 130, 180);
	private static final Color NODE_TEXT = Color.WHITE;
	private static final Color EDGE_COLOR = Color.DARK_GRAY;
	private static final Color PATH_COLOR = new Color(220, 20, 60);
	private static final Stroke EDGE_STROKE = new BasicStroke(2.0f);
	private static final Stroke PATH_STROKE = new BasicStroke(3.5f);

	private final Graph graph;
	private ToolMode mode;
	private Node startNode;
	private Node endNode;
	private Node pendingEdgeFirst;
	private List<Node> highlightedPath;

	public GraphPanel(Graph graph) {
		this.graph = graph;
		this.mode = ToolMode.ADD_NODE;
		this.highlightedPath = new ArrayList<>();
		setBackground(Color.WHITE);
		setOpaque(true);

		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				handleClick(e.getPoint(), e.getButton());
			}
		});
	}

	public void setMode(ToolMode mode) {
		this.mode = mode;
		this.pendingEdgeFirst = null;
		repaint();
	}

	public ToolMode getMode() {
		return mode;
	}

	public Node getStartNode() {
		return startNode;
	}

	public Node getEndNode() {
		return endNode;
	}

	public void setStartNode(Node node) {
		this.startNode = node;
		repaint();
	}

	public void setEndNode(Node node) {
		this.endNode = node;
		repaint();
	}

	public void setHighlightedPath(List<Node> path) {
		this.highlightedPath = path != null ? new ArrayList<>(path) : new ArrayList<>();
		repaint();
	}

	public Graph getGraph() {
		return graph;
	}

	public void clearAll() {
		graph.clear();
		startNode = null;
		endNode = null;
		highlightedPath.clear();
		repaint();
	}

	private void handleClick(Point p, int button) {
		Node hit = findNodeAt(p);
		switch (mode) {
			case ADD_NODE -> {
				if (button == MouseEvent.BUTTON1) {
					Node node = new Node(p);
					graph.addNode(node);
					repaint();
				}
			}
			case ADD_EDGE -> {
				if (hit == null) return;
				if (pendingEdgeFirst == null) {
					pendingEdgeFirst = hit;
				} else {
					Node second = hit;
					if (pendingEdgeFirst != second) {
						String input = JOptionPane.showInputDialog(this, "Enter non-negative weight:", "1");
						if (input != null) {
							try {
								double w = Double.parseDouble(input);
								if (w < 0) throw new NumberFormatException();
								graph.addEdge(pendingEdgeFirst, second, w);
								repaint();
							} catch (NumberFormatException ex) {
								JOptionPane.showMessageDialog(this, "Invalid weight. Must be a non-negative number.");
							}
						}
					}
					pendingEdgeFirst = null;
				}
			}
			case SET_START -> {
				if (hit != null) {
					setStartNode(hit);
				}
			}
			case SET_END -> {
				if (hit != null) {
					setEndNode(hit);
				}
			}
			case NONE -> {}
		}
	}

	private Node findNodeAt(Point p) {
		for (Node n : graph.getNodes()) {
			Point np = n.getPosition();
			double dx = np.x - p.x;
			double dy = np.y - p.y;
			if (Math.hypot(dx, dy) <= NODE_RADIUS + 2) {
				return n;
			}
		}
		return null;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// Draw edges
		g2.setColor(EDGE_COLOR);
		g2.setStroke(EDGE_STROKE);
		for (Edge e : graph.getEdges()) {
			Point a = e.getFrom().getPosition();
			Point b = e.getTo().getPosition();
			g2.drawLine(a.x, a.y, b.x, b.y);
			// weight label
			String w = String.valueOf((e.getWeight() == (long) e.getWeight()) ? (long) e.getWeight() : e.getWeight());
			int mx = (a.x + b.x) / 2;
			int my = (a.y + b.y) / 2;
			g2.setColor(Color.BLACK);
			g2.drawString(w, mx + 4, my - 4);
			g2.setColor(EDGE_COLOR);
		}

		// Draw highlighted path on top
		if (highlightedPath != null && highlightedPath.size() > 1) {
			g2.setColor(PATH_COLOR);
			g2.setStroke(PATH_STROKE);
			for (int i = 0; i < highlightedPath.size() - 1; i++) {
				Point a = highlightedPath.get(i).getPosition();
				Point b = highlightedPath.get(i + 1).getPosition();
				g2.drawLine(a.x, a.y, b.x, b.y);
			}
		}

		// Draw nodes
		for (Node n : graph.getNodes()) {
			Point p = n.getPosition();
			boolean isStart = n.equals(startNode);
			boolean isEnd = n.equals(endNode);
			Color fill = NODE_COLOR;
			if (isStart) fill = new Color(46, 204, 113);
			if (isEnd) fill = new Color(231, 76, 60);

			g2.setColor(fill);
			g2.fillOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
			g2.setColor(Color.BLACK);
			g2.drawOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

			String label = String.valueOf(n.getId());
			FontMetrics fm = g2.getFontMetrics();
			int tx = p.x - fm.stringWidth(label) / 2;
			int ty = p.y + fm.getAscent() / 2 - 2;
			g2.setColor(NODE_TEXT);
			g2.drawString(label, tx, ty);
		}

		// Pending edge source highlight
		if (mode == ToolMode.ADD_EDGE && pendingEdgeFirst != null) {
			Point p = pendingEdgeFirst.getPosition();
			g2.setColor(new Color(255, 165, 0));
			g2.setStroke(new BasicStroke(2f));
			g2.drawOval(p.x - NODE_RADIUS - 3, p.y - NODE_RADIUS - 3, (NODE_RADIUS + 3) * 2, (NODE_RADIUS + 3) * 2);
		}

		g2.dispose();
	}
}


