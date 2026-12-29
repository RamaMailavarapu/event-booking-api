package com.meetup.eventapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
public class GeoNamesService {

    @Value("${geonames.username}")
    private String geoNamesUsername;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> searchPlace(String placeName) {
        String encodedPlace = URLEncoder.encode(placeName, StandardCharsets.UTF_8);
        String url = "http://api.geonames.org/searchJSON?q=" + encodedPlace
                + "&maxRows=1&username=" + geoNamesUsername;

        return restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {}
        ).getBody();
    }

    public Map<String, Object> getNearbyWikipedia(double lat, double lng) {
        String url = "http://api.geonames.org/findNearbyWikipediaJSON?lat=" + lat
                + "&lng=" + lng
                + "&maxRows=1&username=" + geoNamesUsername;

        return restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {}
        ).getBody();
    }

    @SuppressWarnings("unchecked")
    public String extractPlaceName(Map<String, Object> data) {
        if (data == null || !data.containsKey("geonames")) return null;
        List<Map<String, Object>> places = (List<Map<String, Object>>) data.get("geonames");
        if (places.isEmpty()) return null;
        Object name = places.get(0).get("name");
        return name != null ? name.toString() : null;
    }

    @SuppressWarnings("unchecked")
    public String extractCountryName(Map<String, Object> data) {
        if (data == null || !data.containsKey("geonames")) return null;
        List<Map<String, Object>> places = (List<Map<String, Object>>) data.get("geonames");
        if (places.isEmpty()) return null;
        Object country = places.get(0).get("countryName");
        return country != null ? country.toString() : null;
    }

    @SuppressWarnings("unchecked")
    public Double extractLat(Map<String, Object> data) {
        if (data == null || !data.containsKey("geonames")) return null;
        List<Map<String, Object>> places = (List<Map<String, Object>>) data.get("geonames");
        if (places.isEmpty()) return null;
        Object lat = places.get(0).get("lat");
        if (lat == null) return null;
        return Double.parseDouble(lat.toString());
    }

    @SuppressWarnings("unchecked")
    public Double extractLng(Map<String, Object> data) {
        if (data == null || !data.containsKey("geonames")) return null;
        List<Map<String, Object>> places = (List<Map<String, Object>>) data.get("geonames");
        if (places.isEmpty()) return null;
        Object lng = places.get(0).get("lng");
        if (lng == null) return null;
        return Double.parseDouble(lng.toString());
    }

    @SuppressWarnings("unchecked")
    public String extractNearbySummary(Map<String, Object> data) {
        if (data == null || !data.containsKey("geonames")) return null;
        List<Map<String, Object>> places = (List<Map<String, Object>>) data.get("geonames");
        if (places.isEmpty()) return null;

        Object title = places.get(0).get("title");
        Object summary = places.get(0).get("summary");

        String t = title != null ? title.toString() : "";
        String s = summary != null ? summary.toString() : "";

        if (t.isBlank() && s.isBlank()) {
            return null;
        }

        return (t + ": " + s).trim();
    }
}