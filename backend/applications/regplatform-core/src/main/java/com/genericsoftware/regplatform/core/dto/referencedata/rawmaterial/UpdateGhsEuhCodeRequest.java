package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsEuhCodeRequest(Optional<String> code, Optional<String> legalText, Optional<Boolean> active) {
}
