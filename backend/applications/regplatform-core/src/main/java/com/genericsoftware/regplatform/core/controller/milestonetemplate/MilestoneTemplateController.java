package com.genericsoftware.regplatform.core.controller.milestonetemplate;

import com.genericsoftware.regplatform.core.dto.milestonetemplate.CreateMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateResponse;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.UpdateMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.service.milestonetemplate.MilestoneTemplateService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for MilestoneTemplate management.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/milestone-templates")
@RequiredArgsConstructor
public class MilestoneTemplateController {

    private final MilestoneTemplateService service;

    @PostMapping
    public ResponseEntity<MilestoneTemplateResponse> create(
            @Valid @RequestBody CreateMilestoneTemplateRequest request) {
        MilestoneTemplateResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MilestoneTemplateResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Lists milestone templates.
     *
     * @param activeOnly if true, only active templates are returned; defaults to false
     * @return 200 OK with the matching templates
     */
    @GetMapping
    public ResponseEntity<List<MilestoneTemplateResponse>> findAll(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(service.findAll(activeOnly));
    }

    /**
     * Returns the project usage count for every template, keyed by template ID.
     *
     * @return 200 OK with the usage counts
     */
    @GetMapping("/usage")
    public ResponseEntity<Map<UUID, Long>> usage() {
        return ResponseEntity.ok(service.findUsageCounts());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MilestoneTemplateResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateMilestoneTemplateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
