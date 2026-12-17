package com.example.mlregistry.model;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Objet Location du sujet, en entrée comme en sortie. */
public record LocationDto(
        @Size(min = 5, max = 100) String street,
        @Size(min = 2, max = 30) String city,
        @Size(min = 2, max = 30) String state,
        @Size(min = 2, max = 30) String country,
        // Décalage horaire de -12:00 à +14:00, ex. +7:00, -1:00, +05:30
        @Pattern(regexp = "^[+-](0?\\d|1[0-4]):[0-5]\\d$",
                message = "timezone must be a valid offset such as +7:00 or -1:00")
        String timezone
) {

    public static LocationDto from(Location location) {
        if (location == null) {
            return null;
        }
        return new LocationDto(location.getStreet(), location.getCity(),
                location.getState(), location.getCountry(), location.getTimezone());
    }

    public Location toEntity() {
        return new Location(street, city, state, country, timezone);
    }

    /** Fusion champ par champ : seuls les champs non null modifient la localisation. */
    public void applyTo(Location location) {
        if (street != null) location.setStreet(street);
        if (city != null) location.setCity(city);
        if (state != null) location.setState(state);
        if (country != null) location.setCountry(country);
        if (timezone != null) location.setTimezone(timezone);
    }
}