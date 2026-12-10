package com.flightsystem.service;

import com.flightsystem.model.PathResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RouteGraphService {

    private final JdbcTemplate jdbcTemplate;

    public RouteGraphService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PathResponse findShortestPath(
            String source,
            String destination) {

        Map<String, List<String>> graph =
                buildGraph();

        Queue<String> queue =
                new LinkedList<>();

        Map<String, String> parent =
                new HashMap<>();

        Set<String> visited =
                new HashSet<>();

        queue.add(source);
        visited.add(source);

        while (!queue.isEmpty()) {

            String current =
                    queue.poll();

            if (current.equals(destination)) {
                break;
            }

            List<String> neighbors =
                    graph.getOrDefault(
                            current,
                            new ArrayList<>());

            for (String neighbor : neighbors) {

                if (!visited.contains(
                        neighbor)) {

                    visited.add(neighbor);

                    parent.put(
                            neighbor,
                            current);

                    queue.add(neighbor);
                }
            }
        }

        if (!visited.contains(destination)) {
            return null;
        }

        List<String> path =
                new ArrayList<>();

        String current =
                destination;

        while (current != null) {

            path.add(current);

            current =
                    parent.get(current);
        }

        Collections.reverse(path);

        PathResponse response =
                new PathResponse();

        response.setPath(path);

        response.setStops(
                path.size() - 2);

        return response;
    }

    private Map<String, List<String>>
    buildGraph() {

        String sql = """
                SELECT
                source_airport_code,
                destination_airport_code
                FROM route
                """;

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList(sql);

        Map<String, List<String>> graph =
                new HashMap<>();

        for (Map<String, Object> row : rows) {

            String source =
                    (String) row.get(
                            "source_airport_code");

            String destination =
                    (String) row.get(
                            "destination_airport_code");

            graph.computeIfAbsent(
                    source,
                    k -> new ArrayList<>())
                    .add(destination);
        }

        return graph;
    }
}