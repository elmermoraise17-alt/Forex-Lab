package com.forexlab.domain.entities;

/**
 * Classe base para todas as entidades de domínio do ForexLab.
 * Fornece identificador único e timestamps de criação/atualização.
 */
public abstract class BaseEntity {

    protected Long id;
    protected Long createdAt;
    protected Long updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }
}