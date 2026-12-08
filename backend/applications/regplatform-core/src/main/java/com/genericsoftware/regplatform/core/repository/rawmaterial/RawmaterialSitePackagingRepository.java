package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link RawmaterialSitePackaging} entities.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialSitePackagingRepository extends JpaRepository<RawmaterialSitePackaging, UUID> {

    /**
     * Returns all packagings for a given offer, ordered by creation date.
     *
     * @param offerId the offer identifier
     * @return packagings ordered by creation date ascending
     */
    List<RawmaterialSitePackaging> findByOfferIdOrderByCreatedDateAsc(UUID offerId);
}
