package com.resourcebooking.resource;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import com.resourcebooking.auth.CurrentUser;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    private final ResourceService resourceService;
    private final CurrentUser currentUser;

public ResourceController(ResourceService resourceService, CurrentUser currentUser) {
    this.resourceService = resourceService;
    this.currentUser = currentUser;
    }

@GetMapping
public List<ResourceResponse> list() {
   return resourceService.listByOrganization(currentUser.organizationId());    }

@GetMapping("/{id}")
public ResponseEntity<ResourceResponse> getById(@PathVariable Long id) {
    ResourceResponse resource = resourceService.getById(id, currentUser.organizationId());
    if (resource == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(resource);
}

@PostMapping
public ResponseEntity<ResourceResponse> create(@Valid @RequestBody CreateResourceRequest request) {
    ResourceResponse created = resourceService.create(
            currentUser.organizationId(),
            request.organizationId(),
            request.name(),
            request.type()
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
@PutMapping("/{id}")
public ResponseEntity<ResourceResponse> update(@PathVariable Long id,@Valid @RequestBody UpdateResourceRequest request) {
    ResourceResponse updated = resourceService.update(id, currentUser.organizationId(), request.name(), request.type());
    if (updated == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(updated);
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    boolean deleted = resourceService.delete(id, currentUser.organizationId());
    if (!deleted) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.noContent().build();
    }

}


