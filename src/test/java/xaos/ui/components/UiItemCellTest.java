package xaos.ui.components;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import xaos.ui.layout.UiRect;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiSprite;
import xaos.ui.rendering.UiTextMetrics;

class UiItemCellTest {

    private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

    private static final UiSprite ICON = new UiSprite(
            "items",
            new UiRect(0, 0, 32, 32));

    private static UiItemCell cell(int quantity) {

        return new UiItemCell(
                "wood",
                "Wood",
                ICON,
                quantity,
                FONT);
    }

    @Test
    void preservesItemMetadata() {

        UiItemCell cell = cell(25);

        assertEquals("wood", cell.itemId());
        assertEquals("Wood", cell.itemName());
        assertEquals(ICON, cell.icon());
        assertEquals(25, cell.quantity());
    }

    @Test
    void displaysQuantityByDefault() {

        UiItemCell cell = cell(25);

        assertFalse(cell.nameVisible());
        assertEquals("25", cell.text());
        assertFalse(cell.backgroundVisible());
    }

    @Test
    void supportsZeroQuantity() {

        UiItemCell cell = cell(0);

        assertEquals(0, cell.quantity());
        assertEquals("0", cell.text());
    }

    @Test
    void updatesQuantityWithoutReplacingComponent() {

        UiItemCell cell = cell(25);

        cell.setQuantity(150);

        assertEquals(150, cell.quantity());
        assertEquals("150", cell.text());
        assertEquals(ICON, cell.icon());
        assertEquals("wood", cell.itemId());
    }

    @Test
    void optionallyDisplaysItemName() {

        UiItemCell cell = cell(25);

        cell.setNameVisible(true);

        assertTrue(cell.nameVisible());
        assertEquals("Wood (25)", cell.text());

        cell.setNameVisible(false);

        assertEquals("25", cell.text());
    }

    @Test
    void updatesQuantityWhenNameIsVisible() {

        UiItemCell cell = cell(25);

        cell.setNameVisible(true);
        cell.setQuantity(50);

        assertEquals("Wood (50)", cell.text());
    }

    @Test
    void supportsUpdatedItemNames() {

        UiItemCell cell = cell(25);

        cell.setNameVisible(true);
        cell.setItemName("Timber");

        assertEquals("Timber", cell.itemName());
        assertEquals("Timber (25)", cell.text());
        assertEquals("Timber\n25", cell.tooltip());
    }

    @Test
    void providesItemTooltip() {

        UiItemCell cell = cell(25);

        assertEquals("Wood\n25", cell.tooltip());
        assertSame(FONT, cell.tooltipMetrics());
    }

    @Test
    void tooltipUpdatesWithQuantity() {

        UiItemCell cell = cell(25);

        cell.setQuantity(100);

        assertEquals("Wood\n100", cell.tooltip());
    }

    @Test
    void rejectsNegativeInitialQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cell(-1));
    }

    @Test
    void rejectsNegativeQuantityUpdates() {

        UiItemCell cell = cell(25);

        assertThrows(
                IllegalArgumentException.class,
                () -> cell.setQuantity(-1));

        assertEquals(25, cell.quantity());
        assertEquals("25", cell.text());
    }

    @Test
    void supportsConfigurableIconSize() {

        UiItemCell cell = cell(25);

        cell.setIconSize(new UiSize(24, 24));

        assertEquals(
                new UiSize(24, 24),
                cell.iconSize());
    }

    @Test
    void measuresSpriteAndQuantityTogether() {

        UiItemCell cell = cell(25);

        UiSize measured = cell.measure(
                new UiSize(500, 500));

        // Width:
        // 32 sprite + 14 text + 4 spacing + 8 padding
        //
        // Height:
        // 32 sprite + 8 padding

        assertEquals(
                new UiSize(58, 40),
                measured);
    }

    @Test
    void measurementUpdatesWithQuantity() {

        UiItemCell cell = cell(1);

        UiSize before = cell.measure(
                new UiSize(500, 500));

        cell.setQuantity(10000);

        UiSize after = cell.measure(
                new UiSize(500, 500));

        assertTrue(after.width() > before.width());
    }

    @Test
    void readOnlyCellsRemainEnabledForHover() {

        UiItemCell cell = cell(25);

        assertTrue(cell.enabled());
        assertFalse(cell.interactive());
        assertFalse(cell.canReceiveFocus());

        cell.setHovered(true);

        assertTrue(cell.hovered());
    }

    @Test
    void supportsOptionalClickAction() {

        UiItemCell cell = cell(25);

        AtomicInteger clicks = new AtomicInteger();

        cell.setAction(clicks::incrementAndGet);

        assertTrue(cell.interactive());
        assertTrue(cell.canReceiveFocus());

        cell.activate();

        assertEquals(1, clicks.get());
    }

    @Test
    void disabledCellsCannotExecuteActions() {

        UiItemCell cell = cell(25);

        AtomicInteger clicks = new AtomicInteger();

        cell.setAction(clicks::incrementAndGet);
        cell.setEnabled(false);

        cell.activate();

        assertEquals(0, clicks.get());
        assertFalse(cell.canReceiveFocus());
    }

    @Test
    void removingActionMakesCellReadOnly() {

        UiItemCell cell = cell(25);

        AtomicInteger clicks = new AtomicInteger();

        cell.setAction(clicks::incrementAndGet);

        cell.activate();

        cell.setAction(null);

        cell.activate();

        assertEquals(1, clicks.get());
        assertFalse(cell.interactive());
        assertFalse(cell.canReceiveFocus());
    }

    @Test
    void hiddenCellsCannotExecuteActions() {

        UiItemCell cell = cell(25);

        AtomicInteger clicks = new AtomicInteger();

        cell.setAction(clicks::incrementAndGet);
        cell.setVisible(false);

        cell.activate();

        assertEquals(0, clicks.get());
    }
}