package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.exception.InvalidInputException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OwnerTest {

    private Owner validOwner() {
        return new Owner("OWN-0001", "Laura García", "laura@example.com", "+34 600 000 000",
                new BigDecimal("450"));
    }

    @Test
    void constructor_trimsTextAndStoresBudgetWithTwoDecimals() {
        // Arrange + Act
        Owner owner = new Owner("OWN-0001", "  Laura García  ", "laura@example.com", " ", new BigDecimal("450"));

        // Assert
        assertEquals("Laura García", owner.getName());
        assertEquals(new BigDecimal("450.00"), owner.getBudgetLimit());
        assertNull(owner.getPhone(), "a blank phone is stored as null");
    }

    @Test
    void constructor_rejectsBlankName() {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Owner("OWN-0001", "   ", "laura@example.com", null, BigDecimal.TEN));

        assertTrue(ex.getMessage().contains("name"));
    }

    @Test
    void constructor_rejectsNegativeBudget() {
        assertThrows(InvalidInputException.class,
                () -> new Owner("OWN-0001", "Laura", "laura@example.com", null, new BigDecimal("-1")));
    }

    @Test
    void constructor_rejectsEmailWithoutAtSign() {
        assertThrows(InvalidInputException.class,
                () -> new Owner("OWN-0001", "Laura", "laura.example.com", null, BigDecimal.TEN));
    }

    @Test
    void updateContact_changesDetailsButKeepsCode() {
        Owner owner = validOwner();

        owner.updateContact("Laura García López", "laura.new@example.com", "+34 611 111 111");

        assertEquals("Laura García López", owner.getName());
        assertEquals("laura.new@example.com", owner.getEmail());
        assertEquals("OWN-0001", owner.getCode());
    }

    @Test
    void getPets_isReadOnly() {
        Owner owner = validOwner();

        assertThrows(UnsupportedOperationException.class, () -> owner.getPets().clear());
    }
}
