package xaos.ui.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import xaos.ui.integration.UiLegacyMaterialsReader.CategoryDefinition;

class UiLegacyMaterialsReaderTest {

    private static CategoryDefinition materials() {

        return new CategoryDefinition(
                "mats",
                "Materials",
                "icon_mats_mats",
                List.of("wood", "stone"));
    }

    private static CategoryDefinition food() {

        return new CategoryDefinition(
                "food",
                "Food",
                "icon_mats_food",
                List.of("bread"));
    }

    private static UiLegacyMaterialsReader reader(
            List<CategoryDefinition> categories,
            Map<String, Integer> quantities) {

        Map<String, String> names = Map.of(
                "wood", "Wood",
                "stone", "Stone",
                "bread", "Bread",
                "examplemod:mithril", "Mithril");

        return new UiLegacyMaterialsReader(
                () -> categories,
                id -> names.getOrDefault(id, id),
                id -> quantities.getOrDefault(id, 0));
    }

    @Test
    void readsCategoryMetadata() {

        var reader = reader(
                List.of(materials()),
                Map.of());

        var category = reader.read().get(0);

        assertEquals("mats", category.id());
        assertEquals("Materials", category.name());

        assertEquals(
                "icon_mats_mats",
                category.iconId());
    }

    @Test
    void readsItemMetadataAndQuantity() {

        var reader = reader(
                List.of(materials()),
                Map.of("wood", 25));

        var entry = reader.read()
                .get(0)
                .entries()
                .get(0);

        assertEquals("wood", entry.itemId());
        assertEquals("Wood", entry.name());
        assertEquals("wood", entry.iconId());
        assertEquals(25, entry.quantity());
    }

    @Test
    void preservesCategoryOrdering() {

        var reader = reader(
                List.of(food(), materials()),
                Map.of());

        var categories = reader.read();

        assertEquals("food", categories.get(0).id());
        assertEquals("mats", categories.get(1).id());
    }

    @Test
    void preservesItemOrdering() {

        var reader = reader(
                List.of(materials()),
                Map.of());

        var entries = reader.read().get(0).entries();

        assertEquals("wood", entries.get(0).itemId());
        assertEquals("stone", entries.get(1).itemId());
    }

    @Test
    void includesItemsWithZeroQuantity() {

        var reader = reader(
                List.of(materials()),
                Map.of());

        var entries = reader.read().get(0).entries();

        assertEquals(2, entries.size());
        assertEquals(0, entries.get(0).quantity());
        assertEquals(0, entries.get(1).quantity());
    }

    @Test
    void readsFreshQuantitiesOnEveryRefresh() {

        Map<String, Integer> quantities = new HashMap<>();

        quantities.put("wood", 10);

        var reader = reader(
                List.of(materials()),
                quantities);

        UiMaterialsModel model = new UiMaterialsModel();

        reader.refresh(model);

        assertEquals(
                10,
                model.visibleEntries().get(0).quantity());

        quantities.put("wood", 50);

        reader.refresh(model);

        assertEquals(
                50,
                model.visibleEntries().get(0).quantity());
    }

    @Test
    void refreshPreservesSelectedCategory() {

        var reader = reader(
                List.of(materials(), food()),
                Map.of("bread", 15));

        UiMaterialsModel model = new UiMaterialsModel();

        reader.refresh(model);

        model.selectCategory("food");

        reader.refresh(model);

        assertEquals(
                "food",
                model.selectedCategoryId().orElseThrow());

        assertEquals(
                15,
                model.visibleEntries().get(0).quantity());
    }

    @Test
    void supportsModdedCategoriesAndItems() {

        var modCategory = new CategoryDefinition(
                "examplemod:metals",
                "Rare Metals",
                "examplemod:metals_icon",
                List.of("examplemod:mithril"));

        var reader = reader(
                List.of(materials(), modCategory),
                Map.of("examplemod:mithril", 7));

        var category = reader.read().get(1);

        assertEquals(
                "examplemod:metals",
                category.id());

        assertEquals(
                "examplemod:metals_icon",
                category.iconId());

        var entry = category.entries().get(0);

        assertEquals("Mithril", entry.name());
        assertEquals(7, entry.quantity());
    }

    @Test
    void reflectsCategoryChangesOnRefresh() {

        var categories = new ArrayList<CategoryDefinition>();

        categories.add(materials());
        categories.add(food());

        var reader = reader(categories, Map.of());

        UiMaterialsModel model = new UiMaterialsModel();

        reader.refresh(model);

        model.selectCategory("food");

        categories.remove(1);

        reader.refresh(model);

        assertEquals(1, model.categories().size());

        assertEquals(
                "mats",
                model.selectedCategoryId().orElseThrow());
    }

    @Test
    void supportsEmptyCategorySource() {

        var reader = reader(
                List.of(),
                Map.of());

        UiMaterialsModel model = new UiMaterialsModel();

        reader.refresh(model);

        assertTrue(model.categories().isEmpty());
        assertTrue(model.selectedCategory().isEmpty());
    }

    @Test
    void returnsImmutableSnapshots() {

        var reader = reader(
                List.of(materials()),
                Map.of());

        var categories = reader.read();

        assertThrows(
                UnsupportedOperationException.class,
                categories::clear);

        assertThrows(
                UnsupportedOperationException.class,
                () -> categories.get(0).entries().clear());
    }
}