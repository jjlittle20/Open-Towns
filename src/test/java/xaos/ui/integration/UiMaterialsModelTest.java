package xaos.ui.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import xaos.ui.integration.UiMaterialsModel.Category;
import xaos.ui.integration.UiMaterialsModel.Entry;

class UiMaterialsModelTest {

    private static Entry wood(int quantity) {

        return new Entry(
                "wood",
                "Wood",
                "wood",
                quantity);
    }

    private static Category materials(int quantity) {

        return new Category(
                "mats",
                "Materials",
                "icon_mats_mats",
                List.of(wood(quantity)));
    }

    private static Category food() {

        return new Category(
                "food",
                "Food",
                "icon_mats_food",
                List.of());
    }

    @Test
    void startsEmpty() {

        UiMaterialsModel model = new UiMaterialsModel();

        assertTrue(model.categories().isEmpty());
        assertTrue(model.selectedCategory().isEmpty());
        assertTrue(model.visibleEntries().isEmpty());
    }

    @Test
    void selectsFirstCategoryAutomatically() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10), food()));

        assertEquals(
                "mats",
                model.selectedCategoryId().orElseThrow());

        assertEquals(
                10,
                model.visibleEntries().get(0).quantity());
    }

    @Test
    void supportsCategorySelection() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10), food()));

        assertTrue(model.selectCategory("food"));

        assertEquals(
                "food",
                model.selectedCategoryId().orElseThrow());

        assertTrue(model.visibleEntries().isEmpty());
    }

    @Test
    void rejectsUnknownCategoryWithoutChangingSelection() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10), food()));

        assertFalse(model.selectCategory("unknown"));

        assertEquals(
                "mats",
                model.selectedCategoryId().orElseThrow());
    }

    @Test
    void refreshUpdatesQuantities() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10)));

        model.replace(List.of(materials(25)));

        assertEquals(
                25,
                model.visibleEntries().get(0).quantity());
    }

    @Test
    void refreshPreservesSelectedCategory() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10), food()));

        model.selectCategory("food");

        model.replace(List.of(materials(25), food()));

        assertEquals(
                "food",
                model.selectedCategoryId().orElseThrow());
    }

    @Test
    void supportsModdedCategories() {

        UiMaterialsModel model = new UiMaterialsModel();

        Category modCategory = new Category(
                "examplemod:metals",
                "Rare Metals",
                "examplemod:metals_icon",
                List.of(new Entry(
                        "examplemod:mithril",
                        "Mithril",
                        "examplemod:mithril_icon",
                        15)));

        model.replace(List.of(
                materials(10),
                food(),
                modCategory));

        assertTrue(
                model.selectCategory("examplemod:metals"));

        assertEquals(
                "Mithril",
                model.visibleEntries().get(0).name());

        assertEquals(
                15,
                model.visibleEntries().get(0).quantity());
    }

    @Test
    void fallsBackWhenSelectedCategoryIsRemoved() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10), food()));

        model.selectCategory("food");

        model.replace(List.of(materials(10)));

        assertEquals(
                "mats",
                model.selectedCategoryId().orElseThrow());
    }

    @Test
    void snapshotsAreImmutable() {

        UiMaterialsModel model = new UiMaterialsModel();

        var entries = new ArrayList<Entry>();

        entries.add(wood(10));

        Category category = new Category(
                "mats",
                "Materials",
                "icon_mats_mats",
                entries);

        var categories = new ArrayList<Category>();

        categories.add(category);

        model.replace(categories);

        entries.clear();
        categories.clear();

        assertEquals(1, model.categories().size());
        assertEquals(1, model.visibleEntries().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> model.categories().clear());

        assertThrows(
                UnsupportedOperationException.class,
                () -> model.visibleEntries().clear());
    }

    @Test
    void rejectsDuplicateCategoryIds() {

        UiMaterialsModel model = new UiMaterialsModel();

        assertThrows(
                IllegalArgumentException.class,
                () -> model.replace(List.of(
                        materials(10),
                        materials(20))));
    }

    @Test
    void supportsZeroQuantity() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(0)));

        assertEquals(
                0,
                model.visibleEntries().get(0).quantity());
    }

    @Test
    void replacingWithEmptySnapshotClearsSelection() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10)));

        model.replace(List.of());

        assertTrue(model.categories().isEmpty());
        assertTrue(model.selectedCategory().isEmpty());
    }

    @Test
    void clearResetsModel() {

        UiMaterialsModel model = new UiMaterialsModel();

        model.replace(List.of(materials(10)));

        model.clear();

        assertTrue(model.categories().isEmpty());
        assertTrue(model.selectedCategory().isEmpty());
        assertTrue(model.visibleEntries().isEmpty());
    }
}