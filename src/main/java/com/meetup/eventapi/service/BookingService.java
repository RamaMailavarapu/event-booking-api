package com.meetup.eventapi.service;

import com.meetup.eventapi.model.Booking;
import com.meetup.eventapi.model.Event;
import com.meetup.eventapi.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventService eventService;

    public BookingService(BookingRepository bookingRepository, EventService eventService) {
        this.bookingRepository = bookingRepository;
        this.eventService = eventService;
    }

    public Event registerForEvent(String eventId, String username) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("Username is required for registration");
        }

        Event event = eventService.getEventById(eventId);

        if (eventService.isEventCompleted(event.getDate())) {
            throw new RuntimeException("This event has already completed. Registration is closed.");
        }

        if (bookingRepository.findByEventIdAndUsername(eventId, username).isPresent()) {
            throw new RuntimeException("You have already registered for this event");
        }

        if (event.getRegisteredParticipants() >= event.getMaxParticipants()) {
            throw new RuntimeException("Event is full");
        }

        Booking booking = new Booking();
        booking.setEventId(eventId);
        booking.setEventTitle(event.getTitle());
        booking.setEventType(event.getType());
        booking.setUsername(username);
        booking.setBookingDate(LocalDateTime.now().toString());

        bookingRepository.save(booking);

        event.setRegisteredParticipants(event.getRegisteredParticipants() + 1);
        return eventService.saveEvent(event);
    }

    public Event unregisterFromEvent(String eventId, String username) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("Username is required for unregistering");
        }

        Event event = eventService.getEventById(eventId);

        if (eventService.isEventCompleted(event.getDate())) {
            throw new RuntimeException("This event has already completed. You cannot unregister now.");
        }

        Booking booking = bookingRepository.findByEventIdAndUsername(eventId, username)
                .orElseThrow(() -> new RuntimeException("You are not registered for this event"));

        bookingRepository.delete(booking);

        if (event.getRegisteredParticipants() > 0) {
            event.setRegisteredParticipants(event.getRegisteredParticipants() - 1);
        }

        return eventService.saveEvent(event);
    }

    public List<Event> getRegisteredEvents(String username) {
        List<Booking> bookings = bookingRepository.findByUsername(username);
        List<Event> events = new ArrayList<>();

        for (Booking booking : bookings) {
            try {
                Event event = eventService.getEventById(booking.getEventId());
                events.add(event);
            } catch (Exception ignored) {
            }
        }

        return events;
    }

    public boolean isUserRegistered(String eventId, String username) {
        return bookingRepository.findByEventIdAndUsername(eventId, username).isPresent();
    }

    public List<String> getRegisteredUsernamesForEvent(String eventId) {
        List<Booking> bookings = bookingRepository.findByEventId(eventId);
        List<String> usernames = new ArrayList<>();

        for (Booking booking : bookings) {
            usernames.add(booking.getUsername());
        }

        return usernames;
    }

    public void deleteBookingsForEvent(String eventId) {
        bookingRepository.deleteByEventId(eventId);
    }
}