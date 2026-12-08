package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Action;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateActionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.ActionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateActionRequest;
import com.genericsoftware.regplatform.core.util.TextNormalization;

import java.util.List;

/**
 * Static utility mapper for actions.
 *
 * <p>
 * Names are trimmed here with {@link TextNormalization#trimToNull(String)}, so the stored value is the one the service
 * checked for uniqueness.
 *
 * @since 1.0
 */
public final class ActionMapper {

    private ActionMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Builds an unsaved entity from a create request; a {@code null} active flag means active.
     *
     * @param request the create request
     * @return the entity
     */
    public static Action toEntity(CreateActionRequest request) {
        return Action.builder().name(TextNormalization.trimToNull(request.name()))
                .active(!Boolean.FALSE.equals(request.active())).build();
    }

    public static ActionResponse toResponse(Action entity) {
        return new ActionResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<ActionResponse> toResponseList(List<Action> entities) {
        return entities.stream().map(ActionMapper::toResponse).toList();
    }

    /**
     * Applies the fields present in the request. An omitted field, or one sent as null, leaves the entity untouched.
     *
     * @param request the update request
     * @param entity the entity to modify in place
     */
    public static void updateEntity(UpdateActionRequest request, Action entity) {
        request.name().map(TextNormalization::trimToNull).ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
