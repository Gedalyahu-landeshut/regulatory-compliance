package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for Impurity entity.
 *
 * @since 1.0
 */
@Repository
public interface ImpurityRepository extends JpaRepository<Impurity, UUID>, JpaSpecificationExecutor<Impurity> {
}
