# Shortest Path in Graph (Dijkstra) - Java Swing

This project is a Java Swing application to build a graph with non-negative weights and find the shortest path between two nodes using Dijkstra's algorithm.

## Features
- Add nodes by clicking on the canvas
- Add weighted edges by selecting two nodes
- Set start and end nodes
- Compute and visualize the shortest path
- Save/Load graphs to/from a simple JSON file

## Requirements
- Java 11+ (JDK)
- Windows PowerShell (scripts provided)

## Build & Run

1) Compile:
```powershell
./scripts/compile.ps1
```

2) Run:
```powershell
./scripts/run.ps1
```

## Usage
- Use the toolbar buttons to select an action (Add Node, Add Edge, Set Start, Set End, Shortest Path, Save, Load, Clear)
- Add Node: Click anywhere on the canvas
- Add Edge: Click first node, then second node; enter weight (non-negative)
- Set Start/End: Click a node to mark
- Shortest Path: Runs Dijkstra and highlights the path

## Notes
- Edge weights must be non-negative for Dijkstra to be valid
- Saved JSON is a simple, minimal format without external libraries


