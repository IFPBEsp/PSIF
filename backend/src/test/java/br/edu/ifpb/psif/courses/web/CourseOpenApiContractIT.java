package br.edu.ifpb.psif.courses.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.psif.TestcontainersConfiguration;

/**
 * Garante que o contrato OpenAPI definitivo mantém exatamente as rotas e schemas do endpoint provisório.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class CourseOpenApiContractIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldPreserveOpenApiRoutesAndSchemasAfterReplacingProvisionalEndpoint() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/courses'].get.operationId").value("listCourses"))
                .andExpect(jsonPath("$.paths['/courses'].post.operationId").value("createCourse"))
                .andExpect(jsonPath("$.paths['/courses/{id}'].get.operationId").value("getCourse"))
                .andExpect(jsonPath("$.paths['/courses/{id}'].put.operationId").value("updateCourse"))
                .andExpect(jsonPath("$.paths['/courses/{id}'].delete").doesNotExist())
                .andExpect(jsonPath("$.paths['/courses/{id}/inactivate'].post.operationId")
                        .value("inactivateCourse"))
                .andExpect(jsonPath("$.paths['/courses/{id}/reactivate'].post.operationId")
                        .value("reactivateCourse"))
                .andExpect(jsonPath("$.components.schemas.CourseRequest.properties.seriesCount").exists())
                .andExpect(jsonPath("$.components.schemas.CourseResponse.properties.createdBy").exists())
                .andExpect(jsonPath("$.components.schemas.CourseResponse.properties.updatedBy").exists())
                .andExpect(jsonPath("$.components.schemas.PageResponseCourseResponse.properties.totalElements")
                        .exists());
    }
}
