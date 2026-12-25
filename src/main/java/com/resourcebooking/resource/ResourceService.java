package com.resourcebooking.resource;

import java.util.List;
import java.util.ArrayList;
import org.springframework.stereotype.Service;

@Service
public class ResourceService {

private final List<ResourceResponse> resources = new ArrayList<>();
private long nextId = 1;

    public List<ResourceResponse> list() {
        return resources;
        
    }

    public ResourceResponse create(String name, String type) {
        ResourceResponse resource = new ResourceResponse(nextId, name, type);
        resources.add(resource);
        nextId++;
        return resource;
    }

    public ResourceResponse getById(Long id) {
    for (ResourceResponse resource : resources) {
        if (resource.id().equals(id)) {
            return resource;
            }
        }
    return null;
    }

    public ResourceResponse update(Long id, String name, String type) {
    for (int i = 0; i < resources.size(); i++) {
        ResourceResponse current = resources.get(i);
        if (current.id().equals(id)) {
            ResourceResponse updated = new ResourceResponse(id, name, type);
            resources.set(i, updated);
            return updated;
        }
    }
    return null;
    }

    public boolean delete(Long id) {
    for (int i = 0; i < resources.size(); i++) {
        if (resources.get(i).id().equals(id)) {
            resources.remove(i);
            return true;
        }
    }
    return false;
}

public void clear() {
    resources.clear();
    nextId = 1;
    }
}