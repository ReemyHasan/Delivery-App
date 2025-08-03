package com.qlc.modules.shared.repository;

import com.qlc.modules.shared.enums.BlockedScope;
import com.qlc.modules.shared.model.BlockedSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlockedSourceRepository extends JpaRepository<BlockedSource, Long> {
    Optional<BlockedSource> findTopByScopeAndValueOrderByCreatedAtDesc(BlockedScope scope, String value);
    boolean existsByScopeAndValue(BlockedScope scope, String value);

}
