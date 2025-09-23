package com.qlc.modules.shared.repository;

import com.qlc.modules.shared.model.StaticPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StaticPageRepository extends JpaRepository<StaticPage, Long> {
    Optional<StaticPage> findByKey(String key);
}
