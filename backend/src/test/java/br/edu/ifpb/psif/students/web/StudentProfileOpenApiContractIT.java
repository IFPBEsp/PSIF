package br.edu.ifpb.psif.students.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.psif.TestcontainersConfiguration;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Garante que o OpenAPI descreve um formato de perfil para cada tipo de usuário.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class StudentProfileOpenApiContractIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldDescribeOneShapePerRole() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/students/{id}/profile'].get.operationId").value("getStudentProfile"))
                .andExpect(jsonPath("$.paths['/me/student-profile'].get.operationId").value("getMyStudentProfile"))
                .andExpect(jsonPath("$.paths['/students/{id}/record-prints'].post.operationId")
                        .value("registerStudentRecordPrint"))
                .andExpect(jsonPath("$.components.schemas.StudentProfileResponse.oneOf", hasSize(4)))
                .andExpect(jsonPath("$.components.schemas.StudentProfileResponse.discriminator.propertyName")
                        .value("view"))
                .andExpect(jsonPath("$.components.schemas.TeacherProfileResponse.properties.header").exists())
                .andExpect(jsonPath("$.components.schemas.TeacherProfileResponse.properties.age").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.TeacherProfileResponse.properties.personalData")
                        .doesNotExist());
    }
}
