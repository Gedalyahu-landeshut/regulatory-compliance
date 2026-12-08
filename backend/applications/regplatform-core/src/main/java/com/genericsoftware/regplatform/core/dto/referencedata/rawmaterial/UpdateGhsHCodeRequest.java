package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsHCodeRequest(Optional<String> code, Optional<String> hazardStatement, Optional<Boolean> active) {
}
