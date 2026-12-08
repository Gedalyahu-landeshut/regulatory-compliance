package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Action;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateActionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.ActionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateActionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.ActionMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ActionRepository;
import com.genericsoftware.regplatform.core.util.ConstraintViolations;
import com.genericsoftware.regplatform.core.util.TextNormalization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing action reference data.
 *
 * <p>
 * Names are trimmed (see {@link TextNormalization}) before the duplicate probe and before the save. The probe is
 * case-insensitive but not serialised against a concurrent write: the case-sensitive {@code uq_action_name} constraint
 * is the backstop for an identical name, and its violation is translated to the same 409. A case-different duplicate
 * written in the same instant can still slip through - the database cannot see it.
 *
 * <p>
 * Nothing references an action yet, so deletion has no in-use check; the structured steps that will use actions own the
 * rule that an action in use cannot be deleted.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ActionService {

    static final String NAME_UNIQUE_CONSTRAINT = "uq_action_name";

    private static final String NAME_REQUIRED_KEY = "validation.action.name.required";
    private static final String DUPLICATE_KEY = "exception.action.name.already.exists";
    private static final String NOT_FOUND_KEY = "exception.action.not.found.by.id";

    private final ActionRepository repository;

    /**
     * Creates an action.
     *
     * @param request the create request
     * @return the created action
     * @throws ValidationException if the name is empty once trimmed
     * @throws DuplicateResourceException if the name is taken, ignoring case
     */
    public ActionResponse create(CreateActionRequest request) {
        String name = requireName(request.name());
        log.info("Creating action: {}", name);

        if (repository.existsByNameIgnoreCase(name)) {
            log.warn("Action with name already exists: {}", name);
            throw new DuplicateResourceException(DUPLICATE_KEY, name);
        }

        Action saved = saveOrTranslateConflict(ActionMapper.toEntity(request));
        log.info("Action created with ID: {}", saved.getId());
        return ActionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ActionResponse findById(UUID id) {
        return ActionMapper.toResponse(getEntityById(id));
    }

    /**
     * Lists actions, optionally filtered by a case-insensitive name fragment.
     *
     * @param search optional name fragment; blank means no filter
     * @param pageable the page request
     * @return a page of actions
     */
    @Transactional(readOnly = true)
    public Page<ActionResponse> findAll(Optional<String> search, Pageable pageable) {
        Optional<String> term = search.map(String::trim).filter(text -> !text.isEmpty());
        if (term.isPresent()) {
            return repository.findByNameContainingIgnoreCase(term.get(), pageable).map(ActionMapper::toResponse);
        }
        return repository.findAll(pageable).map(ActionMapper::toResponse);
    }

    /**
     * Updates an action; only the fields present in the request change.
     *
     * @param id the action
     * @param request the update request
     * @return the updated action
     * @throws ResourceNotFoundException if it does not exist
     * @throws ValidationException if a supplied name is empty once trimmed
     * @throws DuplicateResourceException if a supplied name belongs to another action, ignoring case
     */
    public ActionResponse update(UUID id, UpdateActionRequest request) {
        log.info("Updating action with ID: {}", id);

        Action entity = getEntityById(id);

        request.name().ifPresent(raw -> {
            String name = requireName(raw);
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Action with name already exists: {}", name);
                throw new DuplicateResourceException(DUPLICATE_KEY, name);
            }
        });

        ActionMapper.updateEntity(request, entity);
        Action updated = saveOrTranslateConflict(entity);
        log.info("Action updated with ID: {}", id);
        return ActionMapper.toResponse(updated);
    }

    /**
     * Deletes an action.
     *
     * @param id the action
     * @throws ResourceNotFoundException if it does not exist
     */
    public void delete(UUID id) {
        log.info("Deleting action with ID: {}", id);

        Action entity = getEntityById(id);
        repository.delete(entity);

        log.info("Action deleted with ID: {}", id);
    }

    private Action getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Action not found with ID: {}", id);
            return new ResourceNotFoundException(NOT_FOUND_KEY, id);
        });
    }

    private static String requireName(String rawName) {
        String name = TextNormalization.trimToNull(rawName);
        if (name == null) {
            throw new ValidationException(NAME_REQUIRED_KEY);
        }
        return name;
    }

    /**
     * Saves and flushes, translating the unique-name constraint - and only that one - into the duplicate 409. The flush
     * is what makes the violation surface here rather than at commit.
     */
    private Action saveOrTranslateConflict(Action entity) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.isViolationOf(ex, NAME_UNIQUE_CONSTRAINT)) {
                log.warn("Action '{}' rejected by {}", entity.getName(), NAME_UNIQUE_CONSTRAINT);
                throw new DuplicateResourceException(DUPLICATE_KEY, ex, entity.getName());
            }
            throw ex;
        }
    }
}
