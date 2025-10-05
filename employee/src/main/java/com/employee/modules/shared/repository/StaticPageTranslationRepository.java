package com.employee.modules.shared.repository;

import com.employee.modules.shared.model.StaticPageTranslation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaticPageTranslationRepository extends JpaRepository<StaticPageTranslation, Long> {
    Optional<StaticPageTranslation> findByStaticPage_KeyAndLocale(String key, String locale);
}
