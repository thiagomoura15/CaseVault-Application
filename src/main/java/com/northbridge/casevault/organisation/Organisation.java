package com.northbridge.casevault.organisation;

import jakarta.persistence.*;
import java.util.UUID;

//Creates table Organisation if there isn't one already
//Each object will be a organisation that will have access to CaseVault

@Entity
public class Organisation {

    //Id as primary key and will generate
    // a random unique ID for each row using UUID
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //Name of Organisation cannot be empty
    @Column(nullable = false)
    private String name;

    //Turns enum value into text ("CLIENT" or "PROVIDER")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrgType type;

    //Empty constructor for hibernate to rebuild the object
    //when loading a row from the database.
    protected Organisation() {}

    //public constructor to create a new Organisation
    //Needs a name and a type for an Organisation to be valid,
    //the id will be generated itself.
    public Organisation(String name, OrgType type) {
        this.name = name;
        this.type = type;
    }

    // The fields above are private to this class, so these public getters
    // let other classes read them. There are no setters, so the values
    // can't be changed once the Organisation is created.
    public UUID getId() { return id; }
    public String getName() { return name; }
    public OrgType getType() { return type; }
}

