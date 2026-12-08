package com.genericsoftware.regplatform.core.controller.company;

import com.genericsoftware.regplatform.core.dto.company.CompanyContactResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyContactRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyContactRequest;
import com.genericsoftware.regplatform.core.service.company.CompanyContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for Company Contact management.
 *
 * <p>
 * Provides endpoints for CRUD operations on contacts nested under a company.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/companies/{companyId}/contacts")
@RequiredArgsConstructor
public class CompanyContactController {

    private final CompanyContactService contactService;

    /**
     * Retrieves all contacts for a company (across all its sites).
     *
     * @param companyId the company ID
     * @return 200 OK with list of contact responses
     */
    @GetMapping
    public ResponseEntity<List<CompanyContactResponse>> findByCompanyId(@PathVariable UUID companyId) {
        return ResponseEntity.ok(contactService.findByCompanyId(companyId));
    }

    /**
     * Creates a new contact for a company.
     *
     * @param companyId the company ID
     * @param request the create request
     * @return 201 Created with the created contact response
     */
    @PostMapping
    public ResponseEntity<CompanyContactResponse> create(@PathVariable UUID companyId,
            @Valid @RequestBody CreateCompanyContactRequest request) {
        CompanyContactResponse response = contactService.create(companyId, request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Updates a contact.
     *
     * @param companyId the company ID
     * @param id the contact ID
     * @param request the update request
     * @return 200 OK with the updated contact response
     */
    @PutMapping("/{id}")
    public ResponseEntity<CompanyContactResponse> update(@PathVariable UUID companyId, @PathVariable UUID id,
            @Valid @RequestBody UpdateCompanyContactRequest request) {
        return ResponseEntity.ok(contactService.update(companyId, id, request));
    }

    /**
     * Deletes a contact.
     *
     * @param companyId the company ID
     * @param id the contact ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID companyId, @PathVariable UUID id) {
        contactService.delete(companyId, id);
        return ResponseEntity.noContent().build();
    }
}
