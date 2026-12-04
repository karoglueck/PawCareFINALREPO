package com.pawcare.repository;

import com.pawcare.model.RecordStatus;
import com.pawcare.model.TreatmentRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreatmentRecordRepository extends JpaRepository<TreatmentRecord, Long> {

    List<TreatmentRecord> findByVisitId(Long visitId);

    List<TreatmentRecord> findByPerformedByIdAndStatus(Long staffMemberId, RecordStatus status);
}
