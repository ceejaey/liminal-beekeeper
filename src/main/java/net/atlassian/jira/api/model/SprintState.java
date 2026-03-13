package net.atlassian.jira.api.model;

public enum SprintState {
    ACTIVE("active"),
    CLOSED("closed"),
    FUTURE("future");

    private final String fieldName;

    private SprintState(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
