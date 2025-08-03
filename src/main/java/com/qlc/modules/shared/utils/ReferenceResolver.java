package com.qlc.modules.shared.utils;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ReferenceResolver {

    private final EntityManager entityManager;

    public <T> T resolve(Class<T> clazz, Long id) {
        if (id == null) throw new IllegalArgumentException("Id cannot be null for " + clazz.getSimpleName());
        return entityManager.getReference(clazz, id);
    }

    public <T> Set<T> resolveSet(Class<T> clazz, Collection<Long> ids) {
        return ids.stream()
                .map(id -> resolve(clazz, id))
                .collect(Collectors.toSet());
    }
}
