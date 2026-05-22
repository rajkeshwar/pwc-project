package com.pwc.loader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pwc.model.Country;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class CountryDataLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    private Map<String, List<String>> adjacency = new HashMap<>();

    @Value("${countries.data.url}")
    private String dataUrl;

    @PostConstruct
    public void init() {
        List<Country> countries = null;
        try (InputStream is = new URL(dataUrl).openStream()) {
            countries = mapper.readValue(is, new TypeReference<List<Country>>() {});
        } catch (Exception e) {
            try (InputStream is = new ClassPathResource("countries.json").getInputStream()) {
                countries = mapper.readValue(is, new TypeReference<List<Country>>() {});
            } catch (Exception ex) {
                throw new RuntimeException("Failed to load countries data", ex);
            }
        }
        buildMap(countries);
    }

    private void buildMap(List<Country> countries) {
        if (countries == null) return;
        adjacency = countries.stream()
                .filter(c -> c.getCca3() != null)
                .collect(Collectors.toMap(c -> c.getCca3().toUpperCase(),
                        c -> Optional.ofNullable(c.getBorders()).orElse(Collections.emptyList()).stream().map(String::toUpperCase).collect(Collectors.toList())));
    }

    public Map<String, List<String>> getAdjacency() {
        return adjacency;
    }

    public boolean contains(String cca3) {
        return adjacency.containsKey(cca3);
    }
}
