/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.meetup.eventapi.service;

import com.meetup.eventapi.model.Event;
import com.meetup.eventapi.model.Rating;
import com.meetup.eventapi.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final BookingService bookingService;
    private final EventService eventService;

    public RatingService(RatingRepository ratingRepository,
                         BookingService bookingService,
                         EventService eventService) {
        this.ratingRepository = ratingRepository;
        this.bookingService = bookingService;
        this.eventService = eventService;
    }

    public Rating addRating(String eventId, String username, int ratingValue, String comment) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("Username is required");
        }

        if (ratingValue < 1 || ratingValue > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        if (!bookingService.isUserRegistered(eventId, username)) {
            throw new RuntimeException("Only registered users can rate this event");
        }

        Event event = eventService.getEventById(eventId);

        LocalDate eventDate = LocalDate.parse(event.getDate());
        LocalDate today = LocalDate.now();

        if (!eventDate.isBefore(today)) {
            throw new RuntimeException("You can review this event only after it is completed");
        }

        if (ratingRepository.findByEventIdAndUsername(eventId, username).isPresent()) {
            throw new RuntimeException("You have already reviewed this event");
        }

        Rating rating = new Rating();
        rating.setEventId(eventId);
        rating.setEventTitle(event.getTitle());
        rating.setUsername(username);
        rating.setRating(ratingValue);
        rating.setComment(comment);
        rating.setRatedAt(LocalDateTime.now().toString());

        return ratingRepository.save(rating);
    }

    public List<Rating> getRatingsForEvent(String eventId) {
        return ratingRepository.findByEventId(eventId);
    }

    public double getAverageRating(String eventId) {
        List<Rating> ratings = ratingRepository.findByEventId(eventId);

        if (ratings.isEmpty()) {
            return 0.0;
        }

        int total = 0;
        for (Rating rating : ratings) {
            total += rating.getRating();
        }

        return (double) total / ratings.size();
    }

    public int getRatingCount(String eventId) {
        return ratingRepository.findByEventId(eventId).size();
    }

    public boolean hasUserRated(String eventId, String username) {
        Optional<Rating> existing = ratingRepository.findByEventIdAndUsername(eventId, username);
        return existing.isPresent();
    }

    public void deleteRatingsForEvent(String eventId) {
        ratingRepository.deleteByEventId(eventId);
    }
}