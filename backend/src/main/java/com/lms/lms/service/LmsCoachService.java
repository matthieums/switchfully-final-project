package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCoachResponse;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.CoachNotFoundException;
import com.lms.lms.mapper.LmsCoachMapper;
import com.lms.lms.repository.LmsCoachRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LmsCoachService {
    private final LmsCoachRepository lmsCoachRepository;

    public LmsCoachService(LmsCoachRepository lmsCoachRepository) {
        this.lmsCoachRepository = lmsCoachRepository;
    }

    public LmsCoach findById(Long id) {
        return lmsCoachRepository.findById(id)
                .orElseThrow(CoachNotFoundException::new);
    }

    public void ensureCoach(LmsUser user) {
        if (!lmsCoachRepository.existsById(user.getId())) {
            lmsCoachRepository.save(new LmsCoach.CoachBuilder().withUser(user).build());
        }
    }

    public void addCoach(LmsCoach coach) {
        lmsCoachRepository.save(coach);
    }

    public List<LmsCoach> getCoachesFromClass(Long classId) {
        return lmsCoachRepository.findByLmsClasses_Id(classId);
    }
}
