package com.pwc.service;

import com.pwc.loader.CountryDataLoader;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RoutingService {

    private final CountryDataLoader loader;

    public RoutingService(CountryDataLoader loader) {
        this.loader = loader;
    }

    /**
     * Find the shortest land route (fewest border crossings) between two countries.
     *
     * Approach: Breadth-First Search (BFS) on an in-memory adjacency map built from
     * country border data. BFS guarantees the shortest path in an unweighted graph
     * (fewest edges i.e. border crossings).
     *
     * Complexity: O(V + E) where V is number of countries and E is number of border links.
     *
     * Returns an ordered list of `cca3` codes from origin -> ... -> destination,
     * or null if origin/destination are invalid or no land route exists.
     */
    public List<String> findRoute(String origin, String destination) {
        // 1) Basic validation: both origin and destination must be provided
        if (origin == null || destination == null) return null;

        // Normalize inputs to upper-case `CCA3` codes to match loader keys
        origin = origin.toUpperCase(Locale.ROOT);
        destination = destination.toUpperCase(Locale.ROOT);

        // 2) Retrieve adjacency map (country -> list of bordering country cca3 codes)
        Map<String, List<String>> adj = loader.getAdjacency();

        // If either code doesn't exist in our loaded data, we cannot compute a route
        if (!adj.containsKey(origin) || !adj.containsKey(destination)) return null;

        /*
         * 3) BFS initialization
         * `q` is the frontier queue
         * `parent` maps a discovered country to the country we came from; it also
         *  acts as the 'visited' set (presence == visited)
         */
        Queue<String> q = new LinkedList<>();
        Map<String, String> parent = new HashMap<>(); // child -> parent

        // Start from the origin country
        q.add(origin);
        parent.put(origin, null); // origin has no parent

        // 4) BFS loop: expand level by level until we find destination or exhaust graph
        while (!q.isEmpty()) {
            String cur = q.poll();

            // Check if we've arrived at destination; if so reconstruct path
            if (cur.equals(destination)) {
                List<String> path = new ArrayList<>();
                // Walk backwards from destination to origin via parent links
                for (String at = destination; at != null; at = parent.get(at)) {
                    path.add(at);
                }
                // Reverse to return origin -> ... -> destination
                Collections.reverse(path);
                return path;
            }

            // Explore neighbors (bordering countries). For each neighbor:
            // - if not visited (not in parent map), record its parent and enqueue it
            for (String nb : adj.getOrDefault(cur, Collections.emptyList())) {
                if (!parent.containsKey(nb)) {
                    parent.put(nb, cur); // mark visited and remember path
                    q.add(nb); // add to frontier for further expansion
                }
            }
        }

        // 5) No path found after full BFS traversal
        return null;
    }
}
