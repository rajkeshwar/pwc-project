package com.pwc.controller;

import com.pwc.loader.CountryDataLoader;
import com.pwc.service.RoutingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/routing")
public class RouteController {

    private final RoutingService routingService;
    private final CountryDataLoader loader;

    public RouteController(RoutingService routingService, CountryDataLoader loader) {
        this.routingService = routingService;
        this.loader = loader;
    }

    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<?> route(@PathVariable String origin, @PathVariable String destination) {
        origin = origin.toUpperCase();
        destination = destination.toUpperCase();
        if (!loader.contains(origin) || !loader.contains(destination)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid origin or destination code"));
        }
        List<String> route = routingService.findRoute(origin, destination);
        if (route == null) return ResponseEntity.badRequest().body(Map.of("error", "No land route found"));
        return ResponseEntity.ok(Map.of("route", route));
    }
}
