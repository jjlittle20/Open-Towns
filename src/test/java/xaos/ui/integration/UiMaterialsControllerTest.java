package xaos.ui.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import xaos.panels.menus.MenuDefinition;
import xaos.panels.menus.MenuTabsDefinition;

import xaos.ui.core.UiSystem;
import xaos.ui.layout.UiRect;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiSprite;
import xaos.ui.rendering.UiTextMetrics;

class UiMaterialsControllerTest {

    private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

    private static final UiSprite ICON = new UiSprite(
            "items",
            new UiRect(0, 0, 32, 32));

    private static final long SECOND = 1_000_000_000L;

    private static MenuDefinition definition() {

        MenuDefinition definition = new MenuDefinition(
                UiMaterialsWindowPreview.ROOT_MENU,
                null,
                "Materials");

        definition.addTabs(
                new MenuTabsDefinition(
                        UiMaterialsWindowPreview.TABS_ID,
                        MenuTabsDefinition.Placement.TOP,
                        List.of()));

        return definition;
    }

    private static final class Fixture {

        final AtomicLong clock = new AtomicLong();

        final AtomicInteger reads = new AtomicInteger();

        final AtomicInteger quantity = new AtomicInteger(25);

        final UiMaterialsController controller;

        Fixture() {

            UiLegacyMaterialsReader reader = new UiLegacyMaterialsReader(

                    () -> List.of(
                            new UiLegacyMaterialsReader.CategoryDefinition(
                                    "wood",
                                    "Wood",
                                    "wood_icon",
                                    List.of("log"))),

                    id -> "Log",

                    id -> {

                        reads.incrementAndGet();

                        return quantity.get();
                    });

            controller = new UiMaterialsController(
                    new UiSystem(),
                    FONT,
                    definition(),
                    id -> ICON,
                    ICON,
                    key -> key,
                    reader,
                    clock::get);
        }

        void advance(long nanos) {

            clock.addAndGet(nanos);
        }

        int displayedQuantity() {

            return controller.preview()
                    .grid("wood")
                    .item("log")
                    .orElseThrow()
                    .quantity();
        }
    }

    @Test
    void startsClosedWithoutReadingMaterials() {

        Fixture fixture = new Fixture();

        assertFalse(fixture.controller.isOpen());

        assertEquals(0, fixture.reads.get());
    }

    @Test
    void openingReadsCurrentMaterials() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        assertTrue(fixture.controller.isOpen());

        assertEquals(1, fixture.reads.get());

        assertEquals(25, fixture.displayedQuantity());
    }

    @Test
    void closedWindowDoesNotReadMaterials() {

        Fixture fixture = new Fixture();

        fixture.advance(10 * SECOND);

        fixture.controller.refreshIfOpen();

        assertEquals(0, fixture.reads.get());
    }

    @Test
    void refreshIsThrottledWhileOpen() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        for (int i = 0; i < 100; i++) {

            fixture.controller.refreshIfOpen();
        }

        assertEquals(1, fixture.reads.get());
    }

    @Test
    void doesNotRefreshBeforeIntervalExpires() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.advance(SECOND - 1);

        fixture.controller.refreshIfOpen();

        assertEquals(1, fixture.reads.get());
    }

    @Test
    void refreshesWhenIntervalExpires() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.advance(SECOND);

        fixture.controller.refreshIfOpen();

        assertEquals(2, fixture.reads.get());
    }

    @Test
    void refreshUpdatesDisplayedQuantities() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.quantity.set(100);

        fixture.advance(SECOND);

        fixture.controller.refreshIfOpen();

        assertEquals(100, fixture.displayedQuantity());
    }

    @Test
    void refreshPreservesExistingItemCells() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        var original = fixture.controller.preview()
                .grid("wood")
                .item("log")
                .orElseThrow();

        fixture.quantity.set(100);

        fixture.advance(SECOND);

        fixture.controller.refreshIfOpen();

        var updated = fixture.controller.preview()
                .grid("wood")
                .item("log")
                .orElseThrow();

        assertSame(original, updated);

        assertEquals(100, updated.quantity());
    }

    @Test
    void doesNotPerformCatchUpReadsAfterLongDelay() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.advance(30 * SECOND);

        fixture.controller.refreshIfOpen();
        fixture.controller.refreshIfOpen();

        assertEquals(2, fixture.reads.get());
    }

    @Test
    void closingStopsPeriodicRefreshes() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.controller.close();

        fixture.advance(10 * SECOND);

        fixture.controller.refreshIfOpen();

        assertFalse(fixture.controller.isOpen());

        assertEquals(1, fixture.reads.get());
    }

    @Test
    void reopeningImmediatelyRefreshesQuantities() {

        Fixture fixture = new Fixture();

        fixture.controller.open();
        fixture.controller.close();

        fixture.quantity.set(75);

        fixture.controller.open();

        assertEquals(2, fixture.reads.get());

        assertEquals(75, fixture.displayedQuantity());
    }

    @Test
    void supportsTogglingWindow() {

        Fixture fixture = new Fixture();

        fixture.controller.toggle();

        assertTrue(fixture.controller.isOpen());

        fixture.controller.toggle();

        assertFalse(fixture.controller.isOpen());
    }

    @Test
    void closeButtonStopsPeriodicRefreshes() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.controller.preview()
                .window()
                .closeButton()
                .orElseThrow()
                .activate();

        fixture.advance(SECOND);

        fixture.controller.refreshIfOpen();

        assertFalse(fixture.controller.isOpen());

        assertEquals(1, fixture.reads.get());
    }

    @Test
    void leavingGameplayClearsPreviousWorldData() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.controller.leaveGameplay();

        assertFalse(fixture.controller.isOpen());

        assertTrue(
                fixture.controller.preview()
                        .model()
                        .categories()
                        .isEmpty());

        assertEquals(
                0,
                fixture.controller.preview()
                        .tabs()
                        .tabCount());
    }

    @Test
    void supportsOpeningAfterLeavingGameplay() {

        Fixture fixture = new Fixture();

        fixture.controller.open();

        fixture.controller.leaveGameplay();

        fixture.quantity.set(200);

        fixture.controller.open();

        assertTrue(fixture.controller.isOpen());

        assertEquals(200, fixture.displayedQuantity());
    }
}