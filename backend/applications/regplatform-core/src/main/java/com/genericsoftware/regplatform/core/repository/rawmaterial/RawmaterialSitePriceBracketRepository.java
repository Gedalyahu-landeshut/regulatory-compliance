package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link RawmaterialSitePriceBracket} entities.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialSitePriceBracketRepository extends JpaRepository<RawmaterialSitePriceBracket, UUID> {

    /**
     * Returns all brackets for a given packaging, ordered by qty_from ascending.
     *
     * @param packagingId the packaging identifier
     * @return brackets in ascending qty_from order
     */
    List<RawmaterialSitePriceBracket> findByPackagingIdOrderByQtyFromAsc(UUID packagingId);

    /**
     * Returns the bracket with the highest qty_from for a given packaging.
     *
     * <p>
     * Used by the service layer to auto-derive the qtyFrom of a new bracket (= qtyTo of the last existing bracket).
     *
     * @param packagingId the packaging identifier
     * @return the last bracket, or empty if none exist yet
     */
    Optional<RawmaterialSitePriceBracket> findTopByPackagingIdOrderByQtyFromDesc(UUID packagingId);
}
