package com.pawcare.service;

import com.pawcare.dto.PayoutView;
import com.pawcare.model.FixedFeePerServiceRule;
import com.pawcare.model.PayoutRule;
import com.pawcare.model.PercentageRule;
import com.pawcare.model.RecordStatus;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.VisitStatus;
import com.pawcare.repository.StaffMemberRepository;
import com.pawcare.repository.TreatmentRecordRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Works out what each staff member earned. Only completed records of approved visits count. */
@Service
@Transactional(readOnly = true)
public class PayoutService {

    private final TreatmentRecordRepository records;
    private final StaffMemberRepository staff;

    public PayoutService(TreatmentRecordRepository records, StaffMemberRepository staff) {
        this.records = records;
        this.staff = staff;
    }

    /** Vets get 30% of the service cost, groomers a fixed 15 EUR per service, others 10%. */
    public PayoutRule ruleFor(StaffMember member) {
        if (member.getRole() == StaffRole.VETERINARIAN) {
            return new PercentageRule(new BigDecimal("30"));
        }
        if (member.getRole() == StaffRole.GROOMER) {
            return new FixedFeePerServiceRule(new BigDecimal("15"));
        }
        return new PercentageRule(new BigDecimal("10"));
    }

    public PayoutView calculate(StaffMember member) {
        PayoutRule rule = ruleFor(member);
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        int count = 0;
        for (TreatmentRecord record : records.findByPerformedByIdAndStatus(member.getId(), RecordStatus.COMPLETED)) {
            if (record.getVisit().getStatus() == VisitStatus.APPROVED) {
                total = total.add(rule.calculate(record)); // we do not know or care which rule it is
                count++;
            }
        }
        return new PayoutView(member.getId(), member.getName(), member.getRole().name(), describe(rule), count, total);
    }

    public List<PayoutView> calculateForEveryone() {
        List<PayoutView> result = new ArrayList<>();
        for (StaffMember member : staff.findAll()) {
            result.add(calculate(member));
        }
        return result;
    }

    private String describe(PayoutRule rule) {
        if (rule instanceof PercentageRule) {
            return ((PercentageRule) rule).getPercentage().stripTrailingZeros().toPlainString() + "% of service cost";
        }
        if (rule instanceof FixedFeePerServiceRule) {
            return ((FixedFeePerServiceRule) rule).getFee() + " EUR per service";
        }
        return "custom rule";
    }
}
