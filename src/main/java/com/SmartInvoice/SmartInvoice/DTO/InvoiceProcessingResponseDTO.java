package com.SmartInvoice.SmartInvoice.DTO;

public class InvoiceProcessingResponseDTO {

    private InvoiceDTO invoice;
    private InvoiceVerificationDTO verification;

    public InvoiceDTO getInvoice() {
        return invoice;
    }

    public void setInvoice(InvoiceDTO invoice) {
        this.invoice = invoice;
    }

    public InvoiceVerificationDTO getVerification() {
        return verification;
    }

    public void setVerification(InvoiceVerificationDTO verification) {
        this.verification = verification;
    }
}