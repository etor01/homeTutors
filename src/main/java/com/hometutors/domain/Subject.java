package com.hometutors.domain;

/**
 * The subjects a client can book a home tutor for.
 */
public enum Subject {
    MATHS("Mathematics"),
    ENGLISH("English"),
    SCIENCE("Science"),
    SOCIAL_STUDIES("Social Studies"),
    CREATIVE_ARTS("Creative Arts"),
    GHANAIAN_LANGUAGE("Ghanaian Language"),
    COMPUTING("Computing");

    private final String displayName;

    Subject(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
