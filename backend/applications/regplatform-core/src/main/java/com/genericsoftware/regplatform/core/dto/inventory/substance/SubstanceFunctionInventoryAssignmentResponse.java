package com.genericsoftware.regplatform.core.dto.inventory.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionInventoryResponse;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for substance function inventory assignment junction entity.
 *
 * <p>
 * Represents the many-to-many relationship between a substance and a function inventory with complete audit trail.
 *
 * @since 1.0
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceFunctionInventoryAssignmentResponse {

    private String id;
    private String substanceId;
    private String inventoryId;
    private SubstanceFunctionInventoryResponse substanceFunctionInventory;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
    private String createdBy;
    private String modifiedBy;
}
