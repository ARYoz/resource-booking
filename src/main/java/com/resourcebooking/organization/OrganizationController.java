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
import com.resourcebooking.auth.CurrentUser;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;
    private final ResourceService resourceService;
    private final CurrentUser currentUser;



    public OrganizationController(OrganizationService organizationService, ResourceService resourceService, CurrentUser currentUser) {
        this.organizationService = organizationService;
        this.resourceService = resourceService;
        this.currentUser = currentUser;
    }

    @GetMapping
public List<OrganizationResponse> list() {
    OrganizationResponse organization = organizationService.getById(currentUser.organizationId());
    return List.of(organization);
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
    if (!id.equals(currentUser.organizationId())) {
        return ResponseEntity.notFound().build();
    }

    OrganizationResponse organization = organizationService.getById(id);
    if (organization == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(organization);
}
@GetMapping("/{id}/resources")
public ResponseEntity<List<ResourceResponse>> listResources(@PathVariable Long id) {
    if (!id.equals(currentUser.organizationId())) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(resourceService.listByOrganization(id));}
}