package com.hometutors.domain;

/**
 * A child, belonging to a client, who receives tutoring.
 *
 * @param id         unique identifier
 * @param clientId   id of the client (parent or guardian) responsible for the ward
 * @param fullName   ward's full name
 * @param classGrade the ward's class at school, e.g. "JHS 2" or "Primary 5"
 */
public record Ward(long id, long clientId, String fullName, String classGrade) implements Identifiable {

    public Ward {
        DomainValidation.requirePositiveId(id, "Ward id");
        DomainValidation.requirePositiveId(clientId, "Client id");
        fullName = DomainValidation.requireNonBlank(fullName, "Ward name");
        classGrade = DomainValidation.requireNonBlank(classGrade, "Class/grade");
    }
}
