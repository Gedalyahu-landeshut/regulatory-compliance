package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing DocumentType entities.
 *
 * @since 1.0
 */
@Repository
public interface DocumentTypeRepository extends JpaRepository<DocumentType, UUID> {

    /**
     * Finds a document type by code.
     *
     * @param code document type code
     * @return DocumentType if found
     */
    Optional<DocumentType> findByCode(String code);

    /**
     * Finds all active document types ordered by display order.
     *
     * @param active active status
     * @return list of DocumentTypes
     */
    List<DocumentType> findByActiveOrderByDisplayOrderAsc(Boolean active);

    /**
     * Finds document types with pagination and active filter.
     *
     * @param active active status
     * @param pageable pagination parameters
     * @return page of DocumentTypes
     */
    Page<DocumentType> findByActive(Boolean active, Pageable pageable);

    /**
     * Checks if a document type with the given name exists.
     *
     * @param name document type name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a document type with the given code exists.
     *
     * @param code document type code
     * @return true if exists
     */
    boolean existsByCode(String code);

    /**
     * Finds document types by code or name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of document types matching the search term
     */
    @Query("SELECT d FROM DocumentType d WHERE LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<DocumentType> searchByCodeOrName(@Param("search") String search, Pageable pageable);
}
