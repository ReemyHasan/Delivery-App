package com.qlc.modules.employee.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "permissions")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "group")
    private String group;

    public Permission(){}

    public Permission(Long id, String name, String group) {
        this.id = id;
        this.name = name;
        this.group = group;
    }

    private Permission(Builder builder) {
        this.name = builder.name;
        this.group = builder.group;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public static class Builder{
        private String name;
        private String group;

        public Builder name(String name){
            this.name = name;
            return this;
        }

        public Builder group(String group){
            this.group = group;
            return this;
        }

        public Permission build(){
            return new Permission(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
