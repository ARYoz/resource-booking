package com.resourcebooking.resource;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public List<ResourceResponse> list() {
        return resourceRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ResourceResponse create(String name, String type) {
        Resource saved = resourceRepository.save(new Resource(name, type));
        return toResponse(saved);
    }

    public ResourceResponse getById(Long id) {
        return resourceRepository.findById(id)
                .map(this::toResponse)
                .orElse(null);
    }

    public ResourceResponse update(Long id, String name, String type) {
        return resourceRepository.findById(id)
                .map(resource -> {
                    resource.setName(name);
                    resource.setType(type);
                    return toResponse(resourceRepository.save(resource));
                })
                .orElse(null);
    }

    public boolean delete(Long id) {
        if (!resourceRepository.existsById(id)) {
            return false;
        }
        resourceRepository.deleteById(id);
        return true;
    }

    public void clear() {
        resourceRepository.deleteAll();
    }

    private ResourceResponse toResponse(Resource resource) {
        return new ResourceResponse(resource.getId(), resource.getName(), resource.getType());
    }
}
