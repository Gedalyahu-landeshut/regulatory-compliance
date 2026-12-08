package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsSignalWordRequest(Optional<String> name, Optional<Boolean> active) {
}
