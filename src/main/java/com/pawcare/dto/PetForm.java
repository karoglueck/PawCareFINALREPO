package com.pawcare.dto;

import com.pawcare.model.Species;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Data for registering a pet. ownerId is only used when staff register a pet for someone. */
public record PetForm(Long ownerId, String name, Species species, String breed, LocalDate birthDate,
                      BigDecimal weightKg, String microchipNumber) {
}
