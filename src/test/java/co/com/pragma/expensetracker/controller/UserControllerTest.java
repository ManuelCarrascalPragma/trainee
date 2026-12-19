package co.com.pragma.expensetracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.com.pragma.expensetracker.dto.UserRequest;
import co.com.pragma.expensetracker.dto.UserResponse;
import co.com.pragma.expensetracker.exception.DuplicateResourceException;
import co.com.pragma.expensetracker.exception.GlobalExceptionHandler;
import co.com.pragma.expensetracker.exception.ResourceNotFoundException;
import co.com.pragma.expensetracker.service.UserService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    private static final String VALID_BODY = """
            {"name":"Ana","email":"ana@mail.com","monthlyBudget":1500.00}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserResponse response() {
        return new UserResponse(1L, "Ana", "ana@mail.com", new BigDecimal("1500.00"));
    }

    @Test
    void createReturns201() throws Exception {
        when(userService.create(any(UserRequest.class))).thenReturn(response());

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ana@mail.com"));
    }

    @Test
    void createWithBlankNameReturns400() throws Exception {
        String body = """
                {"name":"","email":"ana@mail.com","monthlyBudget":1500.00}""";

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void createWithInvalidEmailReturns400() throws Exception {
        String body = """
                {"name":"Ana","email":"not-an-email","monthlyBudget":1500.00}""";

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithDuplicatedEmailReturns409() throws Exception {
        when(userService.create(any(UserRequest.class))).thenThrow(new DuplicateResourceException("Email is already registered"));

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void findAllReturns200() throws Exception {
        when(userService.findAll()).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ana"));
    }

    @Test
    void findByIdReturns200() throws Exception {
        when(userService.findById(1L)).thenReturn(response());

        mockMvc.perform(get("/api/v1/users/1")).andExpect(status().isOk());
    }

    @Test
    void findByIdMissingReturns404ProblemDetail() throws Exception {
        when(userService.findById(99L)).thenThrow(new ResourceNotFoundException("User", 99L));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User with id 99 was not found"));
    }

    @Test
    void findByIdWithNonNumericIdReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/users/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void updateReturns200() throws Exception {
        when(userService.update(eq(1L), any(UserRequest.class))).thenReturn(response());

        mockMvc.perform(put("/api/v1/users/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void updateMissingReturns404() throws Exception {
        when(userService.update(eq(99L), any(UserRequest.class))).thenThrow(new ResourceNotFoundException("User", 99L));

        mockMvc.perform(put("/api/v1/users/99").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/users/1")).andExpect(status().isNoContent());
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        doThrow(new ResourceNotFoundException("User", 99L)).when(userService).delete(99L);

        mockMvc.perform(delete("/api/v1/users/99")).andExpect(status().isNotFound());
    }
}
