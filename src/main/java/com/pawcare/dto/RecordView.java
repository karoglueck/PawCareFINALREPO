package com.pawcare.dto;

import com.pawcare.model.ConsultationRecord;
import com.pawcare.model.GroomingRecord;
import com.pawcare.model.SurgeryRecord;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.VaccinationRecord;
import java.math.BigDecimal;

/** One treatment record, with the fields of its own type joined into one "details" text. */
public record RecordView(Long id, String type, String service, BigDecimal cost, String status,
                         String performedBy, boolean medical, String details) {

    public static RecordView from(TreatmentRecord r) {
        String details = "";
        if (r instanceof ConsultationRecord) {
            ConsultationRecord c = (ConsultationRecord) r;
            details = "Symptoms: " + c.getSymptoms() + " | Diagnosis: " + text(c.getDiagnosis())
                    + " | Prescription: " + text(c.getPrescription());
        } else if (r instanceof VaccinationRecord) {
            VaccinationRecord v = (VaccinationRecord) r;
            details = "Vaccine: " + v.getVaccine() + " | Batch: " + v.getBatchNumber() + " | Dose " + v.getDoseNumber();
        } else if (r instanceof SurgeryRecord) {
            SurgeryRecord s = (SurgeryRecord) r;
            details = "Procedure: " + s.getProcedure() + " | Anaesthesia: " + s.getAnaesthesia()
                    + " | Recovery: " + text(s.getRecoveryNotes());
        } else if (r instanceof GroomingRecord) {
            GroomingRecord g = (GroomingRecord) r;
            details = "Service: " + g.getServiceType() + " | Coat: " + g.getCoatCondition()
                    + " | Products: " + text(g.getProductsUsed());
        }
        // getRecordType() and isMedical() are answered by the subclass (polymorphism)
        return new RecordView(r.getId(), r.getRecordType(), r.getService(), r.getCost(), r.getStatus().name(),
                r.getPerformedBy().getName(), r.isMedical(), details);
    }

    private static String text(String value) {
        if (value == null) {
            return "-";
        }
        return value;
    }
}
