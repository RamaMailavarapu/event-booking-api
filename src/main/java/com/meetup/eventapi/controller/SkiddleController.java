/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.meetup.eventapi.controller;

import com.meetup.eventapi.service.SkiddleService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/skiddle")
@CrossOrigin("*")
public class SkiddleController {

    private final SkiddleService skiddleService;

    public SkiddleController(SkiddleService skiddleService) {
        this.skiddleService = skiddleService;
    }

    @GetMapping("/events")
    public Map getEvents(@RequestParam String city) {
        return skiddleService.searchEvents(city);
    }
}
