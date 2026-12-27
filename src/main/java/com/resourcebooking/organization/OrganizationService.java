package com.resourcebooking.organization;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public List<OrganizationResponse> list() {
        return organizationRepository.findAll().stream()
                .map(organization -> new OrganizationResponse(
                        organization.getId(),
                        organization.getName()
                ))
                .toList();
    }

    public OrganizationResponse create(String name) {
        Organization saved = organizationRepository.save(new Organization(name));
        return new OrganizationResponse(saved.getId(), saved.getName());
    }

    public OrganizationResponse getById(Long id) {
    return organizationRepository.findById(id)
            .map(organization -> new OrganizationResponse(
                    organization.getId(),
                    organization.getName()
            ))
            .orElse(null);}
}