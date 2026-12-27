package com.resourcebooking.resource;

import java.util.List;
import org.springframework.stereotype.Service;
import com.resourcebooking.organization.Organization;
import com.resourcebooking.organization.OrganizationRepository;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final OrganizationRepository organizationRepository;


    public ResourceService(ResourceRepository resourceRepository, OrganizationRepository organizationRepository) {
        this.resourceRepository = resourceRepository;
        this.organizationRepository = organizationRepository;
    }

    public List<ResourceResponse> list() {
        return resourceRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ResourceResponse create(Long organizationId, String name, String type) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));
                
        Resource saved = resourceRepository.save(new Resource(name, type, organization));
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
        return new ResourceResponse(resource.getId(),resource.getOrganization().getId(), resource.getName(), resource.getType());
    }
    public List<ResourceResponse> listByOrganization(Long organizationId) {
    if (!organizationRepository.existsById(organizationId)) {
        throw new IllegalArgumentException("Organization not found");
    }

    return resourceRepository.findByOrganization_Id(organizationId).stream()
            .map(this::toResponse)
            .toList();}
}
