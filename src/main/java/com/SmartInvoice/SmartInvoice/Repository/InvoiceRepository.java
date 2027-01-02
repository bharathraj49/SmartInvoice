package com.SmartInvoice.SmartInvoice.Repository;

import com.SmartInvoice.SmartInvoice.Entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity,Long> {
    Optional<InvoiceEntity> findByInvoiceNumber(String invoiceNumber);


    List<InvoiceEntity> findByVendorIgnoreCase(String vendor);


    boolean existsByVendorIgnoreCaseAndInvoiceNumber(
            String vendor,
            String invoiceNumber
    );

}
