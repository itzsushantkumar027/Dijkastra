package graph;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;

public class Main {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(Main::createAndShow);
	}

	private static void createAndShow() {
		JFrame frame = new JFrame("Shortest Path - Dijkstra");
		frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		frame.setSize(1000, 700);
		frame.setLocationRelativeTo(null);

		Graph graph = new Graph();
		GraphPanel panel = new GraphPanel(graph);

		JToolBar toolbar = new JToolBar();
		toolbar.setFloatable(false);

		JButton addNodeBtn = new JButton("Add Node");
		JButton addEdgeBtn = new JButton("Add Edge");
		JButton setStartBtn = new JButton("Set Start");
		JButton setEndBtn = new JButton("Set End");
		JButton runBtn = new JButton("Shortest Path");
		JButton clearBtn = new JButton("Clear");
		JButton saveBtn = new JButton("Save");
		JButton loadBtn = new JButton("Load");

		addNodeBtn.addActionListener(e -> panel.setMode(GraphPanel.ToolMode.ADD_NODE));
		addEdgeBtn.addActionListener(e -> panel.setMode(GraphPanel.ToolMode.ADD_EDGE));
		setStartBtn.addActionListener(e -> panel.setMode(GraphPanel.ToolMode.SET_START));
		setEndBtn.addActionListener(e -> panel.setMode(GraphPanel.ToolMode.SET_END));
		clearBtn.addActionListener(e -> panel.clearAll());

		runBtn.addActionListener((ActionEvent e) -> {
			Node start = panel.getStartNode();
			Node end = panel.getEndNode();
			if (start == null || end == null) {
				JOptionPane.showMessageDialog(frame, "Please set both Start and End nodes.");
				return;
			}
			Dijkstra.Result result = Dijkstra.shortestPaths(graph, start);
			double dist = result.distanceByNode.getOrDefault(end, Double.POSITIVE_INFINITY);
			if (Double.isInfinite(dist)) {
				JOptionPane.showMessageDialog(frame, "No path found between selected nodes.");
				panel.setHighlightedPath(List.of());
			} else {
				List<Node> path = result.buildPath(end);
				panel.setHighlightedPath(path);
				String msg = "Shortest distance: " + (dist == (long) dist ? (long) dist : dist);
				JOptionPane.showMessageDialog(frame, msg);
			}
		});

		saveBtn.addActionListener(e -> {
			JFileChooser chooser = new JFileChooser();
			int rv = chooser.showSaveDialog(frame);
			if (rv == JFileChooser.APPROVE_OPTION) {
				File f = chooser.getSelectedFile();
				try {
					JsonIO.save(graph, f);
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(frame, "Failed to save: " + ex.getMessage());
				}
			}
		});

		loadBtn.addActionListener(e -> {
			JFileChooser chooser = new JFileChooser();
			int rv = chooser.showOpenDialog(frame);
			if (rv == JFileChooser.APPROVE_OPTION) {
				File f = chooser.getSelectedFile();
				try {
					JsonIO.loadInto(graph, f);
					panel.setStartNode(null);
					panel.setEndNode(null);
					panel.setHighlightedPath(List.of());
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(frame, "Failed to load: " + ex.getMessage());
				}
			}
		});

		toolbar.add(addNodeBtn);
		toolbar.add(addEdgeBtn);
		toolbar.add(setStartBtn);
		toolbar.add(setEndBtn);
		toolbar.add(runBtn);
		toolbar.add(clearBtn);
		toolbar.add(saveBtn);
		toolbar.add(loadBtn);

		frame.setLayout(new BorderLayout());
		frame.add(toolbar, BorderLayout.NORTH);
		frame.add(panel, BorderLayout.CENTER);
		frame.setVisible(true);
	}
}


