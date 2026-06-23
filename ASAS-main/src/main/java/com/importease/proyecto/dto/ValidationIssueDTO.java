package com.importease.proyecto.dto;

public class ValidationIssueDTO {
    private String code;
    private String field;
    private String severity; // GREEN, AMBER, RED
    private String userMessage;
    private String location;
    private String suggestedAction;
    private String technicalDetail;
    private String legalBasis;
    private String authority;
    private boolean blocking;
    private boolean simulationAllowed;

    public ValidationIssueDTO() {
    }

    public ValidationIssueDTO(String code, String field, String severity, String userMessage, String location, String suggestedAction, String technicalDetail, String legalBasis, String authority, boolean blocking, boolean simulationAllowed) {
        this.code = code;
        this.field = field;
        this.severity = severity;
        this.userMessage = userMessage;
        this.location = location;
        this.suggestedAction = suggestedAction;
        this.technicalDetail = technicalDetail;
        this.legalBasis = legalBasis;
        this.authority = authority;
        this.blocking = blocking;
        this.simulationAllowed = simulationAllowed;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getUserMessage() { return userMessage; }
    public void setUserMessage(String userMessage) { this.userMessage = userMessage; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getSuggestedAction() { return suggestedAction; }
    public void setSuggestedAction(String suggestedAction) { this.suggestedAction = suggestedAction; }

    public String getTechnicalDetail() { return technicalDetail; }
    public void setTechnicalDetail(String technicalDetail) { this.technicalDetail = technicalDetail; }

    public String getLegalBasis() { return legalBasis; }
    public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }

    public String getAuthority() { return authority; }
    public void setAuthority(String authority) { this.authority = authority; }

    public boolean isBlocking() { return blocking; }
    public void setBlocking(boolean blocking) { this.blocking = blocking; }

    public boolean isSimulationAllowed() { return simulationAllowed; }
    public void setSimulationAllowed(boolean simulationAllowed) { this.simulationAllowed = simulationAllowed; }
}
