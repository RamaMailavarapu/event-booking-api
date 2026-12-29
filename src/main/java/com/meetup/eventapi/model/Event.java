package com.meetup.eventapi.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "events")
public class Event {

    @Id
    private String id;

    @NotBlank
    private String publisherId;

    @NotBlank
    private String title;

    @NotBlank
    private String type;

    @NotBlank
    private String date;

    @NotBlank
    private String venue;

    @Min(0)
    private double cost;

    @Min(1)
    private int maxParticipants;

    @Min(0)
    private int registeredParticipants;

    private String description;

    private String weatherDescription;
    private Double temperature;
    private String weatherCity;

    private List<String> registeredUsernames = new ArrayList<>();

    private Double averageRating = 0.0;
    private Integer ratingCount = 0;

    private Boolean reviewAllowed = false;
    private Boolean reviewSubmitted = false;

    private String geoName;
    private String geoCountry;
    private Double geoLat;
    private Double geoLng;
    private String nearbyPlaceSummary;

    private String approvalStatus; 
    private String approvalComment; 
}