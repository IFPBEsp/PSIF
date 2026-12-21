package br.edu.ifpb.psif.staff.web;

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
 * Confere o contrato OpenAPI das rotas da equipe, que o Orval usa para gerar o client.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class StaffOpenApiContractIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldPublishStaffRoutesAndSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/staff'].get.operationId").value("listStaff"))
                .andExpect(jsonPath("$.paths['/staff'].post.operationId").value("createStaffMember"))
                .andExpect(jsonPath("$.paths['/staff/job-titles'].get.operationId").value("listStaffJobTitles"))
                .andExpect(jsonPath("$.paths['/staff/{id}'].get.operationId").value("getStaffMember"))
                .andExpect(jsonPath("$.paths['/staff/{id}'].put.operationId").value("updateStaffMember"))
                .andExpect(jsonPath("$.paths['/staff/{id}'].delete").doesNotExist())
                .andExpect(jsonPath("$.paths['/staff/{id}/inactivate'].post.operationId")
                        .value("inactivateStaffMember"))
                .andExpect(jsonPath("$.paths['/staff/{id}/reactivate'].post.operationId")
                        .value("reactivateStaffMember"))
                .andExpect(jsonPath("$.components.schemas.CreateStaffMemberRequest.properties.password").exists())
                .andExpect(jsonPath("$.components.schemas.UpdateStaffMemberRequest.properties.password")
                        .doesNotExist())
                .andExpect(jsonPath("$.components.schemas.CreatedStaffMemberResponse.properties.provisionalPassword")
                        .exists())
                .andExpect(jsonPath("$.components.schemas.StaffMemberResponse.properties.password").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.StaffMemberResponse.properties.updatedBy").exists());
    }
}
