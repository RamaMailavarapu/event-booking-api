package com.meetup.eventapi.repository;

import com.meetup.eventapi.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EventRepository extends MongoRepository<Event, String> {

    List<Event> findByTypeIgnoreCase(String type);

    List<Event> findByVenueIgnoreCase(String venue);

    List<Event> findByDate(String date);

    List<Event> findByApprovalStatus(String approvalStatus);

    List<Event> findByPublisherId(String publisherId);
}