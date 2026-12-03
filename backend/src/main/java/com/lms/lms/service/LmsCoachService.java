package com.lms.lms.service;

import com.lms.lms.domain.LmsCoach;
import com.lms.lms.exception.CoachNotFoundException;
import com.lms.lms.repository.LmsCoachRepository;
import org.springframework.stereotype.Service;

@Service
public class LmsCoachService {
    private final LmsCoachRepository lmsCoachRepository;

    public LmsCoachService(LmsCoachRepository lmsCoachRepository) {
        this.lmsCoachRepository = lmsCoachRepository;
    }

    LmsCoach findById(Long id) {
        return lmsCoachRepository.findById(id)
                .orElseThrow(CoachNotFoundException::new);
    }

    public void addCoach(LmsCoach coach) {
        lmsCoachRepository.save(coach);
    }
}
