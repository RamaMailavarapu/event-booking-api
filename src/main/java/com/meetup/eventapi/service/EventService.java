package com.meetup.eventapi.service;

import com.meetup.eventapi.model.Event;
import com.meetup.eventapi.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final WeatherService weatherService;
    private final GeoNamesService geoNamesService;

    public EventService(EventRepository eventRepository,
                        WeatherService weatherService,
                        GeoNamesService geoNamesService) {
        this.eventRepository = eventRepository;
        this.weatherService = weatherService;
        this.geoNamesService = geoNamesService;
    }

    public Event createEvent(Event event) {
        event.setId(null);

        if (event.getRegisteredParticipants() < 0) {
            event.setRegisteredParticipants(0);
        }

        if (event.getRegisteredUsernames() == null) {
            event.setRegisteredUsernames(new ArrayList<>());
        }

        event.setApprovalStatus("APPROVED");
        event.setApprovalComment("Created by admin");

        enrichWeather(event);
        enrichGeoData(event);

        return eventRepository.save(event);
    }

    public Event submitEventRequest(Event event) {
        event.setId(null);

        if (event.getRegisteredParticipants() < 0) {
            event.setRegisteredParticipants(0);
        }

        if (event.getRegisteredUsernames() == null) {
            event.setRegisteredUsernames(new ArrayList<>());
        }

        event.setApprovalStatus("PENDING");
        event.setApprovalComment("Waiting for admin approval");

        enrichWeather(event);
        enrichGeoData(event);

        return eventRepository.save(event);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll()
                .stream()
                .filter(e ->
                        e.getApprovalStatus() == null ||
                        e.getApprovalStatus().isBlank() ||
                        "APPROVED".equalsIgnoreCase(e.getApprovalStatus()))
                .collect(Collectors.toList());
    }

    public List<Event> getAllEventsForAdmin() {
        return eventRepository.findAll()
                .stream()
                .filter(e ->
                        e.getApprovalStatus() == null ||
                        e.getApprovalStatus().isBlank() ||
                        "APPROVED".equalsIgnoreCase(e.getApprovalStatus()))
                .collect(Collectors.toList());
    }

    public Event getEventById(String id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    public List<Event> getPendingEvents() {
        return eventRepository.findAll()
                .stream()
                .filter(e -> "PENDING".equalsIgnoreCase(e.getApprovalStatus()))
                .collect(Collectors.toList());
    }

    public List<Event> getMySubmittedEvents(String username) {
        return eventRepository.findByPublisherId(username);
    }

    public Event approveEvent(String id, String comment) {
        Event event = getEventById(id);
        event.setApprovalStatus("APPROVED");
        event.setApprovalComment(
                comment == null || comment.isBlank()
                        ? "Approved by admin"
                        : comment
        );
        return eventRepository.save(event);
    }

    public Event rejectEvent(String id, String comment) {
        Event event = getEventById(id);
        event.setApprovalStatus("REJECTED");
        event.setApprovalComment(
                comment == null || comment.isBlank()
                        ? "Rejected by admin"
                        : comment
        );
        return eventRepository.save(event);
    }

    public List<Event> searchByType(String type) {
        return eventRepository.findByTypeIgnoreCase(type)
                .stream()
                .filter(e ->
                        e.getApprovalStatus() == null ||
                        e.getApprovalStatus().isBlank() ||
                        "APPROVED".equalsIgnoreCase(e.getApprovalStatus()))
                .collect(Collectors.toList());
    }

    public List<Event> searchByVenue(String venue) {
        return eventRepository.findByVenueIgnoreCase(venue)
                .stream()
                .filter(e ->
                        e.getApprovalStatus() == null ||
                        e.getApprovalStatus().isBlank() ||
                        "APPROVED".equalsIgnoreCase(e.getApprovalStatus()))
                .collect(Collectors.toList());
    }

    public List<Event> searchByDate(String date) {
        return eventRepository.findByDate(date)
                .stream()
                .filter(e ->
                        e.getApprovalStatus() == null ||
                        e.getApprovalStatus().isBlank() ||
                        "APPROVED".equalsIgnoreCase(e.getApprovalStatus()))
                .collect(Collectors.toList());
    }

    public void deleteEvent(String id) {
        eventRepository.deleteById(id);
    }

    public Event updateEvent(String id, Event updatedEvent) {
        Event existing = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        existing.setTitle(updatedEvent.getTitle());
        existing.setType(updatedEvent.getType());
        existing.setDate(updatedEvent.getDate());
        existing.setVenue(updatedEvent.getVenue());
        existing.setCost(updatedEvent.getCost());
        existing.setMaxParticipants(updatedEvent.getMaxParticipants());
        existing.setDescription(updatedEvent.getDescription());

        if (existing.getRegisteredUsernames() == null) {
            existing.setRegisteredUsernames(new ArrayList<>());
        }

        enrichWeather(existing);
        enrichGeoData(existing);

        return eventRepository.save(existing);
    }

    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    public boolean isEventCompleted(String eventDate) {
        try {
            LocalDate date = LocalDate.parse(eventDate);
            return date.isBefore(LocalDate.now());
        } catch (Exception e) {
            return false;
        }
    }

    private void enrichWeather(Event event) {
        try {
            Map<String, Object> weatherData = weatherService.getCurrentWeather(event.getVenue());

            event.setWeatherDescription(weatherService.extractWeatherDescription(weatherData));
            event.setTemperature(weatherService.extractTemperature(weatherData));
            event.setWeatherCity(weatherService.extractCityName(weatherData));
        } catch (Exception e) {
            event.setWeatherDescription("Weather unavailable");
            event.setTemperature(null);
            event.setWeatherCity(event.getVenue());
        }
    }

    private void enrichGeoData(Event event) {
        try {
            Map<String, Object> geoData = geoNamesService.searchPlace(event.getVenue());

            event.setGeoName(geoNamesService.extractPlaceName(geoData));
            event.setGeoCountry(geoNamesService.extractCountryName(geoData));
            event.setGeoLat(geoNamesService.extractLat(geoData));
            event.setGeoLng(geoNamesService.extractLng(geoData));

            if (event.getGeoLat() != null && event.getGeoLng() != null) {
                Map<String, Object> nearbyData = geoNamesService.getNearbyWikipedia(event.getGeoLat(), event.getGeoLng());
                String nearbySummary = geoNamesService.extractNearbySummary(nearbyData);
                event.setNearbyPlaceSummary(
                        nearbySummary != null ? nearbySummary : "No nearby place info found"
                );
            } else {
                event.setNearbyPlaceSummary("No nearby place info found");
            }

        } catch (Exception e) {
            event.setGeoName(event.getVenue());
            event.setGeoCountry(null);
            event.setGeoLat(null);
            event.setGeoLng(null);
            event.setNearbyPlaceSummary("Location info unavailable");
        }
    }
}