package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link RawmaterialSiteOffer} entities.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialSiteOfferRepository extends JpaRepository<RawmaterialSiteOffer, UUID> {

    /**
     * Returns the active offer for a given rawmaterial_site, if one exists.
     *
     * @param rawmaterialSiteId the site association identifier
     * @return the offer, or empty if none configured
     */
    Optional<RawmaterialSiteOffer> findByRawmaterialSiteId(UUID rawmaterialSiteId);

    /**
     * Returns all offers for all sites of a raw material.
     *
     * <p>
     * Used by the summary computation to determine which sites have pricing data.
     *
     * @param rawmaterialId the raw material identifier
     * @return offers for all sites of the given raw material
     */
    @Query("""
            SELECT o FROM RawmaterialSiteOffer o
            JOIN o.rawmaterialSite rs
            WHERE rs.rawmaterialId = :rawmaterialId
            """)
    List<RawmaterialSiteOffer> findAllByRawmaterialId(@Param("rawmaterialId") UUID rawmaterialId);
}
