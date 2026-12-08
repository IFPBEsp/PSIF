package br.edu.ifpb.psif.shared.audit;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

/**
 * Referência somente leitura a um usuário autor de criação ou edição.
 */
@Entity
@Immutable
@Table(name = "users")
public class ActorReference {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, updatable = false)
    private String name;

    protected ActorReference() {
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
