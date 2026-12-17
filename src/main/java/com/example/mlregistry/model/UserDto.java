package com.example.mlregistry.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

/** Les formats JSON d'un utilisateur : User Preview, User Full, création et mise à jour. */
public final class UserDto {

    private UserDto() {
    }

    /** User Preview : utilisateur inclus dans une liste ou dans une autre ressource. */
    public record Preview(UUID id, String title, String firstName, String lastName, String picture) {

        public static Preview from(User user) {
            return new Preview(user.getId(), user.getTitle(), user.getFirstName(),
                    user.getLastName(), user.getPicture());
        }
    }

    /** User Full : données complètes, retournées par l'id. */
    public record Full(
            UUID id,
            String title,
            String firstName,
            String lastName,
            String email,
            String organization,
            LocalDate dateOfBirth,
            Instant registerDate,
            String phone,
            String picture,
            LocationDto location
    ) {

        public static Full from(User user) {
            return new Full(user.getId(), user.getTitle(), user.getFirstName(), user.getLastName(),
                    user.getEmail(), user.getOrganization(), user.getDateOfBirth(),
                    user.getRegisterDate(), user.getPhone(), user.getPicture(),
                    LocationDto.from(user.getLocation()));
        }
    }

    /** Corps de POST /api/users. firstName, lastName et email sont obligatoires. */
    public record Create(
            @Pattern(regexp = "^(mr|miss|dr)?$", message = "title must be mr, miss, dr or empty")
            String title,
            @NotBlank @Size(min = 2, max = 50) String firstName,
            @NotBlank @Size(min = 2, max = 50) String lastName,
            @NotBlank @Email @Size(max = 254) String email,
            @Size(min = 2, max = 100) String organization,
            @ValidDateOfBirth LocalDate dateOfBirth,
            @Size(max = 100) String phone,
            @URL @Size(max = 500) String picture,
            @Valid LocationDto location
    ) {

        /** L'email est normalisé (espaces retirés, minuscules). */
        public User toEntity() {
            User user = new User();
            user.setTitle(title);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email.trim().toLowerCase(Locale.ROOT));
            user.setOrganization(organization);
            user.setDateOfBirth(dateOfBirth);
            user.setPhone(phone);
            user.setPicture(picture);
            user.setLocation(location == null ? null : location.toEntity());
            return user;
        }
    }

    /** Corps de PATCH /api/users/{id}. Tout est optionnel ; email n'est là que pour être refusé. */
    public record Update(
            @Pattern(regexp = "^(mr|miss|dr)?$", message = "title must be mr, miss, dr or empty")
            String title,
            @Size(min = 2, max = 50) String firstName,
            @Size(min = 2, max = 50) String lastName,
            String email, // interdit : refusé par le controller si non null
            @Size(min = 2, max = 100) String organization,
            @ValidDateOfBirth LocalDate dateOfBirth,
            @Size(max = 100) String phone,
            @URL @Size(max = 500) String picture,
            @Valid LocationDto location
    ) {

        /** Applique uniquement les champs présents. L'email n'est jamais touché. */
        public void applyTo(User user) {
            if (title != null) user.setTitle(title);
            if (firstName != null) user.setFirstName(firstName);
            if (lastName != null) user.setLastName(lastName);
            if (organization != null) user.setOrganization(organization);
            if (dateOfBirth != null) user.setDateOfBirth(dateOfBirth);
            if (phone != null) user.setPhone(phone);
            if (picture != null) user.setPicture(picture);
            if (location != null) {
                Location target = user.getLocation() != null ? user.getLocation() : new Location();
                location.applyTo(target);
                user.setLocation(target);
            }
        }
    }
}