package graph;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonIO {
	public static void save(Graph graph, File file) throws IOException {
		StringBuilder sb = new StringBuilder();
		sb.append("{\n");
		sb.append("  \"nodes\": [\n");
		for (int i = 0; i < graph.getNodes().size(); i++) {
			Node n = graph.getNodes().get(i);
			Point p = n.getPosition();
			sb.append("    {\"id\": ").append(n.getId())
				.append(", \"x\": ").append(p.x)
				.append(", \"y\": ").append(p.y).append("}");
			if (i < graph.getNodes().size() - 1) sb.append(",");
			sb.append("\n");
		}
		sb.append("  ],\n");
		sb.append("  \"edges\": [\n");
		for (int i = 0; i < graph.getEdges().size(); i++) {
			Edge e = graph.getEdges().get(i);
			sb.append("    {\"from\": ").append(e.getFrom().getId())
				.append(", \"to\": ").append(e.getTo().getId())
				.append(", \"w\": ").append(e.getWeight()).append("}");
			if (i < graph.getEdges().size() - 1) sb.append(",");
			sb.append("\n");
		}
		sb.append("  ]\n");
		sb.append("}\n");

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
			bw.write(sb.toString());
		}
	}

	public static void loadInto(Graph graph, File file) throws IOException {
		StringBuilder sb = new StringBuilder();
		try (BufferedReader br = new BufferedReader(new FileReader(file))) {
			String line;
			while ((line = br.readLine()) != null) {
				sb.append(line).append('\n');
			}
		}
		String json = sb.toString();

		// Very small hand-rolled parser for our limited schema
		List<Map<String, String>> nodeObjs = extractArrayOfObjects(json, "nodes");
		List<Map<String, String>> edgeObjs = extractArrayOfObjects(json, "edges");

		// Reset graph
		graph.clear();

		Map<Integer, Node> idToNode = new HashMap<>();
		for (Map<String, String> o : nodeObjs) {
			int id = Integer.parseInt(o.get("id"));
			int x = Integer.parseInt(o.get("x"));
			int y = Integer.parseInt(o.get("y"));
			Node n = new Node(new Point(x, y));
			// Note: Node auto-ids; we ignore persisted ids for simplicity in this small app
			graph.addNode(n);
			idToNode.put(id, n);
		}

		for (Map<String, String> o : edgeObjs) {
			int from = Integer.parseInt(o.get("from"));
			int to = Integer.parseInt(o.get("to"));
			double w = Double.parseDouble(o.get("w"));
			Node a = idToNode.get(from);
			Node b = idToNode.get(to);
			if (a != null && b != null) {
				graph.addEdge(a, b, w);
			}
		}
	}

	private static List<Map<String, String>> extractArrayOfObjects(String json, String key) {
		List<Map<String, String>> result = new ArrayList<>();
		int keyIdx = json.indexOf('"' + key + '"');
		if (keyIdx < 0) return result;
		int arrStart = json.indexOf('[', keyIdx);
		int arrEnd = findMatching(json, arrStart, '[', ']');
		if (arrStart < 0 || arrEnd < 0) return result;
		String arr = json.substring(arrStart + 1, arrEnd);

		int i = 0;
		while (i < arr.length()) {
			int objStart = arr.indexOf('{', i);
			if (objStart < 0) break;
			int objEnd = findMatching(arr, objStart, '{', '}');
			if (objEnd < 0) break;
			String obj = arr.substring(objStart + 1, objEnd);
			Map<String, String> map = new HashMap<>();
			for (String part : obj.split(",")) {
				String[] kv = part.split(":");
				if (kv.length >= 2) {
					String k = strip(kv[0]);
					String v = strip(joinTail(kv));
					map.put(unquote(k), unquote(v));
				}
			}
			result.add(map);
			i = objEnd + 1;
		}
		return result;
	}

	private static int findMatching(String s, int start, char open, char close) {
		if (start < 0 || start >= s.length() || s.charAt(start) != open) return -1;
		int depth = 0;
		for (int i = start; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == open) depth++;
			else if (c == close) {
				depth--;
				if (depth == 0) return i;
			}
		}
		return -1;
	}

	private static String strip(String s) {
		return s.trim();
	}

	private static String unquote(String s) {
		if (s.startsWith("\"") && s.endsWith("\"")) {
			return s.substring(1, s.length() - 1);
		}
		return s;
	}

	private static String joinTail(String[] parts) {
		StringBuilder sb = new StringBuilder();
		for (int i = 1; i < parts.length; i++) {
			if (i > 1) sb.append(":");
			sb.append(parts[i]);
		}
		return sb.toString();
	}
}


