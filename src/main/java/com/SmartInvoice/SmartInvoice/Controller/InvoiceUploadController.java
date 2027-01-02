package com.SmartInvoice.SmartInvoice.Controller;

import com.SmartInvoice.SmartInvoice.DTO.InvoiceDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceProcessingResponseDTO;
import com.SmartInvoice.SmartInvoice.Service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceUploadController {
    private final InvoiceService invoiceService;

    public InvoiceUploadController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/upload")
    public ResponseEntity<InvoiceProcessingResponseDTO> uploadPdf(@PathVariable("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        InvoiceProcessingResponseDTO extractedText = invoiceService.InvoiceProcess(file);

        return ResponseEntity.ok(extractedText);
    }
}
