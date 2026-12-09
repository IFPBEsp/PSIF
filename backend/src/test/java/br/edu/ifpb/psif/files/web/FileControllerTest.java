package br.edu.ifpb.psif.files.web;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.files.application.FileContent;
import br.edu.ifpb.psif.files.application.FileService;
import br.edu.ifpb.psif.files.application.FileUpload;
import br.edu.ifpb.psif.files.application.FileView;
import br.edu.ifpb.psif.files.domain.FileOwner;
import br.edu.ifpb.psif.shared.error.AccessDeniedProblem;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.GlobalExceptionHandler;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes do contrato HTTP de arquivos, com o servico simulado e sem banco.
 */
class FileControllerTest {

    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};

    private FileService files;
    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        files = mock(FileService.class);
        user = User.createAwaitingFirstAccess(
                "Ana", "ana@ifpb.edu.br", "{bcrypt}hash", UserRole.PSYCHOPEDAGOGUE, "Psicopedagoga");
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new SessionAuthentication(user, null), null, List.of()));

        mockMvc = MockMvcBuilders.standaloneSetup(new FileController(files))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setLocaleResolver(new FixedLocaleResolver(Locale.forLanguageTag("pt-BR")))
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldUploadAndAnswerWithFileDataOnly() throws Exception {
        UUID ownerId = UUID.randomUUID();
        when(files.upload(eq(user), eq(new FileOwner("STUDENT_PHOTO", ownerId)), any(FileUpload.class)))
                .thenReturn(view("Laudo.pdf"));

        mockMvc.perform(multipart("/files")
                        .file(new MockMultipartFile("file", "Laudo.pdf", "application/pdf", PDF))
                        .param("ownerType", "STUDENT_PHOTO")
                        .param("ownerId", ownerId.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laudo.pdf"))
                .andExpect(jsonPath("$.contentType").value("application/pdf"))
                .andExpect(jsonPath("$.uploadedByName").value("Ana"))
                .andExpect(content().string(not(containsString("storage"))))
                .andExpect(content().string(not(containsString("minio"))));
    }

    @Test
    void shouldAnswerRejectedFileWithPrdMessage() throws Exception {
        when(files.upload(any(), any(), any()))
                .thenThrow(new BusinessRuleException("A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo."));

        mockMvc.perform(multipart("/files")
                        .file(new MockMultipartFile("file", "foto.pdf", "application/pdf", PDF))
                        .param("ownerType", "STUDENT_PHOTO")
                        .param("ownerId", UUID.randomUUID().toString()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo."));
    }

    @Test
    void shouldServeContentInlineWithoutRedirectOrStorageAddress() throws Exception {
        UUID fileId = UUID.randomUUID();
        when(files.open(user, fileId))
                .thenReturn(new FileContent("Laudo médico.pdf", "application/pdf", PDF.length, new ByteArrayInputStream(PDF)));

        mockMvc.perform(get("/files/{id}/content", fileId))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().longValue("Content-Length", PDF.length))
                .andExpect(header().string("Content-Disposition", containsString("inline")))
                .andExpect(header().string("Content-Disposition", containsString("filename*=UTF-8''Laudo%20m%C3%A9dico.pdf")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(header().doesNotExist("Location"))
                .andExpect(content().bytes(PDF));
    }

    @Test
    void shouldAnswerHiddenFileAsNotFound() throws Exception {
        UUID fileId = UUID.randomUUID();
        when(files.open(user, fileId)).thenThrow(new ResourceNotFoundException("Arquivo não encontrado."));

        mockMvc.perform(get("/files/{id}/content", fileId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Arquivo não encontrado."));
    }

    @Test
    void shouldAnswerViewerWhoCannotManageAsAccessDenied() throws Exception {
        UUID fileId = UUID.randomUUID();
        doThrow(new AccessDeniedException(AccessDeniedProblem.DETAIL)).when(files).delete(user, fileId);

        mockMvc.perform(delete("/files/{id}", fileId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value(AccessDeniedProblem.TYPE.toString()));
    }

    @Test
    void shouldDeleteWithNoContent() throws Exception {
        UUID fileId = UUID.randomUUID();

        mockMvc.perform(delete("/files/{id}", fileId)).andExpect(status().isNoContent());

        verify(files).delete(user, fileId);
    }

    @Test
    void shouldListFilesOfOwner() throws Exception {
        UUID ownerId = UUID.randomUUID();
        when(files.list(user, new FileOwner("STUDENT_PHOTO", ownerId))).thenReturn(List.of(view("foto.png")));

        mockMvc.perform(get("/files").param("ownerType", "STUDENT_PHOTO").param("ownerId", ownerId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("foto.png"));
    }

    private static FileView view(String name) {
        return new FileView(UUID.randomUUID(), name, "application/pdf", PDF.length, Instant.now(), "Ana");
    }
}
