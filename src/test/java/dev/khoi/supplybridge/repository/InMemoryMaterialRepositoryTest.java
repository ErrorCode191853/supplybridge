package dev.khoi.supplybridge.repository;

import dev.khoi.supplybridge.Material;
import dev.khoi.supplybridge.UnitOfMeasure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryMaterialRepositoryTest {

    private InMemoryMaterialRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryMaterialRepository();
    }

    private static Material material(String number, String name) {
        return new Material(number, name, null, null, UnitOfMeasure.PIECE);
    }

    // add

    @Test
    void addStoresMaterial() {
        Material bolt = material("MAT-001", "Steel bolt");

        repository.add(bolt);

        assertSame(bolt, repository.findByNumber("MAT-001").orElseThrow());
    }

    @Test
    void addRejectsNullMaterial() {
        assertThrows(IllegalArgumentException.class, () -> repository.add(null));
    }

    // findByNumber

    @Test
    void findByNumberReturnsEmptyWhenMissing() {
        assertEquals(Optional.empty(), repository.findByNumber("MAT-404"));
    }

    @Test
    void findByNumberReturnsEmptyForNull() {
        assertEquals(Optional.empty(), repository.findByNumber(null));
    }

    // findAll

    @Test
    void findAllReturnsEmptyListWhenEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void findAllReturnsAllStoredMaterials() {
        Material bolt = material("MAT-001", "Steel bolt");
        Material nut = material("MAT-002", "Steel nut");
        repository.add(bolt);
        repository.add(nut);

        List<Material> all = repository.findAll();

        assertEquals(2, all.size());
        assertTrue(all.contains(bolt));
        assertTrue(all.contains(nut));
    }

    @Test
    void findAllReturnsSnapshotUnaffectedByLaterChanges() {
        repository.add(material("MAT-001", "Steel bolt"));
        List<Material> snapshot = repository.findAll();

        repository.add(material("MAT-002", "Steel nut"));

        assertEquals(1, snapshot.size());
    }

    @Test
    void returnedMaterialSharesReferenceWithStoredMaterial() {
        repository.add(material("MAT-001", "Steel Bolt"));

        Material fromFindAll = repository.findAll().get(0);
        fromFindAll.rename("Steel Hex Bolt");

        Material fromFindByNumber = repository.findByNumber("MAT-001").orElseThrow();
        assertEquals("Steel Hex Bolt", fromFindByNumber.getName());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        repository.add(material("MAT-001", "Steel bolt"));
        List<Material> all = repository.findAll();

        assertThrows(UnsupportedOperationException.class, all::clear);

        assertTrue(repository.existsByNumber("MAT-001"));
        assertEquals(1, repository.findAll().size());
    }

    // whitespace normalization

    @Test
    void findByNumberIgnoresSurroundingWhitespace() {
        Material bolt = material("MAT-001", "Steel bolt");
        repository.add(bolt);

        assertSame(bolt, repository.findByNumber("  MAT-001\t").orElseThrow());
    }

    @Test
    void existsByNumberIgnoresSurroundingWhitespace() {
        repository.add(material("MAT-001", "Steel bolt"));

        assertTrue(repository.existsByNumber(" MAT-001 "));
    }

    @Test
    void removeByNumberIgnoresSurroundingWhitespace() {
        repository.add(material("MAT-001", "Steel bolt"));

        assertTrue(repository.removeByNumber("\tMAT-001  "));
        assertFalse(repository.existsByNumber("MAT-001"));
    }

    @Test
    void blankNumberLookupsFindNothing() {
        repository.add(material("MAT-001", "Steel bolt"));

        assertTrue(repository.findByNumber("   ").isEmpty());
        assertFalse(repository.existsByNumber("   "));
        assertFalse(repository.removeByNumber("   "));
    }

    @Test
    void addWithPaddedNumberIsStoredAndDetectedAsDuplicate() {
        repository.add(material("  MAT-001 ", "Steel bolt"));

        assertTrue(repository.existsByNumber("MAT-001"));
        assertThrows(IllegalArgumentException.class, () -> repository.add(material("MAT-001", "Other")));
    }

    // existsByNumber

    @Test
    void existsByNumberReflectsStoredState() {
        repository.add(material("MAT-001", "Steel bolt"));

        assertTrue(repository.existsByNumber("MAT-001"));
        assertFalse(repository.existsByNumber("MAT-404"));
    }

    @Test
    void existsByNumberReturnsFalseForNull() {
        assertFalse(repository.existsByNumber(null));
    }

    // removeByNumber

    @Test
    void removeByNumberRemovesExistingMaterial() {
        repository.add(material("MAT-001", "Steel bolt"));

        assertTrue(repository.removeByNumber("MAT-001"));
        assertFalse(repository.existsByNumber("MAT-001"));
        assertTrue(repository.findByNumber("MAT-001").isEmpty());
    }

    @Test
    void removeByNumberReturnsFalseWhenMissing() {
        assertFalse(repository.removeByNumber("MAT-404"));
    }

    @Test
    void removeByNumberReturnsFalseForNull() {
        assertFalse(repository.removeByNumber(null));
    }

    @Test
    void numberCanBeReusedAfterRemoval() {
        repository.add(material("MAT-001", "Steel bolt"));
        repository.removeByNumber("MAT-001");

        Material replacement = material("MAT-001", "Brass bolt");
        repository.add(replacement);

        assertSame(replacement, repository.findByNumber("MAT-001").orElseThrow());
    }

    // duplicate rejection

    @Test
    void addDuplicateNumberThrowsAndPreservesOriginal() {
        Material original = material("MAT-001", "Steel bolt");
        Material duplicate = material("MAT-001", "Imposter");
        repository.add(original);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.add(duplicate));

        assertTrue(ex.getMessage().contains("MAT-001"));
        assertSame(original, repository.findByNumber("MAT-001").orElseThrow());
        assertEquals("Steel bolt", repository.findByNumber("MAT-001").orElseThrow().getName());
        assertEquals(1, repository.findAll().size());
    }
}
