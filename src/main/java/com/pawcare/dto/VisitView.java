package com.pawcare.dto;

import com.pawcare.model.Invoice;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.Visit;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A visit with the records the viewer is allowed to see. invoiceId is null if not billed yet. */
public record VisitView(Long id, LocalDate visitDate, Long petId, String petName, String ownerName,
                        BigDecimal estimatedCost, BigDecimal finalCost, BigDecimal ownerBudget, String status,
                        List<RecordView> records, Long invoiceId) {

    public static VisitView from(Visit visit, List<TreatmentRecord> visibleRecords, Invoice invoice) {
        List<RecordView> recordViews = new ArrayList<>();
        for (TreatmentRecord record : visibleRecords) {
            recordViews.add(RecordView.from(record));
        }
        Long invoiceId = null;
        if (invoice != null) {
            invoiceId = invoice.getId();
        }
        return new VisitView(visit.getId(), visit.getVisitDate(), visit.getPet().getId(), visit.getPet().getName(),
                visit.getPet().getOwner().getName(), visit.getEstimatedCost(), visit.getFinalCost(),
                visit.getPet().getOwner().getBudgetLimit(), visit.getStatus().name(), recordViews, invoiceId);
    }
}
