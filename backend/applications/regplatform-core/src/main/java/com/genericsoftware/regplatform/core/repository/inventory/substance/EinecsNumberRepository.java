package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.EinecsNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for EINECS number entities. Manages the lookup table of EINECS registry numbers.
 */
@Repository
public interface EinecsNumberRepository extends JpaRepository<EinecsNumber, String> {

    /**
     * Find an EINECS number by its value.
     *
     * @param value the EINECS number value
     * @return the EINECS number entity if found
     */
    Optional<EinecsNumber> findByValue(String value);

    /**
     * Check if an EINECS number exists by its value.
     *
     * @param value the EINECS number value
     * @return true if the EINECS number exists
     */
    boolean existsByValueIgnoreCase(String value);
}
