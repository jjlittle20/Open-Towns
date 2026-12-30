package xaos.ui.components;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import xaos.ui.core.UiContainer;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiTextMetrics;
import java.util.ArrayList;

class UiTabbedPaneDynamicTest {

    private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

    private static UiTabbedPane pane() {

        return new UiTabbedPane(FONT);
    }

    @Test
    void emptyPaneHasNoRegisteredTabs() {

        UiTabbedPane pane = pane();

        assertEquals(0, pane.tabCount());
        assertTrue(pane.tabIds().isEmpty());
        assertNull(pane.selectedTabId());
    }

    @Test
    void returnsTabIdsInRegistrationOrder() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");
        pane.addTab("stone", "Stone");
        pane.addTab("metal", "Metal");

        assertEquals(
                List.of("wood", "stone", "metal"),
                pane.tabIds());

        assertEquals(3, pane.tabCount());
    }

    @Test
    void tabIdsCannotBeModifiedExternally() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        assertThrows(
                UnsupportedOperationException.class,
                () -> pane.tabIds().add("stone"));

        assertEquals(1, pane.tabCount());
    }

    @Test
    void checksWhetherTabExists() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        assertTrue(pane.hasTab("wood"));
        assertFalse(pane.hasTab("stone"));
    }

    @Test
    void removesUnselectedTab() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        UiContainer stone = pane.addTab("stone", "Stone");

        UiButton button = pane.tabButton("stone");

        assertTrue(pane.removeTab("stone"));

        assertEquals(1, pane.tabCount());
        assertFalse(pane.hasTab("stone"));

        assertEquals(
                "wood",
                pane.selectedTabId());

        assertNull(stone.parent());
        assertNull(button.parent());
    }

    @Test
    void removingSelectedTabSelectsFirstRemainingTab() {

        UiTabbedPane pane = pane();

        UiContainer wood = pane.addTab("wood", "Wood");

        pane.addTab("stone", "Stone");

        UiContainer metal = pane.addTab("metal", "Metal");

        pane.selectTab("stone");

        assertTrue(pane.removeTab("stone"));

        assertEquals(
                "wood",
                pane.selectedTabId());

        assertTrue(wood.visible());
        assertFalse(metal.visible());

        assertTrue(
                pane.tabButton("wood").selected());

        assertFalse(
                pane.tabButton("metal").selected());
    }

    @Test
    void removingFinalTabClearsSelection() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        assertTrue(pane.removeTab("wood"));

        assertEquals(0, pane.tabCount());
        assertNull(pane.selectedTabId());
    }

    @Test
    void removingUnknownTabReturnsFalse() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        assertFalse(
                pane.removeTab("unknown"));

        assertEquals(1, pane.tabCount());

        assertEquals(
                "wood",
                pane.selectedTabId());
    }

    @Test
    void clearingTabsRemovesAllPagesAndButtons() {

        UiTabbedPane pane = pane();

        UiContainer wood = pane.addTab("wood", "Wood");

        UiContainer stone = pane.addTab("stone", "Stone");

        UiButton woodButton = pane.tabButton("wood");

        UiButton stoneButton = pane.tabButton("stone");

        pane.clearTabs();

        assertEquals(0, pane.tabCount());
        assertTrue(pane.tabIds().isEmpty());
        assertNull(pane.selectedTabId());

        assertNull(wood.parent());
        assertNull(stone.parent());

        assertNull(woodButton.parent());
        assertNull(stoneButton.parent());
    }

    @Test
    void clearingTabsPreservesInternalContainers() {

        UiTabbedPane pane = pane();

        var originalChildren = List.copyOf(pane.children());

        pane.addTab("wood", "Wood");

        pane.clearTabs();

        assertEquals(
                originalChildren,
                pane.children());

        assertEquals(
                2,
                pane.children().size());
    }

    @Test
    void clearingTabsPreservesPlacement() {

        UiTabbedPane pane = new UiTabbedPane(
                FONT,
                UiTabbedPane.Placement.LEFT);

        pane.addTab("wood", "Wood");

        pane.clearTabs();

        assertEquals(
                UiTabbedPane.Placement.LEFT,
                pane.placement());
    }

    @Test
    void supportsAddingTabsAfterClearing() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        pane.clearTabs();

        UiContainer stone = pane.addTab("stone", "Stone");

        assertEquals(1, pane.tabCount());

        assertEquals(
                "stone",
                pane.selectedTabId());

        assertTrue(stone.visible());
    }

    @Test
    void supportsReusingPreviouslyRegisteredIds() {

        UiTabbedPane pane = pane();

        UiContainer original = pane.addTab("wood", "Wood");

        pane.clearTabs();

        UiContainer replacement = pane.addTab("wood", "Timber");

        assertNotSame(original, replacement);

        assertEquals(
                "Timber",
                pane.tabButton("wood").text());

        assertSame(
                replacement,
                pane.page("wood"));
    }

    @Test
    void rebuiltTabsRemainInteractive() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        pane.clearTabs();

        pane.addTab("stone", "Stone");
        pane.addTab("metal", "Metal");

        pane.tabButton("metal").activate();

        assertEquals(
                "metal",
                pane.selectedTabId());

        assertTrue(
                pane.page("metal").visible());

        assertFalse(
                pane.page("stone").visible());
    }

    @Test
    void clearingAnEmptyPaneIsSafe() {

        UiTabbedPane pane = pane();

        pane.clearTabs();
        pane.clearTabs();

        assertEquals(0, pane.tabCount());
        assertNull(pane.selectedTabId());
        assertEquals(2, pane.children().size());
    }

    @Test
    void notifiesListenerWhenFirstTabIsAdded() {

        UiTabbedPane pane = pane();

        List<String> selections = new ArrayList<>();

        pane.setOnSelectionChanged(selections::add);

        pane.addTab("wood", "Wood");

        assertEquals(
                List.of("wood"),
                selections);
    }

    @Test
    void notifiesListenerWhenTabIsClicked() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");
        pane.addTab("stone", "Stone");

        List<String> selections = new ArrayList<>();

        pane.setOnSelectionChanged(selections::add);

        pane.tabButton("stone").activate();

        assertEquals(
                List.of("stone"),
                selections);
    }

    @Test
    void doesNotNotifyWhenSelectionIsUnchanged() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        List<String> selections = new ArrayList<>();

        pane.setOnSelectionChanged(selections::add);

        pane.selectTab("wood");

        assertTrue(selections.isEmpty());
    }

    @Test
    void notifiesListenerOfFallbackSelection() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");
        pane.addTab("stone", "Stone");

        List<String> selections = new ArrayList<>();

        pane.setOnSelectionChanged(selections::add);

        pane.removeTab("wood");

        assertEquals(
                List.of("stone"),
                selections);
    }

    @Test
    void notifiesListenerWhenSelectionIsCleared() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");

        List<String> selections = new ArrayList<>();

        pane.setOnSelectionChanged(selections::add);

        pane.clearTabs();
        pane.clearTabs();

        assertEquals(1, selections.size());
        assertNull(selections.get(0));
    }

    @Test
    void supportsRemovingSelectionListener() {

        UiTabbedPane pane = pane();

        pane.addTab("wood", "Wood");
        pane.addTab("stone", "Stone");

        List<String> selections = new ArrayList<>();

        pane.setOnSelectionChanged(selections::add);
        pane.setOnSelectionChanged(null);

        pane.selectTab("stone");

        assertTrue(selections.isEmpty());
    }
}