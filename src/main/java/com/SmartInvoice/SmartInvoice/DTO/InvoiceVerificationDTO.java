package com.SmartInvoice.SmartInvoice.DTO;

import java.math.BigDecimal;
import java.util.List;

public class InvoiceVerificationDTO {

    private String status;
    private List<String> issues;
    private BigDecimal calculatedSubtotal;
    private BigDecimal calculatedTotal;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getIssues() {
        return issues;
    }

    public void setIssues(List<String> issues) {
        this.issues = issues;
    }

    public BigDecimal getCalculatedSubtotal() {
        return calculatedSubtotal;
    }

    public void setCalculatedSubtotal(BigDecimal calculatedSubtotal) {
        this.calculatedSubtotal = calculatedSubtotal;
    }

    public BigDecimal getCalculatedTotal() {
        return calculatedTotal;
    }

    public void setCalculatedTotal(BigDecimal calculatedTotal) {
        this.calculatedTotal = calculatedTotal;
    }
}