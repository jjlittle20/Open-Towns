package xaos.ui.components;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import xaos.ui.core.UiContainer;
import xaos.ui.layout.UiResponsiveGridLayout;
import xaos.ui.layout.UiSizePolicy;

/**
 * Reusable responsive container for item cells.
 *
 * Does not depend on gameplay classes.
 */
public final class UiItemGrid extends UiContainer {

    public UiItemGrid(
            int cellWidth,
            int cellHeight,
            int horizontalSpacing,
            int verticalSpacing) {

        setLayoutStrategy(new UiResponsiveGridLayout(
                cellWidth,
                cellHeight,
                horizontalSpacing,
                verticalSpacing));

        setHorizontalSizePolicy(UiSizePolicy.FILL);
    }

    public void addItem(UiItemCell cell) {

        Objects.requireNonNull(cell, "cell");

        if (item(cell.itemId()).isPresent()) {

            throw new IllegalArgumentException(
                    "Duplicate item ID: " + cell.itemId());
        }

        add(cell);
    }

    public List<UiItemCell> items() {

        return children().stream()
                .filter(UiItemCell.class::isInstance)
                .map(UiItemCell.class::cast)
                .toList();
    }

    public Optional<UiItemCell> item(String itemId) {

        Objects.requireNonNull(itemId, "itemId");

        return items().stream()
                .filter(cell -> cell.itemId().equals(itemId))
                .findFirst();
    }

    public boolean removeItem(String itemId) {

        return item(itemId)
                .map(this::remove)
                .orElse(false);
    }

    public boolean updateQuantity(
            String itemId,
            int quantity) {

        Optional<UiItemCell> cell = item(itemId);

        if (cell.isEmpty()) {
            return false;
        }

        cell.get().setQuantity(quantity);

        return true;
    }

    public void clearItems() {
        clear();
    }
}