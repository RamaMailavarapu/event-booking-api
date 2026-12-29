/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.meetup.eventapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class SkiddleService {

    @Value("${skiddle.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map searchEvents(String city) {

        String url =
                "https://www.skiddle.com/api/v1/events/search" +
                "?api_key=" + apiKey +
                "&keyword=" + city +
                "&radius=10";

        return restTemplate.getForObject(url, Map.class);
    }
}
