package br.edu.ifpb.psif.courses.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.psif.TestcontainersConfiguration;

/**
 * Testes de integração do endpoint provisório de cursos no perfil dev.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class CourseControllerDevIT {

    private static final String TIN_ID = "20000000-0000-0000-0000-000000000001";
    private static final String TAD_ID = "20000000-0000-0000-0000-000000000002";
    private static final String UNKNOWN_ID = "20000000-0000-0000-0000-0000000000ff";
    private static final String BODY = "{\"code\":\"INF\",\"name\":\"Informática\",\"seriesCount\":3}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListCoursesWithFinalShape() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.content[0].code").value("TIN"))
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.content[0].createdBy.id").exists())
                .andExpect(jsonPath("$.content[0].createdBy.name").exists())
                .andExpect(jsonPath("$.content[0].updatedAt").exists())
                .andExpect(jsonPath("$.content[1].code").value("TAD"))
                .andExpect(jsonPath("$.content[1].updatedAt", nullValue()))
                .andExpect(jsonPath("$.content[1].updatedBy", nullValue()));
    }

    @Test
    void shouldGetCourseById() throws Exception {
        mockMvc.perform(get("/courses/" + TIN_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TIN_ID))
                .andExpect(jsonPath("$.name").value("Técnico em Informática"))
                .andExpect(jsonPath("$.seriesCount").value(4));
    }

    @Test
    void shouldReturnProblemDetailWhenCourseDoesNotExist() throws Exception {
        mockMvc.perform(get("/courses/" + UNKNOWN_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("Curso não encontrado."))
                .andExpect(jsonPath("$.instance").value("/courses/" + UNKNOWN_ID));
    }

    @Test
    void shouldCreateCourseAsActiveWithLocation() throws Exception {
        mockMvc.perform(post("/courses").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.code").value("INF"))
                .andExpect(jsonPath("$.name").value("Informática"))
                .andExpect(jsonPath("$.seriesCount").value(3))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.updatedAt", nullValue()));
    }

    @Test
    void shouldUpdateCourseKeepingStatus() throws Exception {
        mockMvc.perform(put("/courses/" + TIN_ID).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TIN_ID))
                .andExpect(jsonPath("$.code").value("INF"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.updatedBy.id").exists());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownCourse() throws Exception {
        mockMvc.perform(put("/courses/" + UNKNOWN_ID).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldInactivateAndReactivateCourse() throws Exception {
        mockMvc.perform(post("/courses/" + TAD_ID + "/inactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
        mockMvc.perform(post("/courses/" + TAD_ID + "/reactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldNotExposeCourseDeletion() throws Exception {
        mockMvc.perform(delete("/courses/" + TIN_ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").value("Método não permitido"));
    }

    @Test
    void shouldPublishFinalContractInOpenApi() throws Exception {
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
