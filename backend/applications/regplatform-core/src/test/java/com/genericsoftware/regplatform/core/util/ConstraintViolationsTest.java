package com.genericsoftware.regplatform.core.util;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ConstraintViolations Unit Tests")
class ConstraintViolationsTest {

    @Test
    @DisplayName("isViolationOf is true when the cause chain names the constraint, ignoring case")
    void isViolationOf_returnsTrue_when_constraintNameMatches() {
        DataIntegrityViolationException ex = wrap("UQ_Equipment_Site_Name");

        assertThat(ConstraintViolations.isViolationOf(ex, "uq_equipment_site_name")).isTrue();
    }

    @Test
    @DisplayName("isViolationOf is false for a different constraint")
    void isViolationOf_returnsFalse_when_constraintDiffers() {
        assertThat(ConstraintViolations.isViolationOf(wrap("fk_equipment_site"), "uq_equipment_site_name")).isFalse();
    }

    @Test
    @DisplayName("isViolationOf is false when the constraint name is unknown or no Hibernate violation is in the chain")
    void isViolationOf_returnsFalse_when_nameUnknownOrCauseMissing() {
        assertThat(ConstraintViolations.isViolationOf(wrap(null), "uq_equipment_site_name")).isFalse();
        assertThat(ConstraintViolations.isViolationOf(new DataIntegrityViolationException("plain"),
                "uq_equipment_site_name")).isFalse();
    }

    private static DataIntegrityViolationException wrap(String constraintName) {
        return new DataIntegrityViolationException("violation",
                new ConstraintViolationException("violation", new SQLException("boom"), constraintName));
    }
}
