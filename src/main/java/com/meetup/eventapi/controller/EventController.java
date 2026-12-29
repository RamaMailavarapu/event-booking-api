package com.meetup.eventapi.controller;

import com.meetup.eventapi.model.Event;
import com.meetup.eventapi.model.Rating;
import com.meetup.eventapi.service.BookingService;
import com.meetup.eventapi.service.EventService;
import com.meetup.eventapi.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    private final EventService eventService;
    private final BookingService bookingService;
    private final RatingService ratingService;

    public EventController(EventService eventService,
                           BookingService bookingService,
                           RatingService ratingService) {
        this.eventService = eventService;
        this.bookingService = bookingService;
        this.ratingService = ratingService;
    }

    @PostMapping
    public Event createEvent(@Valid @RequestBody Event event) {
        Event saved = eventService.createEvent(event);
        enrichEvent(saved, null);
        return saved;
    }

    @PostMapping("/submit")
    public Event submitEventRequest(@Valid @RequestBody Event event) {
        Event saved = eventService.submitEventRequest(event);
        enrichEvent(saved, event.getPublisherId());
        return saved;
    }

    @PutMapping("/{id}")
    public Event updateEvent(@PathVariable String id,
                             @Valid @RequestBody Event event) {
        Event updated = eventService.updateEvent(id, event);
        enrichEvent(updated, null);
        return updated;
    }

    @GetMapping
    public List<Event> getAllEvents(@RequestParam(required = false) String username) {
        List<Event> events = eventService.getAllEvents();
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @GetMapping("/admin/all")
    public List<Event> getAllEventsForAdmin(@RequestParam(required = false) String username) {
        List<Event> events = eventService.getAllEventsForAdmin();
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @GetMapping("/pending")
    public List<Event> getPendingEvents(@RequestParam(required = false) String username) {
        List<Event> events = eventService.getPendingEvents();
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @GetMapping("/my-submissions/{username}")
    public List<Event> getMySubmittedEvents(@PathVariable String username) {
        List<Event> events = eventService.getMySubmittedEvents(username);
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @PutMapping("/{id}/approve")
    public Event approveEvent(@PathVariable String id,
                              @RequestBody(required = false) Map<String, String> body) {
        String comment = body != null ? body.get("comment") : null;
        Event event = eventService.approveEvent(id, comment);
        enrichEvent(event, null);
        return event;
    }

    @PutMapping("/{id}/reject")
    public Event rejectEvent(@PathVariable String id,
                             @RequestBody(required = false) Map<String, String> body) {
        String comment = body != null ? body.get("comment") : null;
        Event event = eventService.rejectEvent(id, comment);
        enrichEvent(event, null);
        return event;
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable String id,
                              @RequestParam(required = false) String username) {
        Event event = eventService.getEventById(id);
        enrichEvent(event, username);
        return event;
    }

    @GetMapping("/search/type/{type}")
    public List<Event> searchByType(@PathVariable String type,
                                    @RequestParam(required = false) String username) {
        List<Event> events = eventService.searchByType(type);
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @GetMapping("/search/venue/{venue}")
    public List<Event> searchByVenue(@PathVariable String venue,
                                     @RequestParam(required = false) String username) {
        List<Event> events = eventService.searchByVenue(venue);
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @GetMapping("/search/date/{date}")
    public List<Event> searchByDate(@PathVariable String date,
                                    @RequestParam(required = false) String username) {
        List<Event> events = eventService.searchByDate(date);
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @PostMapping("/{id}/register")
    public Event registerForEvent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String username = body.get("username");
        Event event = bookingService.registerForEvent(id, username);
        enrichEvent(event, username);
        return event;
    }

    @DeleteMapping("/{id}/register")
    public Event unregisterFromEvent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String username = body.get("username");
        Event event = bookingService.unregisterFromEvent(id, username);
        enrichEvent(event, username);
        return event;
    }

    @GetMapping("/registered/{username}")
    public List<Event> getRegisteredEvents(@PathVariable String username) {
        List<Event> events = bookingService.getRegisteredEvents(username);
        events.forEach(event -> enrichEvent(event, username));
        return events;
    }

    @PostMapping("/{id}/rate")
    public Rating rateEvent(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        Integer rating = (Integer) body.get("rating");
        String comment = body.get("comment") != null ? body.get("comment").toString() : "";
        return ratingService.addRating(id, username, rating, comment);
    }

    @GetMapping("/{id}/ratings")
    public List<Rating> getRatingsForEvent(@PathVariable String id) {
        return ratingService.getRatingsForEvent(id);
    }

    @DeleteMapping("/{id}")
    public String deleteEvent(@PathVariable String id) {
        bookingService.deleteBookingsForEvent(id);
        ratingService.deleteRatingsForEvent(id);
        eventService.deleteEvent(id);
        return "Event deleted successfully";
    }

    private void enrichEvent(Event event, String username) {
        event.setRegisteredUsernames(bookingService.getRegisteredUsernamesForEvent(event.getId()));
        event.setAverageRating(ratingService.getAverageRating(event.getId()));
        event.setRatingCount(ratingService.getRatingCount(event.getId()));

        LocalDate eventDate = LocalDate.parse(event.getDate());
        boolean completed = eventDate.isBefore(LocalDate.now());
        event.setReviewAllowed(completed);

        if (username != null && !username.isBlank()) {
            event.setReviewSubmitted(ratingService.hasUserRated(event.getId(), username));
        } else {
            event.setReviewSubmitted(false);
        }

        if (event.getApprovalStatus() == null || event.getApprovalStatus().isBlank()) {
            event.setApprovalStatus("APPROVED");
        }

        if (event.getApprovalComment() == null || event.getApprovalComment().isBlank()) {
            if ("APPROVED".equalsIgnoreCase(event.getApprovalStatus())) {
                event.setApprovalComment("Approved");
            } else if ("PENDING".equalsIgnoreCase(event.getApprovalStatus())) {
                event.setApprovalComment("Waiting for admin approval");
            } else if ("REJECTED".equalsIgnoreCase(event.getApprovalStatus())) {
                event.setApprovalComment("Rejected by admin");
            }
        }
    }
}