package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateRawMaterialGhsRiskRequest(UUID signalWordId,
        @Size(max = 2000, message = "{validation.ghs.risk.comment.size}") String comment, List<UUID> classificationIds,
        List<UUID> riskCodeIds, List<UUID> euhCodeIds, List<UUID> pCodeIds) {
}
