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

@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    private final ResourceService resourceService;

public ResourceController(ResourceService resourceService) {
    this.resourceService = resourceService;
    }

@GetMapping
public List<ResourceResponse> list() {
    return resourceService.list();
    }

@GetMapping("/{id}")
public ResponseEntity<ResourceResponse> getById(@PathVariable Long id) {
    ResourceResponse resource = resourceService.getById(id);
    if (resource == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(resource);
}

@PostMapping
public ResponseEntity<ResourceResponse> create(@Valid @RequestBody CreateResourceRequest request) {
    ResourceResponse created = resourceService.create(request.organizationId(), request.name(), request.type());
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}

@PutMapping("/{id}")
public ResponseEntity<ResourceResponse> update(@PathVariable Long id,@Valid @RequestBody UpdateResourceRequest request) {
    ResourceResponse updated = resourceService.update(id, request.name(), request.type());
    if (updated == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(updated);
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    boolean deleted = resourceService.delete(id);
    if (!deleted) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.noContent().build();
    }

}


