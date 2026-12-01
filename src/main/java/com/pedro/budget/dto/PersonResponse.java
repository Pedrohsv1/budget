package com.pedro.budget.dto;

import java.util.List;
import java.util.UUID;

import com.pedro.budget.entity.Person;

public record PersonResponse(
        UUID id,
        String name,
        String email,
        String relationship
) {
    public static PersonResponse from(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getName(),
                person.getEmail(),
                person.getRelationship()
                );
    }

    public static List<PersonResponse> fromList(List<Person> persons) {
        return persons.stream()
                .map(personResponse -> new PersonResponse(
                        personResponse.getId(),
                        personResponse.getName(),
                        personResponse.getEmail(),
                        personResponse.getRelationship()
                        ))
                .toList();
    }
}

