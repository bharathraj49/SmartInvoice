package com.SmartInvoice.SmartInvoice.Service;

import com.SmartInvoice.SmartInvoice.Entity.InvoiceEntity;
import com.SmartInvoice.SmartInvoice.Repository.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }


    public InvoiceEntity saveInvoice(InvoiceEntity invoice){
        boolean exists = invoiceRepository.existsByVendorIgnoreCaseAndInvoiceNumber(invoice.getVendor(),invoice.getInvoiceNumber());
        if(exists){
            throw new RuntimeException("Already this invoice present");
        }
        return invoiceRepository.save(invoice);


    }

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

}
