package br.edu.ifpb.psif.staff.application;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.pagination.PageRequestParams;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.status.StatusFilter;
import br.edu.ifpb.psif.staff.infrastructure.StaffRepository;
import br.edu.ifpb.psif.staff.infrastructure.StaffSpecifications;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Casos de uso de leitura da equipe: listar, consultar e sugerir cargos (T23).
 */
@Service
@Transactional(readOnly = true)
public class StaffQueryService {

    static final String STAFF_MEMBER_NOT_FOUND = "Pessoa não encontrada.";

    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of("name", "name");
    private static final Set<Sort.Direction> ALLOWED_SORT_DIRECTIONS = EnumSet.of(Sort.Direction.ASC);
    private static final Sort.Order DEFAULT_ORDER = Sort.Order.asc("name");

    private final StaffRepository staffRepository;

    /**
     * Cria o serviço de leitura da equipe.
     *
     * @param staffRepository acesso às contas da equipe
     */
    public StaffQueryService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    /**
     * Lista a equipe com paginação, busca e filtro de situação; a ordenação é pelo nome de A a Z (RN-11).
     *
     * @param q busca por nome ou e-mail, a partir de 2 caracteres
     * @param status filtro de situação; nulo usa {@code ATIVOS}
     * @param page número da página, a partir de 0
     * @param size itens por página
     * @param sort ordenação; só {@code name,asc} é aceito
     * @return página de pessoas da equipe
     */
    public Page<User> list(String q, String status, Integer page, Integer size, String sort) {
        StatusFilter statusFilter = StatusFilter.from(status);
        Pageable validated = PageRequestParams.of(
                page, size, sort, ALLOWED_SORT_FIELDS, ALLOWED_SORT_DIRECTIONS, DEFAULT_ORDER);
        // A ordenação pelo nome vem da Specification, sem caixa e sem acento (RN-11): a do banco compara
        // bytes e mandaria "Érica" para depois de "Zélia". A página só leva número e tamanho.
        Pageable pageable = PageRequest.of(validated.getPageNumber(), validated.getPageSize());

        Specification<User> spec = StaffSpecifications.isStaffMember().and(StaffSpecifications.orderedByName());
        Specification<User> statusSpec = StaffSpecifications.hasStatus(statusFilter);
        if (statusSpec != null) {
            spec = spec.and(statusSpec);
        }

        Specification<User> filtered = spec;
        Specification<User> finalSpec = SearchTerm.from(q)
                .map(term -> filtered.and(StaffSpecifications.matchesTerm(term)))
                .orElse(filtered);

        return staffRepository.findAll(finalSpec, pageable);
    }

    /**
     * Consulta uma pessoa da equipe pelo identificador.
     *
     * @param id identificador da conta
     * @return a pessoa da equipe
     * @throws ResourceNotFoundException quando o id não existe ou não é do perfil Psicopedagoga
     */
    public User getById(UUID id) {
        return staffRepository.findStaffMember(id)
                .orElseThrow(() -> new ResourceNotFoundException(STAFF_MEMBER_NOT_FOUND));
    }

    /**
     * Lista os cargos já usados pela equipe, para a sugestão do campo Cargo.
     *
     * @return cargos distintos em ordem alfabética
     */
    public List<String> listJobTitles() {
        return staffRepository.findDistinctJobTitles();
    }
}
