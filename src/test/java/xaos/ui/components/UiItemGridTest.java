package xaos.ui.components;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import xaos.ui.layout.UiRect;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiSprite;
import xaos.ui.rendering.UiTextMetrics;

class UiItemGridTest {

    private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

    private static final UiSprite ICON = new UiSprite(
            "items",
            new UiRect(0, 0, 32, 32));

    private static UiItemGrid grid() {

        return new UiItemGrid(
                80, 40, 4, 6);
    }

    private static UiItemCell cell(
            String id,
            int quantity) {

        return new UiItemCell(
                id,
                id,
                ICON,
                quantity,
                FONT);
    }

    @Test
    void startsEmpty() {

        UiItemGrid grid = grid();

        assertTrue(grid.items().isEmpty());
    }

    @Test
    void supportsAddingItems() {

        UiItemGrid grid = grid();

        UiItemCell wood = cell("wood", 10);
        UiItemCell stone = cell("stone", 20);

        grid.addItem(wood);
        grid.addItem(stone);

        assertEquals(2, grid.items().size());

        assertSame(wood, grid.items().get(0));
        assertSame(stone, grid.items().get(1));
    }

    @Test
    void retrievesItemsById() {

        UiItemGrid grid = grid();

        UiItemCell wood = cell("wood", 10);

        grid.addItem(wood);

        assertSame(
                wood,
                grid.item("wood").orElseThrow());

        assertTrue(grid.item("unknown").isEmpty());
    }

    @Test
    void rejectsDuplicateItemIds() {

        UiItemGrid grid = grid();

        grid.addItem(cell("wood", 10));

        assertThrows(
                IllegalArgumentException.class,
                () -> grid.addItem(cell("wood", 20)));

        assertEquals(1, grid.items().size());
    }

    @Test
    void updatesQuantityWithoutReplacingCell() {

        UiItemGrid grid = grid();

        UiItemCell wood = cell("wood", 10);

        grid.addItem(wood);

        assertTrue(grid.updateQuantity("wood", 100));

        assertSame(
                wood,
                grid.item("wood").orElseThrow());

        assertEquals(100, wood.quantity());
        assertEquals("100", wood.text());
    }

    @Test
    void updatingUnknownItemReturnsFalse() {

        UiItemGrid grid = grid();

        assertFalse(
                grid.updateQuantity("unknown", 100));
    }

    @Test
    void supportsRemovingItems() {

        UiItemGrid grid = grid();

        grid.addItem(cell("wood", 10));
        grid.addItem(cell("stone", 20));

        assertTrue(grid.removeItem("wood"));

        assertEquals(1, grid.items().size());

        assertEquals(
                "stone",
                grid.items().get(0).itemId());

        assertFalse(grid.removeItem("wood"));
    }

    @Test
    void supportsClearingItems() {

        UiItemGrid grid = grid();

        UiItemCell wood = cell("wood", 10);

        grid.addItem(wood);
        grid.addItem(cell("stone", 20));

        grid.clearItems();

        assertTrue(grid.items().isEmpty());
        assertTrue(grid.children().isEmpty());

        assertNull(wood.parent());
    }

    @Test
    void supportsModdedItemIds() {

        UiItemGrid grid = grid();

        grid.addItem(
                cell("examplemod:mithril", 15));

        assertEquals(
                15,
                grid.item("examplemod:mithril")
                        .orElseThrow()
                        .quantity());
    }

    @Test
    void laysOutItemCellsResponsively() {

        UiItemGrid grid = grid();

        grid.addItem(cell("wood", 10));
        grid.addItem(cell("stone", 20));
        grid.addItem(cell("iron", 30));

        grid.layout(new UiRect(0, 0, 164, 100));

        assertEquals(
                new UiRect(0, 46, 80, 40),
                grid.item("iron")
                        .orElseThrow()
                        .bounds());
    }

    @Test
    void integratesWithScrollableContainer() {

        UiScrollContainer scroll = new UiScrollContainer();

        UiItemGrid grid = grid();

        for (int i = 0; i < 20; i++) {

            grid.addItem(
                    cell("item" + i, i));
        }

        scroll.content().add(grid);

        scroll.layout(new UiRect(
                0, 0, 180, 100));

        assertTrue(scroll.maxScrollY() > 0);

        assertTrue(scroll.scrollTo(50));

        scroll.layout(new UiRect(
                0, 0, 180, 100));

        assertEquals(50, scroll.scrollY());
        assertEquals(20, grid.items().size());
    }
}