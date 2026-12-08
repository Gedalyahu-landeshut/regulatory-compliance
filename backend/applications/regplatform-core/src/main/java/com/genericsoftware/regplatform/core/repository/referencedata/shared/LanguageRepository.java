package com.genericsoftware.regplatform.core.repository.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for managing Language entities.
 *
 * @since 1.0
 */
@Repository
public interface LanguageRepository extends JpaRepository<Language, String> {

    /**
     * Finds all languages ordered by name.
     *
     * @return list of Languages
     */
    List<Language> findAllByOrderByNameAsc();
}
