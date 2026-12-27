package com.resourcebooking.resource;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    java.util.List<Resource> findByOrganization_Id(Long organizationId);
}