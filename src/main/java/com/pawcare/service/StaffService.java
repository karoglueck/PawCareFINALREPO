package com.pawcare.service;

import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.NotFoundException;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.repository.StaffMemberRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StaffService {

    private final StaffMemberRepository staff;

    public StaffService(StaffMemberRepository staff) {
        this.staff = staff;
    }

    public List<StaffMember> listAll() {
        return staff.findAll();
    }

    /** Only vets and groomers treat animals, so only they can be booked. */
    public List<StaffMember> listBookable() {
        List<StaffMember> result = new ArrayList<>();
        for (StaffMember member : staff.findAll()) {
            if (member.getRole() == StaffRole.VETERINARIAN || member.getRole() == StaffRole.GROOMER) {
                result.add(member);
            }
        }
        return result;
    }

    public StaffMember getStaff(Long id) {
        if (id == null) {
            throw new InvalidInputException("Please choose a staff member");
        }
        StaffMember member = staff.findById(id).orElse(null);
        if (member == null) {
            throw new NotFoundException("Staff member", id);
        }
        return member;
    }
}
