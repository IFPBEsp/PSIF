package br.edu.ifpb.psif.courses.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.psif.TestcontainersConfiguration;

/**
 * Testes de integração que garantem que o endpoint provisório de cursos não existe em produção.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("production")
class CourseControllerProductionIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext context;

    @Test
    void shouldNotRegisterProvisionalController() {
        assertThat(context.getBeansOfType(CourseController.class)).isEmpty();
    }

    @Test
    void shouldNotExposeCourseRoutes() throws Exception {
        mockMvc.perform(get("/courses")).andExpect(status().isNotFound());
        mockMvc.perform(post("/courses").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }
}
