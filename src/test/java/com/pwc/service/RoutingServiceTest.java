package com.pwc.service;

import com.pwc.loader.CountryDataLoader;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RoutingServiceTest {

    @Test
    void findsShortestRoute() {
        Map<String, List<String>> m = new HashMap<>();
        m.put("A", List.of("B"));
        m.put("B", List.of("A","C"));
        m.put("C", List.of("B","D"));
        m.put("D", List.of("C"));

        CountryDataLoader fakeLoader = new CountryDataLoader() {
            @Override
            public Map<String, List<String>> getAdjacency() {
                return m;
            }

            @Override
            public boolean contains(String cca3) {
                return m.containsKey(cca3);
            }
        };

        RoutingService service = new RoutingService(fakeLoader);
        List<String> route = service.findRoute("A", "D");
        assertNotNull(route);
        assertEquals(List.of("A","B","C","D"), route);
    }
}
