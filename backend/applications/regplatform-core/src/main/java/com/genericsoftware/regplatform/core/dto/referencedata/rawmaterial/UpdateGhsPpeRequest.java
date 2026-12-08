package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

public record UpdateGhsPpeRequest(Optional<String> description, Optional<Boolean> active) {
}
