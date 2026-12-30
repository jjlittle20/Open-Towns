package xaos.ui.integration;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * UI-independent snapshot of material categories
 * and available item quantities.
 *
 * Does not depend on Game, Tile, OpenGL or UIPanel.
 */
public final class UiMaterialsModel {

    public record Entry(
            String itemId,
            String name,
            String iconId,
            int quantity) {

        public Entry {
            Objects.requireNonNull(itemId);
            Objects.requireNonNull(name);
            Objects.requireNonNull(iconId);

            if (quantity < 0) {
                throw new IllegalArgumentException(
                        "Quantity cannot be negative");
            }
        }
    }

    public record Category(
            String id,
            String name,
            String iconId,
            List<Entry> entries) {

        public Category {
            Objects.requireNonNull(id);
            Objects.requireNonNull(name);
            Objects.requireNonNull(iconId);

            entries = List.copyOf(entries);
        }
    }

    private List<Category> categories = List.of();

    private String selectedCategoryId;

    public List<Category> categories() {
        return categories;
    }

    public Optional<String> selectedCategoryId() {
        return Optional.ofNullable(selectedCategoryId);
    }

    public Optional<Category> category(String id) {

        Objects.requireNonNull(id);

        return categories.stream()
                .filter(category -> category.id().equals(id))
                .findFirst();
    }

    public Optional<Category> selectedCategory() {

        if (selectedCategoryId == null) {
            return Optional.empty();
        }

        return category(selectedCategoryId);
    }

    public List<Entry> visibleEntries() {

        return selectedCategory()
                .map(Category::entries)
                .orElse(List.of());
    }

    public boolean selectCategory(String id) {

        Objects.requireNonNull(id);

        if (category(id).isEmpty()) {
            return false;
        }

        selectedCategoryId = id;

        return true;
    }

    public void replace(List<Category> categories) {

        List<Category> snapshot = List.copyOf(categories);

        long uniqueIds = snapshot.stream()
                .map(Category::id)
                .distinct()
                .count();

        if (uniqueIds != snapshot.size()) {
            throw new IllegalArgumentException(
                    "Duplicate material category IDs");
        }

        this.categories = snapshot;

        if (selectedCategoryId != null
                && category(selectedCategoryId).isPresent()) {
            return;
        }

        selectedCategoryId = snapshot.isEmpty()
                ? null
                : snapshot.get(0).id();
    }

    public void clear() {

        categories = List.of();
        selectedCategoryId = null;
    }
}