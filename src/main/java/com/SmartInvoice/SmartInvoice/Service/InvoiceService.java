package com.SmartInvoice.SmartInvoice.Service;

import com.SmartInvoice.SmartInvoice.DTO.InvoiceDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceItemDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceProcessingResponseDTO;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceVerificationDTO;
import com.SmartInvoice.SmartInvoice.Entity.InvoiceEntity;
import com.SmartInvoice.SmartInvoice.Entity.InvoiceItem;
import com.SmartInvoice.SmartInvoice.Repository.InvoiceRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private  final PdfService pdfService;
    private final GeminiService geminiservice;
    private final InvoiceVerificationService  invoiceVerificationService;
    public InvoiceService(InvoiceRepository invoiceRepository,PdfService pdfService,GeminiService geminiService,InvoiceVerificationService invoiceVerificationService) {
        this.invoiceRepository = invoiceRepository;
        this.pdfService=pdfService;
        this.geminiservice=geminiService;
        this.invoiceVerificationService= invoiceVerificationService;
    }

@Transactional
    public InvoiceEntity saveInvoice(InvoiceDTO invoice,InvoiceVerificationDTO verificationService) {
        boolean exists = invoiceRepository.existsByVendorIgnoreCaseAndInvoiceNumber(invoice.getVendor(), invoice.getInvoiceNumber());
        if (exists) {
            throw new RuntimeException("Already this invoice present");
        }
        InvoiceEntity invoiceEntity= convertToEntity(invoice,verificationService);
    InvoiceEntity savedInvoice = invoiceRepository.save(invoiceEntity);

   return savedInvoice;
    }


    private InvoiceEntity convertToEntity(
            InvoiceDTO invoice,
            InvoiceVerificationDTO verification) {

        InvoiceEntity entity = new InvoiceEntity();

        entity.setVendor(invoice.getVendor());
        entity.setInvoiceNumber(invoice.getInvoiceNumber());
        entity.setInvoiceDate(invoice.getInvoiceDate());
        entity.setDueDate(invoice.getDueDate());
        entity.setSubtotal(invoice.getSubtotal());
        entity.setTax(invoice.getTax());
        entity.setTotal(invoice.getTotal());

        entity.setVerificationStatus(verification.getStatus());

        for (InvoiceItemDTO dto : invoice.getLineItems()) {

            InvoiceItem item = new InvoiceItem();

            item.setDescription(dto.getDescription());
            item.setQuantity(dto.getQuantity());
            item.setUnitPrice(dto.getUnitPrice());
            item.setAmount(dto.getAmount());

            entity.addLineItem(item);
        }

        return entity;
    }

   @Transactional
    public List<InvoiceEntity> getAllInvoice(){
        return invoiceRepository.findAll();
    }

    public InvoiceEntity getInvoice(String invoiceNumber){
        InvoiceEntity invoice= invoiceRepository.findByInvoiceNumber(invoiceNumber).orElseThrow(()-> new RuntimeException("Invoice not found"));
        return invoice;

    }
    public InvoiceEntity getInvoiceById(Long id){
        InvoiceEntity invoice = invoiceRepository.findById(id).orElseThrow(()-> new RuntimeException("Invoice Not Found"));
        return invoice;
    }
    public List<InvoiceEntity> getByVendor(String vendor){
        List<InvoiceEntity> invoice = invoiceRepository.findByVendorIgnoreCase(vendor);
        return invoice;
    }

    @Transactional
    public InvoiceProcessingResponseDTO InvoiceProcess(MultipartFile file)
            throws IOException {


        String invoiceText = pdfService.BytePdfToDocument(file);

        if (invoiceText == null || invoiceText.isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in PDF"
            );
        }


        InvoiceDTO invoice =
                geminiservice.extractInvoiceDetails(invoiceText);


        InvoiceVerificationDTO verification =
                invoiceVerificationService.verifyInvoice(invoice);


        InvoiceEntity savedInvoice =
                saveInvoice(invoice, verification);


        InvoiceProcessingResponseDTO response =
                new InvoiceProcessingResponseDTO();

        response.setInvoice(invoice);
        response.setVerification(verification);

        return response;
    }


}
