package br.edu.ifpb.psif.files.application;

import br.edu.ifpb.psif.files.domain.FileOwner;

/**
 * Serializa as alterações de arquivos de um mesmo registro dono dentro da transação atual.
 */
public interface FileOwnerLock {

    /**
     * Trava o dono até o fim da transação atual.
     *
     * @param owner registro dono
     */
    void lock(FileOwner owner);
}
