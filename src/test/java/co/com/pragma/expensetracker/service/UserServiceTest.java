package co.com.pragma.expensetracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.com.pragma.expensetracker.dto.UserRequest;
import co.com.pragma.expensetracker.dto.UserResponse;
import co.com.pragma.expensetracker.exception.DuplicateResourceException;
import co.com.pragma.expensetracker.exception.ResourceNotFoundException;
import co.com.pragma.expensetracker.mapper.IUserMapper;
import co.com.pragma.expensetracker.model.User;
import co.com.pragma.expensetracker.repository.IUserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mapstruct.factory.Mappers;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private IUserRepository userRepository;

    @Spy
    private IUserMapper userMapper = Mappers.getMapper(IUserMapper.class);

    @InjectMocks
    private UserService userService;

    private final UserRequest request = new UserRequest("Ana", "ana@mail.com", new BigDecimal("1500.00"));

    private User existingUser() {
        User user = new User();
        user.setId(1L);
        user.setName("Ana");
        user.setEmail("ana@mail.com");
        user.setMonthlyBudget(new BigDecimal("1500.00"));
        return user;
    }

    @Test
    void createSavesAndReturnsUser() {
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(existingUser());

        UserResponse response = userService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("ana@mail.com");
    }

    @Test
    void createRejectsDuplicatedEmail() {
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void findAllReturnsMappedUsers() {
        when(userRepository.findAll()).thenReturn(List.of(existingUser()));

        assertThat(userService.findAll()).hasSize(1);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateChangesFields() {
        User user = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot("new@mail.com", 1L)).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.update(1L,
                new UserRequest("Ana Maria", "new@mail.com", new BigDecimal("2000.00")));

        assertThat(response.name()).isEqualTo("Ana Maria");
        assertThat(response.email()).isEqualTo("new@mail.com");
    }

    @Test
    void updateRejectsEmailUsedByAnotherUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));
        when(userRepository.existsByEmailAndIdNot("ana@mail.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> userService.update(1L, request)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void updateThrowsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(99L, request)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRemovesExistingUser() {
        User user = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.delete(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
