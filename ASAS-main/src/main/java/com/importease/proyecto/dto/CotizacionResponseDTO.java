package com.importease.proyecto.dto;

import com.importease.proyecto.model.Importacion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CotizacionResponseDTO {
    private Importacion importacion;
    private List<ValidationIssueDTO> validationIssues = new ArrayList<>();
    private boolean canSimulate;
    private boolean canConfirm;
    private boolean hasBlockingIssues;
    private boolean calculationComplete;
    private String calculationStatus;
    private Map<String, Object> costBreakdown = new LinkedHashMap<>();

    public CotizacionResponseDTO() {}

    public Importacion getImportacion() { return importacion; }
    public void setImportacion(Importacion importacion) { this.importacion = importacion; }

    public List<ValidationIssueDTO> getValidationIssues() { return validationIssues; }
    public void setValidationIssues(List<ValidationIssueDTO> validationIssues) { this.validationIssues = validationIssues; }

    public boolean isCanSimulate() { return canSimulate; }
    public void setCanSimulate(boolean canSimulate) { this.canSimulate = canSimulate; }

    public boolean isCanConfirm() { return canConfirm; }
    public void setCanConfirm(boolean canConfirm) { this.canConfirm = canConfirm; }

    public boolean isHasBlockingIssues() { return hasBlockingIssues; }
    public void setHasBlockingIssues(boolean hasBlockingIssues) { this.hasBlockingIssues = hasBlockingIssues; }

    public boolean isCalculationComplete() { return calculationComplete; }
    public void setCalculationComplete(boolean calculationComplete) { this.calculationComplete = calculationComplete; }

    public String getCalculationStatus() { return calculationStatus; }
    public void setCalculationStatus(String calculationStatus) { this.calculationStatus = calculationStatus; }

    public Map<String, Object> getCostBreakdown() { return costBreakdown; }
    public void setCostBreakdown(Map<String, Object> costBreakdown) {
        this.costBreakdown = costBreakdown != null ? costBreakdown : new LinkedHashMap<>();
    }
}
