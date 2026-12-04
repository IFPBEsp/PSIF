package br.edu.ifpb.psif.shared.error;

import java.io.IOException;
import java.net.URI;

import tools.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

/**
 * Escreve respostas {@link ProblemDetail} diretamente na resposta HTTP, para uso em filtros e
 * manipuladores do Spring Security, antes do tratamento do Spring MVC.
 */
@Component
public class ProblemResponseWriter {

    /**
     * Tipo de mídia das respostas de erro.
     */
    public static final String PROBLEM_JSON = "application/problem+json";

    private final ObjectMapper objectMapper;

    /**
     * Cria o escritor de problemas.
     *
     * @param objectMapper serializador JSON
     */
    public ProblemResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Escreve um problema com título e detalhe definidos pelo status.
     *
     * @param request requisição atual
     * @param response resposta HTTP
     * @param status status HTTP
     * @throws IOException quando a resposta não pode ser escrita
     */
    public void write(HttpServletRequest request, HttpServletResponse response, HttpStatusCode status)
            throws IOException {
        write(request, response, status, ProblemDetailFactory.TYPE, null, null);
    }

    /**
     * Escreve um problema com tipo, título e detalhe informados.
     *
     * @param request requisição atual
     * @param response resposta HTTP
     * @param status status HTTP
     * @param type URI semântica do problema
     * @param title título, ou nulo para usar o padrão do status
     * @param detail detalhe, ou nulo para usar o padrão do status
     * @throws IOException quando a resposta não pode ser escrita
     */
    public void write(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatusCode status,
            URI type,
            String title,
            String detail) throws IOException {

        ProblemDetail problem = ProblemDetailFactory.create(
                status,
                title == null ? ProblemDetailFactory.titleFor(status) : title,
                detail == null ? ProblemDetailFactory.detailFor(status) : detail,
                request.getRequestURI());
        problem.setType(type);

        response.setStatus(status.value());
        response.setContentType(PROBLEM_JSON);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), problem);
    }

    /**
     * Escreve um problema de não autenticado.
     *
     * @param request requisição atual
     * @param response resposta HTTP
     * @throws IOException quando a resposta não pode ser escrita
     */
    public void writeUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        write(request, response, HttpStatus.UNAUTHORIZED);
    }
}
