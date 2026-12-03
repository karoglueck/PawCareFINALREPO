package com.pawcare.dto;

import com.pawcare.model.Owner;
import java.math.BigDecimal;

public record OwnerView(Long id, String code, String name, String email, String phone, BigDecimal budgetLimit,
                        int numberOfPets) {

    public static OwnerView from(Owner owner) {
        return new OwnerView(owner.getId(), owner.getCode(), owner.getName(), owner.getEmail(), owner.getPhone(),
                owner.getBudgetLimit(), owner.getPets().size());
    }
}
