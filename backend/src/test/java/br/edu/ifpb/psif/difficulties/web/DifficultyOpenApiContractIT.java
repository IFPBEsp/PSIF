package br.edu.ifpb.psif.difficulties.web;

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
 * Garante que o contrato OpenAPI de dificuldades expõe as rotas e schemas esperados.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class DifficultyOpenApiContractIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldExposeDifficultyOpenApiRoutesAndSchemasWithoutDelete() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/difficulties'].get.operationId").value("listDifficulties"))
                .andExpect(jsonPath("$.paths['/difficulties'].post.operationId").value("createDifficulty"))
                .andExpect(jsonPath("$.paths['/difficulties/active'].get.operationId")
                        .value("listActiveDifficulties"))
                .andExpect(jsonPath("$.paths['/difficulties/{id}'].get.operationId").value("getDifficulty"))
                .andExpect(jsonPath("$.paths['/difficulties/{id}'].put.operationId").value("updateDifficulty"))
                .andExpect(jsonPath("$.paths['/difficulties/{id}'].delete").doesNotExist())
                .andExpect(jsonPath("$.paths['/difficulties/{id}/inactivate'].post.operationId")
                        .value("inactivateDifficulty"))
                .andExpect(jsonPath("$.paths['/difficulties/{id}/reactivate'].post.operationId")
                        .value("reactivateDifficulty"))
                .andExpect(jsonPath("$.components.schemas.DifficultyRequest.properties.description").exists())
                .andExpect(jsonPath("$.components.schemas.DifficultyResponse.properties.activeStudentCount").exists())
                .andExpect(jsonPath("$.components.schemas.DifficultyResponse.properties.createdBy").exists())
                .andExpect(jsonPath("$.components.schemas.DifficultyResponse.properties.updatedBy").exists())
                .andExpect(jsonPath("$.components.schemas.DifficultyOptionResponse.properties.name").exists())
                .andExpect(jsonPath("$.components.schemas.PageResponseDifficultyResponse.properties.totalElements")
                        .exists());
    }
}
