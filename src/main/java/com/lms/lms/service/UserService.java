package com.lms.lms.service;

import com.lms.lms.exception.ForbiddenException;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.LmsUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    LmsUserRepository lmsUserRepository;

    public UserService(LmsUserRepository lmsUserRepository) {
        this.lmsUserRepository = lmsUserRepository;
    }

    public Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null){
            throw new ForbiddenException("Invalid Authentication");
        }
        Jwt jwt = (Jwt) authentication.getPrincipal();
        if(jwt == null){
            throw new ForbiddenException("Invalid Authentication");
        }
        return lmsUserRepository.findIdByKeycloakId(jwt.getSubject())
                .orElseThrow(UserNotFoundException::new);
    }
}
