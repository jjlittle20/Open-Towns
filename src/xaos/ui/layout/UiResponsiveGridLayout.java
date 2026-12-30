package xaos.ui.layout;

import java.util.Objects;

import xaos.ui.core.UiContainer;
import xaos.ui.core.UiElement;

/**
 * Responsive row-major grid using configurable
 * cell dimensions and spacing.
 *
 * The number of columns is determined by the
 * available width.
 *
 * Suitable for inventories, material displays
 * and other scrollable grids.
 */
public final class UiResponsiveGridLayout implements UiLayout {

    private final int cellWidth;
    private final int cellHeight;

    private final int horizontalSpacing;
    private final int verticalSpacing;

    public UiResponsiveGridLayout(
            int cellWidth,
            int cellHeight,
            int horizontalSpacing,
            int verticalSpacing) {

        if (cellWidth < 1 || cellHeight < 1) {
            throw new IllegalArgumentException(
                    "Cell dimensions must be positive");
        }

        if (horizontalSpacing < 0 || verticalSpacing < 0) {
            throw new IllegalArgumentException(
                    "Grid spacing cannot be negative");
        }

        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;

        this.horizontalSpacing = horizontalSpacing;
        this.verticalSpacing = verticalSpacing;
    }

    public int cellWidth() {
        return cellWidth;
    }

    public int cellHeight() {
        return cellHeight;
    }

    public int horizontalSpacing() {
        return horizontalSpacing;
    }

    public int verticalSpacing() {
        return verticalSpacing;
    }

    public int columnsForWidth(int availableWidth) {

        long width = Math.max(0, availableWidth);

        return (int) Math.max(
                1,
                (width + horizontalSpacing)
                        / ((long) cellWidth + horizontalSpacing));
    }

    @Override
    public UiSize measure(
            UiContainer container,
            UiSize available) {

        Objects.requireNonNull(container, "container");
        Objects.requireNonNull(available, "available");

        UiInsets padding = container.padding();

        int innerWidth = Math.max(
                0,
                available.width() - padding.horizontal());

        int columns = columnsForWidth(innerWidth);

        int count = 0;

        for (UiElement child : container.children()) {

            if (child.visible()) {
                count++;
            }
        }

        int usedColumns = Math.min(columns, count);

        int rows = count == 0
                ? 0
                : 1 + (count - 1) / columns;

        int width = usedColumns == 0
                ? 0
                : usedColumns * Math.min(cellWidth, innerWidth)
                        + (usedColumns - 1) * horizontalSpacing;

        int height = rows == 0
                ? 0
                : rows * cellHeight
                        + (rows - 1) * verticalSpacing;

        return new UiSize(
                Math.max(
                        container.minimumSize().width(),
                        Math.max(
                                container.preferredSize().width(),
                                width + padding.horizontal())),

                Math.max(
                        container.minimumSize().height(),
                        Math.max(
                                container.preferredSize().height(),
                                height + padding.vertical())));
    }

    @Override
    public void layout(
            UiContainer container,
            UiRect bounds) {

        Objects.requireNonNull(container, "container");
        Objects.requireNonNull(bounds, "bounds");

        UiInsets padding = container.padding();

        int innerWidth = Math.max(
                0,
                bounds.width() - padding.horizontal());

        int columns = columnsForWidth(innerWidth);

        int actualCellWidth = Math.min(
                cellWidth,
                innerWidth);

        int index = 0;

        for (UiElement child : container.children()) {

            if (!child.visible()) {

                child.layout(new UiRect(
                        bounds.x(),
                        bounds.y(),
                        0,
                        0));

                continue;
            }

            int column = index % columns;
            int row = index / columns;

            int x = bounds.x()
                    + padding.left()
                    + column * (cellWidth + horizontalSpacing);

            int y = bounds.y()
                    + padding.top()
                    + row * (cellHeight + verticalSpacing);

            child.layout(new UiRect(
                    x,
                    y,
                    actualCellWidth,
                    cellHeight));

            index++;
        }
    }
}