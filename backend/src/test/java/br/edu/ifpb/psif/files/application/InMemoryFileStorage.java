package br.edu.ifpb.psif.files.application;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import br.edu.ifpb.psif.shared.error.ExternalIntegrationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;

/**
 * Storage em memoria para testes, com falhas simuladas por chave.
 */
class InMemoryFileStorage implements FileStorage {

    private final Map<String, byte[]> objects = new ConcurrentHashMap<>();
    private final Set<String> failingDeletes = new HashSet<>();
    private boolean failingPuts;

    @Override
    public void put(String key, byte[] content, String contentType) {
        if (failingPuts) {
            throw new ExternalIntegrationException("Storage fora do ar.", new IllegalStateException());
        }
        objects.put(key, content.clone());
    }

    @Override
    public InputStream open(String key) {
        byte[] content = objects.get(key);
        if (content == null) {
            throw new ResourceNotFoundException("Arquivo não encontrado.");
        }
        return new ByteArrayInputStream(content);
    }

    @Override
    public void delete(String key) {
        if (failingDeletes.contains(key)) {
            throw new ExternalIntegrationException("Storage fora do ar.", new IllegalStateException());
        }
        objects.remove(key);
    }

    Set<String> keys() {
        return Set.copyOf(objects.keySet());
    }

    void failPuts() {
        failingPuts = true;
    }

    void failDeleteOf(String key) {
        failingDeletes.add(key);
    }
}
