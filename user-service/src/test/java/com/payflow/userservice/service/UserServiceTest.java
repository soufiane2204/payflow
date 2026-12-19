package com.payflow.userservice.service;

import com.payflow.userservice.dto.UserRequest;
import com.payflow.userservice.dto.UserResponse;
import com.payflow.userservice.entity.User;
import com.payflow.userservice.exception.EmailAlreadyExistsException;
import com.payflow.userservice.exception.UserNotFoundException;
import com.payflow.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;   // fake DB

    @InjectMocks
    private UserService service;         // the real class we test

    private UserRequest request;
    private User existingUser;

    @BeforeEach
    void setUp() {
        request = new UserRequest("Soufiane", "Rachid", "soufiane@payflow.ma", "+212600000000");

        existingUser = User.builder()
                .id(1L)
                .firstName("Soufiane")
                .lastName("Rachid")
                .email("soufiane@payflow.ma")
                .phone("+212600000000")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ---------- create ----------

    @Test
    void create_newEmail_savesAndReturnsUser() {
        // Given
        when(repository.existsByEmail("soufiane@payflow.ma")).thenReturn(false);
        when(repository.save(any(User.class))).thenReturn(existingUser);

        // When
        UserResponse response = service.create(request);

        // Then
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("soufiane@payflow.ma");
        verify(repository).save(any(User.class));
    }

    @Test
    void create_emailAlreadyUsed_throws() {
        // Given
        when(repository.existsByEmail("soufiane@payflow.ma")).thenReturn(true);

        // When + Then
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    // ---------- getById ----------

    @Test
    void getById_exists_returnsUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingUser));

        UserResponse response = service.getById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.firstName()).isEqualTo("Soufiane");
    }

    @Test
    void getById_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ---------- getAll ----------

    @Test
    void getAll_returnsAllUsers() {
        when(repository.findAll()).thenReturn(List.of(existingUser));

        List<UserResponse> result = service.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).email()).isEqualTo("soufiane@payflow.ma");
    }

    // ---------- update ----------

    @Test
    void update_exists_updatesFields() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingUser));
        UserRequest changes = new UserRequest("Soufiane", "Rachidi", "soufiane@payflow.ma", "+212611111111");

        UserResponse response = service.update(1L, changes);

        assertThat(response.lastName()).isEqualTo("Rachidi");
        assertThat(response.phone()).isEqualTo("+212611111111");
    }

    @Test
    void update_emailTakenByAnotherUser_throws() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(repository.existsByEmail("sara@payflow.ma")).thenReturn(true);
        UserRequest changes = new UserRequest("Soufiane", "Rachid", "sara@payflow.ma", null);

        assertThatThrownBy(() -> service.update(1L, changes))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void update_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ---------- delete ----------

    @Test
    void delete_exists_deletesUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingUser));

        service.delete(1L);

        verify(repository).delete(existingUser);
    }

    @Test
    void delete_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(UserNotFoundException.class);

        verify(repository, never()).delete(any());
    }
}