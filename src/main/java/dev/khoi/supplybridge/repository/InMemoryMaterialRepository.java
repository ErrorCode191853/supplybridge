package dev.khoi.supplybridge.repository;

import dev.khoi.supplybridge.Material;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMaterialRepository implements MaterialRepository {

    private final Map<String, Material> storage = new ConcurrentHashMap<>();

    @Override
    public void add(Material material) {
        if (material == null) {
            throw new IllegalArgumentException("Material cannot be null");
        }

        String materialNumber = material.getMaterialNumber();
        if (materialNumber == null || materialNumber.isBlank()) {
            throw new IllegalArgumentException("Material number cannot be null or empty");
        }

        // Atomic check-and-insert: putIfAbsent returns the existing value if the key is already present.
        if (storage.putIfAbsent(materialNumber, material) != null) {
            throw new IllegalArgumentException("Material with number " + materialNumber + " already exists");
        }
    }

    @Override
    public Optional<Material> findByNumber(String materialNumber) {

        if (materialNumber == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(materialNumber.strip()));

    }

    @Override
    public List<Material> findAll() {

        return List.copyOf(storage.values());

    }

    @Override
    public boolean existsByNumber(String materialNumber) {

        if (materialNumber == null) {
            return false;
        }
        return storage.containsKey(materialNumber.strip());

    }

    @Override
    public boolean removeByNumber(String materialNumber) {

        if (materialNumber == null) {
            return false;
        }
        return storage.remove(materialNumber.strip()) != null;

    }


}
