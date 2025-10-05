package com.employee.modules.shared.model;


import com.employee.modules.shared.model.StaticPage;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "static_page_translations")
public class StaticPageTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "static_page_id", nullable = false)
    private StaticPage staticPage;

    @Column(length = 5, nullable = false)
    private String locale;

    private String title;
    private String subtitle;

    @Column(columnDefinition = "json")
    private String content;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public StaticPageTranslation() {
    }

    public StaticPageTranslation(Long id, StaticPage staticPage, String locale, String title, String subtitle, String content, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.staticPage = staticPage;
        this.locale = locale;
        this.title = title;
        this.subtitle = subtitle;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public StaticPage getStaticPage() {
        return staticPage;
    }

    public String getLocale() {
        return locale;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getContent() {
        return content;
    }
}