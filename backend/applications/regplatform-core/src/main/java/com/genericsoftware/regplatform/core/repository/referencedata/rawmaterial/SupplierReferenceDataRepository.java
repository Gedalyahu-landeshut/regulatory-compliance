package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Supplier reference data entity.
 *
 * @since 3.1.1
 */
@Repository
public interface SupplierReferenceDataRepository extends JpaRepository<Supplier, UUID> {

    /**
     * Finds a supplier by code.
     *
     * @param code the supplier code
     * @return the supplier if found
     */
    Optional<Supplier> findByCode(String code);

    /**
     * Checks if a supplier with the given code exists.
     *
     * @param code the supplier code
     * @return true if a supplier with the code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a supplier with the given code exists, excluding a specific supplier ID.
     *
     * <p>
     * Used to validate code uniqueness during updates.
     * </p>
     *
     * @param code the supplier code
     * @param id the supplier ID to exclude from the check
     * @return true if a supplier with the code exists (excluding the given ID)
     */
    boolean existsByCodeAndIdNot(String code, UUID id);
}
