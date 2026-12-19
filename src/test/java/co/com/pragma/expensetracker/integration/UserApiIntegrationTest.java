package co.com.pragma.expensetracker.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.com.pragma.expensetracker.TestcontainersConfiguration;
import co.com.pragma.expensetracker.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UserApiIntegrationTest {

    private static final String BODY = """
            {"name":"Ana","email":"ana@mail.com","monthlyBudget":1500.00}""";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IUserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void fullCrudFlowPersistsInDatabase() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andReturn();
        String id = extractId(created.getResponse().getContentAsString());

        mockMvc.perform(get("/api/v1/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana"));

        String updated = """
                {"name":"Ana Maria","email":"ana@mail.com","monthlyBudget":2000.00}""";
        mockMvc.perform(put("/api/v1/users/" + id).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Maria"));

        mockMvc.perform(delete("/api/v1/users/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/users/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void duplicatedEmailReturns409() throws Exception {
        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict());
    }

    private String extractId(String json) {
        return json.replaceAll(".*\"id\":(\\d+).*", "$1");
    }
}
