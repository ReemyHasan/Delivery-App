package com.employee.modules.shared.repository;

import com.employee.general.enums.BlockedScope;
import com.employee.modules.shared.model.BlockedSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlockedSourceRepository extends JpaRepository<BlockedSource, Long> {
    Optional<BlockedSource> findTopByScopeAndValueOrderByCreatedAtDesc(BlockedScope scope, String value);
    boolean existsByScopeAndValue(BlockedScope scope, String value);

}
