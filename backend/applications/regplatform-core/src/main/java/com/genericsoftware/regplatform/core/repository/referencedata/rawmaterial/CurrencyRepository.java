package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Currency reference data entities.
 *
 * <p>
 * Uses {@code String} primary key (ISO 4217 currency code) instead of UUID.
 *
 * @since 1.0
 */
@Repository
public interface CurrencyRepository extends JpaRepository<Currency, String> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndCodeNot(String name, String code);

    /**
     * Finds all active currencies ordered by code.
     *
     * @return list of active currencies
     */
    List<Currency> findAllByActiveTrueOrderByCodeAsc();

    /**
     * Finds all currencies ordered by code.
     *
     * @return list of all currencies
     */
    List<Currency> findAllByOrderByCodeAsc();

    Page<Currency> findByCodeContainingIgnoreCaseOrNameContainingIgnoreCase(String code, String name,
            Pageable pageable);
}
