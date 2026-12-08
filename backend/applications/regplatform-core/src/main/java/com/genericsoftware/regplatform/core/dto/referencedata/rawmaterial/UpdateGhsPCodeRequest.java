package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsPCodeRequest(Optional<String> code, Optional<String> safetyPhrase, Optional<Boolean> active) {
}
