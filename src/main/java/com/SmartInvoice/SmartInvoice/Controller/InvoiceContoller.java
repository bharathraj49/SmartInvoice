package com.SmartInvoice.SmartInvoice.Controller;

import com.SmartInvoice.SmartInvoice.DTO.InvoiceProcessingResponseDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceVerificationDTO;
import com.SmartInvoice.SmartInvoice.Entity.InvoiceEntity;
import com.SmartInvoice.SmartInvoice.Service.InvoiceService;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceContoller {


    private final InvoiceService invoiceService;

    public InvoiceContoller(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }



    @GetMapping
    public ResponseEntity<List<InvoiceEntity>> getAllInvoice(){
        return ResponseEntity.ok(invoiceService.getAllInvoice());
    }
    @GetMapping("/invoiceNumber/{invoiceNumber}")
     public ResponseEntity<InvoiceEntity> getByInvoiceNumber(@PathVariable String invoiceNumber){
        return ResponseEntity.ok(invoiceService.getInvoice(invoiceNumber));
    }
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceEntity> getById(@PathVariable Long id){
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }
    @GetMapping("/vendor/{vendor}")
    public ResponseEntity<List<InvoiceEntity>> getByVendor(@PathVariable String vendor){
        return ResponseEntity.ok(invoiceService.getByVendor(vendor));
    }
}
