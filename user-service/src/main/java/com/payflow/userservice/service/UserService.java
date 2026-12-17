package com.payflow.userservice.service;

import com.payflow.userservice.dto.*;
import com.payflow.userservice.entity.User;
import com.payflow.userservice.exception.*;
import com.payflow.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public UserResponse create(UserRequest req) {
        if (repository.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException(req.email());
        }
        User user = User.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .phone(req.phone())
                .build();
        return UserResponse.from(repository.save(user));
    }

    public UserResponse getById(Long id) {
        return UserResponse.from(find(id));
    }

    public List<UserResponse> getAll() {
        return repository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse update(Long id, UserRequest req) {
        User user = find(id);
        if (!user.getEmail().equals(req.email()) && repository.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException(req.email());
        }
        user.setFirstName(req.firstName());
        user.setLastName(req.lastName());
        user.setEmail(req.email());
        user.setPhone(req.phone());
        return UserResponse.from(user);
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    private User find(Long id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}