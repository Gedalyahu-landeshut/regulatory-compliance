package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCurrencyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CurrencyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCurrencyRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.CurrencyMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing Currency reference data.
 *
 * <p>
 * Provides CRUD operations for currencies. The currency code (ISO 4217) is the natural primary key and is immutable
 * after creation.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CurrencyService {

    private final CurrencyRepository repository;

    /**
     * Creates a new currency.
     *
     * @param request the create request
     * @return the created currency response
     * @throws DuplicateResourceException if a currency with the same code or name already exists
     */
    public CurrencyResponse create(CreateCurrencyRequest request) {
        log.info("Creating new currency: {}", request.code());

        if (repository.existsById(request.code())) {
            log.warn("Currency with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.currency.code.already.exists", request.code());
        }
        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Currency with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.currency.name.already.exists", request.name());
        }

        Currency saved = repository.save(CurrencyMapper.toEntity(request));
        log.info("Currency created with code: {}", saved.getCode());
        return CurrencyMapper.toResponse(saved);
    }

    /**
     * Retrieves a currency by its ISO 4217 code.
     *
     * @param code the currency code
     * @return the currency response
     * @throws ResourceNotFoundException if the currency is not found
     */
    @Transactional(readOnly = true)
    public CurrencyResponse findByCode(String code) {
        return CurrencyMapper.toResponse(getEntityByCode(code));
    }

    /**
     * Retrieves all currencies with optional search filter and pagination.
     *
     * @param search optional search term for filtering by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of currency responses
     */
    @Transactional(readOnly = true)
    public Page<CurrencyResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            String term = search.get();
            return repository.findByCodeContainingIgnoreCaseOrNameContainingIgnoreCase(term, term, pageable)
                    .map(CurrencyMapper::toResponse);
        }
        return repository.findAll(pageable).map(CurrencyMapper::toResponse);
    }

    /**
     * Retrieves all active currencies (lightweight, no pagination).
     *
     * @return list of active currency responses
     */
    @Transactional(readOnly = true)
    public List<CurrencyResponse> findAllActive() {
        return CurrencyMapper.toResponseList(repository.findAllByActiveTrueOrderByCodeAsc());
    }

    /**
     * Updates a currency.
     *
     * <p>
     * The currency code (primary key) is immutable and cannot be changed.
     *
     * @param code the currency code
     * @param request the update request
     * @return the updated currency response
     * @throws ResourceNotFoundException if the currency is not found
     * @throws DuplicateResourceException if the new name already exists for another currency
     */
    public CurrencyResponse update(String code, UpdateCurrencyRequest request) {
        log.info("Updating currency with code: {}", code);

        Currency entity = getEntityByCode(code);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndCodeNot(name, code)) {
                log.warn("Currency with name already exists: {}", name);
                throw new DuplicateResourceException("exception.currency.name.already.exists", name);
            }
        });

        CurrencyMapper.updateEntity(request, entity);
        Currency updated = repository.save(entity);
        log.info("Currency updated with code: {}", code);
        return CurrencyMapper.toResponse(updated);
    }

    /**
     * Deletes a currency by its ISO 4217 code.
     *
     * @param code the currency code
     * @throws ResourceNotFoundException if the currency is not found
     */
    public void delete(String code) {
        log.info("Deleting currency with code: {}", code);
        getEntityByCode(code);
        repository.deleteById(code);
        log.info("Currency deleted with code: {}", code);
    }

    private Currency getEntityByCode(String code) {
        return repository.findById(code).orElseThrow(() -> {
            log.warn("Currency not found with code: {}", code);
            return new ResourceNotFoundException("exception.currency.not.found.by.code", code);
        });
    }
}
