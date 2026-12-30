package xaos.ui.components;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import xaos.ui.layout.UiRect;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiSprite;
import xaos.ui.rendering.UiTextMetrics;

class UiItemCellAppearanceTest {

    private static final UiTextMetrics FONT = text -> new UiSize(
            text.length() * 7, 16);

    private static final UiSprite ICON = new UiSprite(
            "items",
            new UiRect(0, 0, 32, 32));

    private UiItemCell createCell() {

        return new UiItemCell(
                "stone",
                "Stone",
                ICON,
                114,
                FONT);
    }

    @Test
    void defaultsToStandardAppearance() {

        var cell = createCell();

        assertEquals(
                UiItemCellAppearance.STANDARD,
                cell.itemAppearance());
    }

    @Test
    void supportsOverlayAppearance() {

        var cell = createCell();

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        assertEquals(
                UiItemCellAppearance.OVERLAY,
                cell.itemAppearance());
    }

    @Test
    void overlayDisplaysQuantityOnly() {

        var cell = createCell();

        cell.setNameVisible(true);

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        assertEquals("114", cell.text());
    }

    @Test
    void overlayPreservesTooltip() {

        var cell = createCell();

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        assertEquals(
                "Stone\n114",
                cell.tooltip());
    }

    @Test
    void overlayUpdatesQuantity() {

        var cell = createCell();

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        cell.setQuantity(263);

        assertEquals("263", cell.text());

        assertEquals(
                "Stone\n263",
                cell.tooltip());
    }

    @Test
    void overlayUpdatesItemNameInTooltip() {

        var cell = createCell();

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        cell.setItemName("Granite");

        assertEquals("114", cell.text());

        assertEquals(
                "Granite\n114",
                cell.tooltip());
    }

    @Test
    void restoresNameWhenReturningToStandard() {

        var cell = createCell();

        cell.setNameVisible(true);

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        cell.setItemAppearance(
                UiItemCellAppearance.STANDARD);

        assertEquals(
                "Stone (114)",
                cell.text());
    }

    @Test
    void preservesItemIdentityAndIcon() {

        var cell = createCell();

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        assertEquals("stone", cell.itemId());

        assertEquals("Stone", cell.itemName());

        assertEquals(114, cell.quantity());

        assertSame(ICON, cell.icon());
    }

    @Test
    void preservesInteractionBehaviour() {

        var cell = createCell();

        int[] activations = { 0 };

        cell.setAction(() -> activations[0]++);

        cell.setItemAppearance(
                UiItemCellAppearance.OVERLAY);

        cell.activate();

        assertEquals(1, activations[0]);

        assertTrue(cell.interactive());
    }

    @Test
    void rejectsNullAppearance() {

        var cell = createCell();

        assertThrows(
                NullPointerException.class,
                () -> cell.setItemAppearance(null));
    }
}