package com.genericsoftware.regplatform.core.repository;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for {@link ImpurityCasNumber} entity operations.
 *
 * <p>
 * Provides CRUD operations and custom query methods for impurity CAS numbers.
 *
 * @since 1.0
 */
@Repository
public interface ImpurityCasNumberRepository extends JpaRepository<ImpurityCasNumber, UUID> {

    /**
     * Check if a CAS number already exists for a specific impurity.
     *
     * <p>
     * Used to prevent duplicate CAS numbers for the same impurity. Navigates through the casNumber relationship to
     * check the value.
     *
     * @param impurityId the impurity ID
     * @param value the CAS number value to check
     * @return true if the combination exists, false otherwise
     */
    boolean existsByImpurityIdAndCasNumber_Value(UUID impurityId, String value);

    /**
     * Delete all CAS numbers associated with a specific impurity.
     *
     * <p>
     * Used to clean up CAS number associations when deleting an impurity, since cascade delete is not configured.
     *
     * @param impurityId the impurity ID
     */
    void deleteAllByImpurityId(UUID impurityId);
}
