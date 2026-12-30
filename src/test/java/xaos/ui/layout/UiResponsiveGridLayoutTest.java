package xaos.ui.layout;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import xaos.ui.core.UiContainer;

class UiResponsiveGridLayoutTest {

    private static UiResponsiveGridLayout layout() {

        return new UiResponsiveGridLayout(
                80, 40, 4, 6);
    }

    private static UiContainer grid(int count) {

        UiContainer container = new UiContainer();

        container.setLayoutStrategy(layout());

        for (int i = 0; i < count; i++) {
            container.add(new UiContainer());
        }

        return container;
    }

    @Test
    void calculatesColumnsFromAvailableWidth() {

        var layout = layout();

        assertEquals(1, layout.columnsForWidth(80));
        assertEquals(1, layout.columnsForWidth(163));
        assertEquals(2, layout.columnsForWidth(164));
        assertEquals(3, layout.columnsForWidth(248));
        assertEquals(4, layout.columnsForWidth(332));
    }

    @Test
    void alwaysProvidesAtLeastOneColumn() {

        var layout = layout();

        assertEquals(1, layout.columnsForWidth(0));
        assertEquals(1, layout.columnsForWidth(20));
    }

    @Test
    void measuresMultipleRows() {

        UiContainer grid = grid(5);

        assertEquals(
                new UiSize(164, 132),
                grid.measure(new UiSize(164, 500)));
    }

    @Test
    void widerGridRequiresFewerRows() {

        UiContainer grid = grid(5);

        assertEquals(
                new UiSize(248, 86),
                grid.measure(new UiSize(248, 500)));
    }

    @Test
    void measuresFullContentHeight() {

        UiContainer grid = grid(5);

        assertEquals(
                132,
                grid.measure(new UiSize(164, 40)).height());
    }

    @Test
    void positionsChildrenInRowMajorOrder() {

        UiContainer grid = grid(3);

        grid.layout(new UiRect(10, 20, 164, 100));

        assertEquals(
                new UiRect(10, 20, 80, 40),
                grid.children().get(0).bounds());

        assertEquals(
                new UiRect(94, 20, 80, 40),
                grid.children().get(1).bounds());

        assertEquals(
                new UiRect(10, 66, 80, 40),
                grid.children().get(2).bounds());
    }

    @Test
    void respectsContainerPadding() {

        UiContainer grid = grid(2);

        grid.setPadding(UiInsets.all(8));

        assertEquals(
                new UiSize(180, 56),
                grid.measure(new UiSize(180, 100)));

        grid.layout(new UiRect(0, 0, 180, 100));

        assertEquals(
                new UiRect(8, 8, 80, 40),
                grid.children().get(0).bounds());

        assertEquals(
                new UiRect(92, 8, 80, 40),
                grid.children().get(1).bounds());
    }

    @Test
    void hiddenChildrenDoNotOccupyGridCells() {

        UiContainer grid = grid(3);

        grid.children().get(1).setVisible(false);

        assertEquals(
                new UiSize(164, 40),
                grid.measure(new UiSize(164, 100)));

        grid.layout(new UiRect(0, 0, 164, 100));

        assertEquals(
                new UiRect(0, 0, 0, 0),
                grid.children().get(1).bounds());

        assertEquals(
                new UiRect(84, 0, 80, 40),
                grid.children().get(2).bounds());
    }

    @Test
    void reflowsChildrenWhenResized() {

        UiContainer grid = grid(3);

        grid.layout(new UiRect(0, 0, 248, 100));

        assertEquals(
                new UiRect(168, 0, 80, 40),
                grid.children().get(2).bounds());

        grid.layout(new UiRect(0, 0, 164, 100));

        assertEquals(
                new UiRect(0, 46, 80, 40),
                grid.children().get(2).bounds());
    }

    @Test
    void supportsEmptyGrid() {

        UiContainer grid = grid(0);

        assertEquals(
                UiSize.ZERO,
                grid.measure(new UiSize(500, 500)));
    }

    @Test
    void supportsNarrowContainers() {

        UiContainer grid = grid(1);

        grid.layout(new UiRect(0, 0, 40, 100));

        assertEquals(
                new UiRect(0, 0, 40, 40),
                grid.children().get(0).bounds());
    }

    @Test
    void rejectsInvalidCellDimensions() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new UiResponsiveGridLayout(
                        0, 40, 4, 6));

        assertThrows(
                IllegalArgumentException.class,
                () -> new UiResponsiveGridLayout(
                        80, 0, 4, 6));
    }

    @Test
    void rejectsNegativeSpacing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new UiResponsiveGridLayout(
                        80, 40, -1, 6));

        assertThrows(
                IllegalArgumentException.class,
                () -> new UiResponsiveGridLayout(
                        80, 40, 4, -1));
    }
}