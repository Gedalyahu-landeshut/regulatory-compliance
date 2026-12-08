package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record UpdateRawMaterialGhsLabelingRequest(Optional<List<UUID>> hCodeIds, Optional<List<UUID>> ppeIds) {
}
