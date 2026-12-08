package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.List;
import java.util.UUID;

public record CreateRawMaterialGhsLabelingRequest(List<UUID> hCodeIds, List<UUID> ppeIds) {
}
