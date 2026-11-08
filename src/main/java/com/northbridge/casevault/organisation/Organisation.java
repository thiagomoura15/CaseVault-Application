package com.northbridge.casevault.organisation;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    protected Organisation() { }   // JPA needs an empty constructor

    public Organisation(String name) {
        this.name = name;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
}
