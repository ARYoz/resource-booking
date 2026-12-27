package com.resourcebooking.organization;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import com.resourcebooking.resource.ResourceResponse;
import com.resourcebooking.resource.ResourceService;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;
    private final ResourceService resourceService;


    public OrganizationController(OrganizationService organizationService, ResourceService resourceService) {
        this.organizationService = organizationService;
        this.resourceService = resourceService;
    }

    @GetMapping
    public List<OrganizationResponse> list() {
        return organizationService.list();
    }

    @PostMapping
    public ResponseEntity<OrganizationResponse> create(
            @Valid @RequestBody CreateOrganizationRequest request
    ) {
        OrganizationResponse created = organizationService.create(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getById(@PathVariable Long id) {
    OrganizationResponse organization = organizationService.getById(id);
    if (organization == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(organization);}

    @GetMapping("/{id}/resources")
    public List<ResourceResponse> listResources(@PathVariable Long id) {
    return resourceService.listByOrganization(id);}
}