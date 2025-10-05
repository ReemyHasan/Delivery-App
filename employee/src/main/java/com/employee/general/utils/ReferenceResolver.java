package com.employee.general.utils;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ReferenceResolver {

    private final EntityManager entityManager;

    public ReferenceResolver(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public <T> T resolve(Class<T> clazz, Long id) {
        if (id == null) throw new IllegalArgumentException("Id cannot be null for " + clazz.getSimpleName());
        return entityManager.getReference(clazz, id);
    }

    public <T> T find(Class<T> clazz, Long id) {
        if (id == null) throw new IllegalArgumentException("Id cannot be null for " + clazz.getSimpleName());
        return entityManager.find(clazz, id); // loads it immediately
    }

    public <T> Set<T> resolveSet(Class<T> clazz, Collection<Long> ids) {
        return ids.stream()
                .map(id -> resolve(clazz, id))
                .collect(Collectors.toSet());
    }
}
