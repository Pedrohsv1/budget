package com.pedro.budget.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private String email;
    private String relationship;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    public Person(String name, String email, User user, String relationship) {
        this.name = name;
        this.email = email;
        this.user = user;
        this.relationship = relationship;
    }

    public void update(String name, String email, String relationship) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }

        if (email != null && !email.isBlank()) {
            this.email = email;
        }

        if (relationship != null && !relationship.isBlank()) {
            this.relationship = relationship;
        }
    }
}
