package com.SmartInvoice.SmartInvoice.Service;


import com.SmartInvoice.SmartInvoice.DTO.InvoiceDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceItemDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceVerificationDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceVerificationService {

    public InvoiceVerificationDTO verifyInvoice(InvoiceDTO invoice) {

        List<String> issues = new ArrayList<>();

        BigDecimal calculatedSubtotal = BigDecimal.ZERO;
        BigDecimal calculatedTotal = null;



        if (invoice.getVendor() == null || invoice.getVendor().isBlank()) {
            issues.add("Vendor name is missing");
        }

        if (invoice.getInvoiceNumber() == null ||
                invoice.getInvoiceNumber().isBlank()) {
            issues.add("Invoice number is missing");
        }

        if (invoice.getInvoiceDate() == null) {
            issues.add("Invoice date is missing");
        }

        if (invoice.getLineItems() == null ||
                invoice.getLineItems().isEmpty()) {
            issues.add("Invoice line items are missing");
        }



        if (invoice.getLineItems() != null) {

            for (InvoiceItemDTO item : invoice.getLineItems()) {

                if (item.getDescription() == null ||
                        item.getDescription().isBlank()) {
                    issues.add("A line item has no description");
                }

                if (item.getQuantity() == null ||
                        item.getQuantity() <= 0) {
                    issues.add("Invalid item quantity");
                    continue;
                }

                if (item.getUnitPrice() == null ||
                        item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                    issues.add("Invalid item unit price");
                    continue;
                }

                if (item.getAmount() == null) {
                    issues.add("Line item amount is missing");
                    continue;
                }

                BigDecimal expectedAmount = item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                if (expectedAmount.compareTo(item.getAmount()) != 0) {
                    issues.add(
                            "Line item amount mismatch: " +
                                    item.getDescription()
                    );
                }

                calculatedSubtotal = calculatedSubtotal.add(item.getAmount());
            }
        }



        if (invoice.getSubtotal() == null) {
            issues.add("Subtotal is missing");
        } else if (calculatedSubtotal.compareTo(invoice.getSubtotal()) != 0) {
            issues.add("Subtotal does not match line item amounts");
        }



        if (invoice.getTax() == null ||
                invoice.getTax().compareTo(BigDecimal.ZERO) < 0) {
            issues.add("Tax is missing or invalid");
        }

        if (invoice.getSubtotal() != null && invoice.getTax() != null) {

            calculatedTotal = invoice.getSubtotal().add(invoice.getTax());

            if (invoice.getTotal() == null) {
                issues.add("Grand total is missing");
            } else if (calculatedTotal.compareTo(invoice.getTotal()) != 0) {
                issues.add("Grand total does not match subtotal plus tax");
            }
        }



        InvoiceVerificationDTO result = new InvoiceVerificationDTO();

        result.setStatus(
                issues.isEmpty()
                        ? "READY_FOR_CLERK_REVIEW"
                        : "NEEDS_HUMAN_REVIEW"
        );

        result.setIssues(issues);
        result.setCalculatedSubtotal(calculatedSubtotal);
        result.setCalculatedTotal(calculatedTotal);

        return result;
    }
}