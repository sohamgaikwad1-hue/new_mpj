package com.campus.service;

import com.campus.dao.FacilityDAO;
import com.campus.model.Facility;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class NavigationService {
    private final FacilityDAO facilityDAO = new FacilityDAO();

    public List<Facility> searchFacilities(String keyword, String type, String building, String floor) throws SQLException {
        return facilityDAO.search(keyword, type, building, floor);
    }

    public List<Facility> allFacilities() throws SQLException {
        return facilityDAO.search("", "", "", "");
    }

    public Facility findFacilityById(int facilityId) throws SQLException {
        return facilityDAO.findById(facilityId);
    }

    public String buildDirectionText(Facility facility) {
        return "Go to " + facility.getBuilding() + ", room " + facility.getRoomNo()
                + " (" + facility.getType() + ").";
    }

    public String shortestPathText(Facility source, Facility target, List<Facility> allFacilities) {
        if (source == null || target == null) {
            return "";
        }
        if (source.getFacilityId() == target.getFacilityId()) {
            return "You are already at " + target.getRoomNo() + ".";
        }

        Graph graph = buildGraph(allFacilities);
        String start = roomNode(source.getFacilityId());
        String end = roomNode(target.getFacilityId());

        PathResult result = dijkstra(graph, start, end);
        if (result.path.isEmpty()) {
            return "No route available.";
        }

        List<String> steps = new ArrayList<>();
        for (String node : result.path) {
            if (node.startsWith("ROOM_")) {
                int id = Integer.parseInt(node.substring(5));
                Facility f = findByIdSafe(id, allFacilities);
                if (f != null) {
                    steps.add(f.getRoomNo());
                }
            } else if (node.startsWith("FLOOR_")) {
                steps.add("Floor " + node.substring(6));
            }
        }
        return "Shortest path (" + result.distance + " units): " + String.join(" -> ", steps);
    }

    private Graph buildGraph(List<Facility> allFacilities) {
        Graph graph = new Graph();
        Set<Integer> floors = new HashSet<>();

        for (Facility facility : allFacilities) {
            String roomNode = roomNode(facility.getFacilityId());
            String floorNode = floorNode(facility.getFloorNo());
            floors.add(facility.getFloorNo());
            graph.addEdge(roomNode, floorNode, 1);
            graph.addEdge(floorNode, roomNode, 1);
        }

        List<Integer> sortedFloors = new ArrayList<>(floors);
        sortedFloors.sort(Integer::compareTo);
        for (int i = 0; i < sortedFloors.size() - 1; i++) {
            String f1 = floorNode(sortedFloors.get(i));
            String f2 = floorNode(sortedFloors.get(i + 1));
            graph.addEdge(f1, f2, 2);
            graph.addEdge(f2, f1, 2);
        }
        return graph;
    }

    private PathResult dijkstra(Graph graph, String source, String target) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));

        dist.put(source, 0);
        pq.add(new Node(source, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            if (current.distance > dist.getOrDefault(current.name, Integer.MAX_VALUE)) {
                continue;
            }
            if (current.name.equals(target)) {
                break;
            }
            for (Edge edge : graph.edges(current.name)) {
                int nd = current.distance + edge.weight;
                if (nd < dist.getOrDefault(edge.to, Integer.MAX_VALUE)) {
                    dist.put(edge.to, nd);
                    prev.put(edge.to, current.name);
                    pq.add(new Node(edge.to, nd));
                }
            }
        }

        List<String> path = new ArrayList<>();
        if (!dist.containsKey(target)) {
            return new PathResult(path, -1);
        }
        String at = target;
        while (at != null) {
            path.add(0, at);
            at = prev.get(at);
        }
        return new PathResult(path, dist.get(target));
    }

    private Facility findByIdSafe(int id, List<Facility> facilities) {
        for (Facility facility : facilities) {
            if (facility.getFacilityId() == id) {
                return facility;
            }
        }
        return null;
    }

    private String roomNode(int id) {
        return "ROOM_" + id;
    }

    private String floorNode(int floorNo) {
        return "FLOOR_" + floorNo;
    }

    private static class Graph {
        private final Map<String, List<Edge>> adj = new HashMap<>();

        void addEdge(String from, String to, int weight) {
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(new Edge(to, weight));
        }

        List<Edge> edges(String node) {
            return adj.getOrDefault(node, List.of());
        }
    }

    private static class Edge {
        final String to;
        final int weight;

        Edge(String to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    private static class Node {
        final String name;
        final int distance;

        Node(String name, int distance) {
            this.name = name;
            this.distance = distance;
        }
    }

    private static class PathResult {
        final List<String> path;
        final int distance;

        PathResult(List<String> path, int distance) {
            this.path = path;
            this.distance = distance;
        }
    }
}
