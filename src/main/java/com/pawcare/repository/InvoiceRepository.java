package com.pawcare.repository;

import com.pawcare.model.Invoice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findAllByOrderByIssuedOnDesc();

    List<Invoice> findByOwnerIdOrderByIssuedOnDesc(Long ownerId);

    /** The invoice of this visit, or null if the visit was not billed yet. */
    Invoice findByVisitId(Long visitId);
}
