package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsRiskCodeRequest(Optional<String> code, Optional<String> name, Optional<Boolean> active) {
}
