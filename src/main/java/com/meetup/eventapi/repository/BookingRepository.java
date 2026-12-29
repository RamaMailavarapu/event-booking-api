/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.meetup.eventapi.repository;

import com.meetup.eventapi.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends MongoRepository<Booking, String> {

    Optional<Booking> findByEventIdAndUsername(String eventId, String username);

    List<Booking> findByUsername(String username);

    List<Booking> findByEventId(String eventId);

    void deleteByEventId(String eventId);

    void deleteByEventIdAndUsername(String eventId, String username);
}