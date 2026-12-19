package co.com.pragma.expensetracker.service;

import co.com.pragma.expensetracker.dto.UserRequest;
import co.com.pragma.expensetracker.dto.UserResponse;
import co.com.pragma.expensetracker.exception.DuplicateResourceException;
import co.com.pragma.expensetracker.exception.ResourceNotFoundException;
import co.com.pragma.expensetracker.mapper.IUserMapper;
import co.com.pragma.expensetracker.model.User;
import co.com.pragma.expensetracker.repository.IUserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final IUserRepository userRepository;
    private final IUserMapper userMapper;

    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        User saved = userRepository.save(userMapper.toEntity(request));
        log.info("User created with id {}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userMapper.toResponse(getUserOrThrow(id));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = getUserOrThrow(id);
        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Email is already registered");
        }
        userMapper.updateEntity(request, user);
        log.info("User updated with id {}", id);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        userRepository.delete(getUserOrThrow(id));
        log.info("User deleted with id {}", id);
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
