package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsClassificationRequest(Optional<String> name, Optional<Boolean> active) {
}
