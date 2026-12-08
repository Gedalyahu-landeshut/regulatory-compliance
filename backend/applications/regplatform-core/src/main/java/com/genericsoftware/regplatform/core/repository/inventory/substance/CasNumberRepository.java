package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for CAS number entities. Manages the lookup table of CAS registry numbers.
 */
@Repository
public interface CasNumberRepository extends JpaRepository<CasNumber, String> {

    /**
     * Find a CAS number by its value.
     *
     * @param value the CAS number value
     * @return the CAS number entity if found
     */
    Optional<CasNumber> findByValue(String value);

    /**
     * Check if a CAS number exists by its value.
     *
     * @param value the CAS number value
     * @return true if the CAS number exists
     */
    boolean existsByValueIgnoreCase(String value);
}
