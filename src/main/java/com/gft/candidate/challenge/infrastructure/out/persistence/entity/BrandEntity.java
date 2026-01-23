package com.gft.candidate.challenge.infrastructure.out.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "brands")
public class BrandEntity {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    public BrandEntity() {}

    public BrandEntity(Long id, String name) {
        this.id = id;
        this.name = name;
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
}

