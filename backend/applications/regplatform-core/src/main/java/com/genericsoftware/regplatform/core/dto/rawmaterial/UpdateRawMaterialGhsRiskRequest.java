package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record UpdateRawMaterialGhsRiskRequest(Optional<UUID> signalWordId,
        Optional<@Size(max = 2000, message = "{validation.ghs.risk.comment.size}") String> comment,
        Optional<List<UUID>> classificationIds, Optional<List<UUID>> riskCodeIds, Optional<List<UUID>> euhCodeIds,
        Optional<List<UUID>> pCodeIds) {
}
