package com.firstclub.membership.service;

import com.firstclub.membership.domain.User;
import com.firstclub.membership.dto.UserDtos.CreateUserRequest;
import com.firstclub.membership.dto.UserDtos.UserResponse;
import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.support.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("A user already exists with email " + request.email());
        }
        User saved = userRepository.save(new User(request.name(), request.email(), request.cohort()));
        return DtoMapper.toUserResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(DtoMapper::toUserResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("User", id));
        return DtoMapper.toUserResponse(user);
    }
}
