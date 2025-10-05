package com.employee.modules.employee.dto.response;


public class PermissionResponse {
    private Long id;
    private String name;

    private PermissionResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    protected PermissionResponse() {
    }

    public PermissionResponse(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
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
    public static class Builder{
        private Long id;
        private String name;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public PermissionResponse build() {
            return new PermissionResponse(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }

}