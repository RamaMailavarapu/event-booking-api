/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.meetup.eventapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class WeatherService {

    @Value("${openweather.api.key}")
    private String apiKey;

    public Map<String, Object> getCurrentWeather(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city
                + "&appid="
                + apiKey
                + "&units=metric";

        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, Map.class);
    }

    public String extractWeatherDescription(Map<String, Object> weatherData) {
        List<Map<String, Object>> weatherList =
                (List<Map<String, Object>>) weatherData.get("weather");

        if (weatherList != null && !weatherList.isEmpty()) {
            Object description = weatherList.get(0).get("description");
            return description != null ? description.toString() : null;
        }
        return null;
    }

    public Double extractTemperature(Map<String, Object> weatherData) {
        Map<String, Object> main = (Map<String, Object>) weatherData.get("main");

        if (main != null && main.get("temp") != null) {
            return Double.valueOf(main.get("temp").toString());
        }
        return null;
    }

    public String extractCityName(Map<String, Object> weatherData) {
        Object name = weatherData.get("name");
        return name != null ? name.toString() : null;
    }
}