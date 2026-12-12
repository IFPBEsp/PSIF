package br.edu.ifpb.psif.files.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.files.application.FileContent;
import br.edu.ifpb.psif.files.application.FileService;
import br.edu.ifpb.psif.files.application.FileUpload;
import br.edu.ifpb.psif.files.domain.FileOwner;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;

/**
 * Envio, listagem, download e remoção de arquivos de um registro dono.
 */
@RestController
@RequestMapping("/files")
@Tag(name = "Arquivos", description = "Foto e anexos vinculados a um registro dono")
public class FileController {

    private static final String NOSNIFF = "nosniff";

    private static final String UNREADABLE_UPLOAD = "Não foi possível ler o arquivo enviado. Tente novamente.";

    private final FileService files;

    /**
     * Cria o controlador de arquivos.
     *
     * @param files casos de uso de arquivos
     */
    public FileController(FileService files) {
        this.files = files;
    }

    /**
     * Lista os arquivos de um registro dono.
     *
     * @param authentication sessão autenticada
     * @param ownerType tipo do dono
     * @param ownerId id do registro dono
     * @return os arquivos, do mais recente para o mais antigo
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(operationId = "listFiles", summary = "Listar os arquivos de um registro")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Arquivos do registro",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        array = @ArraySchema(schema = @Schema(implementation = FileResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Sessão ausente ou inválida", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Registro inexistente ou fora da visibilidade", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<FileResponse> list(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @RequestParam String ownerType,
            @RequestParam UUID ownerId) {
        return files.list(authentication.user(), new FileOwner(ownerType, ownerId)).stream()
                .map(FileResponse::from)
                .toList();
    }

    /**
     * Envia um arquivo para um registro dono.
     *
     * @param authentication sessão autenticada
     * @param ownerType tipo do dono
     * @param ownerId id do registro dono
     * @param file arquivo enviado
     * @return os dados do arquivo gravado
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "uploadFile", summary = "Enviar um arquivo para um registro")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Arquivo gravado",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = FileResponse.class))),
        @ApiResponse(responseCode = "401", description = "Sessão ausente ou inválida", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Usuário vê, mas não gerencia o registro", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Registro inexistente ou fora da visibilidade", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "413", description = "Envio acima do limite do servidor", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422", description = "Arquivo fora do formato, do tamanho ou da quantidade",
                content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                        schema = @Schema(implementation = ProblemDetail.class)))
    })
    public FileResponse upload(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @RequestParam String ownerType,
            @RequestParam UUID ownerId,
            @RequestPart("file") MultipartFile file) {
        return FileResponse.from(files.upload(
                authentication.user(),
                new FileOwner(ownerType, ownerId),
                new FileUpload(file.getOriginalFilename(), bytes(file))));
    }

    /**
     * Entrega o conteúdo de um arquivo.
     *
     * @param authentication sessão autenticada
     * @param id id do arquivo
     * @return o conteúdo com o tipo e o nome originais
     */
    @GetMapping("/{id}/content")
    @Operation(operationId = "getFileContent", summary = "Baixar o conteúdo de um arquivo")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conteúdo do arquivo", content = {
            @Content(mediaType = "application/pdf", schema = @Schema(type = "string", format = "binary")),
            @Content(mediaType = "image/jpeg", schema = @Schema(type = "string", format = "binary")),
            @Content(mediaType = "image/png", schema = @Schema(type = "string", format = "binary"))
        }),
        @ApiResponse(responseCode = "401", description = "Sessão ausente ou inválida", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Arquivo inexistente ou fora da visibilidade", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<InputStreamResource> content(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        FileContent content = files.open(authentication.user(), id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(content.contentType()))
                .contentLength(content.sizeBytes())
                .cacheControl(CacheControl.noStore().cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(content.name(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .header("X-Content-Type-Options", NOSNIFF)
                .body(new InputStreamResource(content.stream()));
    }

    /**
     * Remove um arquivo.
     *
     * @param authentication sessão autenticada
     * @param id id do arquivo
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(operationId = "deleteFile", summary = "Remover um arquivo")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Arquivo removido"),
        @ApiResponse(responseCode = "401", description = "Sessão ausente ou inválida", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Usuário vê, mas não gerencia o registro", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Arquivo inexistente ou fora da visibilidade", content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void delete(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        files.delete(authentication.user(), id);
    }

    private static byte[] bytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new BusinessRuleException(UNREADABLE_UPLOAD);
        }
    }
}
