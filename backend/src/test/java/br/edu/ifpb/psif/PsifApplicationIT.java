package br.edu.ifpb.psif;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PsifApplicationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private SessionService sessions;

    private String authorization;

    @BeforeEach
    void authenticate() {
        User user = users.findByEmailIgnoreCase("psicopedagoga@ifpb.edu.br").orElseThrow();
        authorization = "Bearer " + sessions.create(user).accessToken();
    }

    @Test
    void shouldLoadApplicationContext() {
    }

    @Test
    void shouldNotExposeErrorTestRoutes() throws Exception {
        mockMvc.perform(get("/test/errors/ok").header("Authorization", authorization))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.instance").value("/test/errors/ok"));
    }
}
