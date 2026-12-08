package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InciRepository extends JpaRepository<Inci, UUID>, JpaSpecificationExecutor<Inci> {
    Optional<Inci> findByName(String name);

    /**
     * Checks if an INCI with the given name exists (case-insensitive).
     *
     * @param name the name to check
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Checks if an INCI with the given name exists, excluding a specific ID (case-insensitive).
     *
     * @param name the name to check
     * @param id the ID to exclude from the check
     * @return true if exists (excluding the given ID), false otherwise
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    /**
     * Checks if an INCI is used in any Substance entity (as euName or usName).
     *
     * @param inciId the INCI UUID
     * @return true if the INCI is referenced by any Substance, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Substance s WHERE s.euName.id = :inciId OR s.usName.id = :inciId")
    boolean isUsedInSubstances(@Param("inciId") UUID inciId);

    /**
     * Checks if an INCI is used in any SubstanceAlias entity.
     *
     * @param inciId the INCI UUID
     * @return true if the INCI is referenced by any SubstanceAlias, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(sa) > 0 THEN true ELSE false END FROM SubstanceAlias sa WHERE sa.inci.id = :inciId")
    boolean isUsedInSubstanceAliases(@Param("inciId") UUID inciId);
}
