package com.genericsoftware.regplatform.core.mapper.milestonelabel;

import com.genericsoftware.regplatform.core.domain.milestonelabel.MilestoneLabel;
import com.genericsoftware.regplatform.core.dto.milestonelabel.MilestoneLabelResponse;

import java.util.List;

/**
 * Static utility mapper for MilestoneLabel entity.
 *
 * @since 1.0
 */
public final class MilestoneLabelMapper {

    private MilestoneLabelMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static MilestoneLabelResponse toResponse(MilestoneLabel entity) {
        return new MilestoneLabelResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<MilestoneLabelResponse> toResponseList(List<MilestoneLabel> entities) {
        return entities.stream().map(MilestoneLabelMapper::toResponse).toList();
    }
}
