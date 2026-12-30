package xaos.ui.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import xaos.panels.menus.MenuDefinition;
import xaos.panels.menus.MenuTabsDefinition;
import xaos.panels.menus.MenuXmlLoader;

import xaos.ui.components.UiTabbedPane;
import xaos.ui.core.UiSystem;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiTextMetrics;
import xaos.ui.layout.UiRect;
import xaos.ui.rendering.UiSprite;
import xaos.ui.components.UiItemCellAppearance;

class UiMaterialsWindowPreviewTest {

        private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

        private static MenuDefinition loadMaterialsXml()
                        throws Exception {

                URL resource = UiMaterialsWindowPreviewTest.class
                                .getClassLoader()
                                .getResource(
                                                "data/menus/materials/root.xml");

                assertNotNull(resource);

                return MenuXmlLoader.load(
                                Path.of(resource.toURI()).toFile());
        }

        private static UiMaterialsWindowPreview preview()
                        throws Exception {

                return new UiMaterialsWindowPreview(
                                new UiSystem(),
                                new UiMaterialsModel(),
                                FONT,
                                loadMaterialsXml());
        }

        private static final UiSprite ITEM_ICON = new UiSprite(
                        "items",
                        new UiRect(0, 0, 32, 32));

        private static final UiSprite FALLBACK_ICON = new UiSprite(
                        "items",
                        new UiRect(32, 0, 32, 32));

        private static UiMaterialsModel.Category category(
                        String id,
                        String itemId,
                        int quantity) {

                return new UiMaterialsModel.Category(
                                id,
                                id,
                                id + "_icon",
                                List.of(
                                                new UiMaterialsModel.Entry(
                                                                itemId,
                                                                itemId,
                                                                itemId + "_icon",
                                                                quantity)));
        }

        private static UiMaterialsWindowPreview populatedPreview()
                        throws Exception {

                UiMaterialsWindowPreview preview = preview();

                preview.model().replace(List.of(
                                category("wood", "log", 25),
                                category("metal", "iron", 10)));

                preview.setSpriteResolver(
                                id -> ITEM_ICON,
                                FALLBACK_ICON);

                return preview;
        }

        @Test
        void loadsMaterialsXmlDefinition()
                        throws Exception {

                MenuDefinition definition = loadMaterialsXml();

                assertEquals(
                                UiMaterialsWindowPreview.ROOT_MENU,
                                definition.getId());

                assertEquals(
                                "Materials",
                                definition.getTitle());

                assertEquals(
                                1,
                                definition.getContent().size());

                MenuTabsDefinition group = assertInstanceOf(
                                MenuTabsDefinition.class,
                                definition.getContent().get(0));

                assertEquals(
                                UiMaterialsWindowPreview.TABS_ID,
                                group.getId());

                assertTrue(group.getTabs().isEmpty());
        }

        @Test
        void createsWindowFromXmlDefinition()
                        throws Exception {

                UiMaterialsWindowPreview preview = preview();

                assertEquals(
                                "Materials",
                                preview.window().title());

                assertEquals(
                                UiTabbedPane.Placement.TOP,
                                preview.tabs().placement());
        }

        @Test
        void registersWindowWithoutOpeningIt()
                        throws Exception {

                UiSystem ui = new UiSystem();

                UiMaterialsWindowPreview preview = new UiMaterialsWindowPreview(
                                ui,
                                new UiMaterialsModel(),
                                FONT,
                                loadMaterialsXml());

                assertFalse(
                                preview.window().isOpen());

                assertTrue(
                                ui.windows().isManaged(
                                                preview.window()));
        }

        @Test
        void retainsSuppliedModel()
                        throws Exception {

                UiMaterialsModel model = new UiMaterialsModel();

                UiMaterialsWindowPreview preview = new UiMaterialsWindowPreview(
                                new UiSystem(),
                                model,
                                FONT,
                                loadMaterialsXml());

                assertSame(model, preview.model());
        }

        @Test
        void supportsOpeningAndClosing()
                        throws Exception {

                UiMaterialsWindowPreview preview = preview();

                preview.open();

                assertTrue(
                                preview.window().isOpen());

                preview.close();

                assertFalse(
                                preview.window().isOpen());
        }

        @Test
        void closeButtonClosesWindow()
                        throws Exception {

                UiMaterialsWindowPreview preview = preview();

                preview.open();

                preview.window()
                                .closeButton()
                                .orElseThrow()
                                .activate();

                assertFalse(
                                preview.window().isOpen());
        }

        @Test
        void supportsLocalisedWindowTitle() {

                MenuDefinition definition = new MenuDefinition(
                                UiMaterialsWindowPreview.ROOT_MENU,
                                "ui.materials.title",
                                null);

                definition.addTabs(
                                new MenuTabsDefinition(
                                                UiMaterialsWindowPreview.TABS_ID,
                                                MenuTabsDefinition.Placement.TOP,
                                                List.of()));

                UiMaterialsWindowPreview preview = new UiMaterialsWindowPreview(
                                new UiSystem(),
                                new UiMaterialsModel(),
                                FONT,
                                definition,
                                key -> "Translated Materials");

                assertEquals(
                                "Translated Materials",
                                preview.window().title());
        }

        @Test
        void respectsXmlTabPlacement() {

                MenuDefinition definition = new MenuDefinition(
                                UiMaterialsWindowPreview.ROOT_MENU,
                                null,
                                "Materials");

                definition.addTabs(
                                new MenuTabsDefinition(
                                                UiMaterialsWindowPreview.TABS_ID,
                                                MenuTabsDefinition.Placement.LEFT,
                                                List.of()));

                UiMaterialsWindowPreview preview = new UiMaterialsWindowPreview(
                                new UiSystem(),
                                new UiMaterialsModel(),
                                FONT,
                                definition);

                assertEquals(
                                UiTabbedPane.Placement.LEFT,
                                preview.tabs().placement());
        }

        @Test
        void rejectsIncorrectMenuId() {

                MenuDefinition definition = new MenuDefinition(
                                "game.invalid.root",
                                null,
                                "Invalid");

                assertThrows(
                                IllegalArgumentException.class,
                                () -> new UiMaterialsWindowPreview(
                                                new UiSystem(),
                                                new UiMaterialsModel(),
                                                FONT,
                                                definition));
        }

        @Test
        void rejectsMissingTabGroup() {

                MenuDefinition definition = new MenuDefinition(
                                UiMaterialsWindowPreview.ROOT_MENU,
                                null,
                                "Materials");

                assertThrows(
                                IllegalArgumentException.class,
                                () -> new UiMaterialsWindowPreview(
                                                new UiSystem(),
                                                new UiMaterialsModel(),
                                                FONT,
                                                definition));
        }

        @Test
        void rejectsIncorrectTabGroupId() {

                MenuDefinition definition = new MenuDefinition(
                                UiMaterialsWindowPreview.ROOT_MENU,
                                null,
                                "Materials");

                definition.addTabs(
                                new MenuTabsDefinition(
                                                "game.invalid.tabs",
                                                MenuTabsDefinition.Placement.TOP,
                                                List.of()));

                assertThrows(
                                IllegalArgumentException.class,
                                () -> new UiMaterialsWindowPreview(
                                                new UiSystem(),
                                                new UiMaterialsModel(),
                                                FONT,
                                                definition));
        }

        @Test
        void createsTabsFromModelCategories()
                        throws Exception {

                var preview = populatedPreview();

                assertEquals(
                                List.of("wood", "metal"),
                                preview.tabs().tabIds());
        }

        @Test
        void populatesCategoryItemGrids()
                        throws Exception {

                var preview = populatedPreview();

                var log = preview.grid("wood")
                                .item("log")
                                .orElseThrow();

                var iron = preview.grid("metal")
                                .item("iron")
                                .orElseThrow();

                assertEquals(25, log.quantity());
                assertEquals(10, iron.quantity());

                assertEquals(
                                UiItemCellAppearance.OVERLAY,
                                log.itemAppearance());

                assertEquals(
                                UiItemCellAppearance.OVERLAY,
                                iron.itemAppearance());

                assertEquals(
                                new UiSize(48, 48),
                                log.iconSize());

                assertEquals(
                                new UiSize(48, 48),
                                iron.iconSize());
        }

        @Test
        void resolvesCategoryAndItemSprites()
                        throws Exception {

                var preview = populatedPreview();

                assertEquals(
                                ITEM_ICON,
                                preview.tabs()
                                                .tabButton("wood")
                                                .icon());

                assertEquals(
                                ITEM_ICON,
                                preview.grid("wood")
                                                .item("log")
                                                .orElseThrow()
                                                .icon());
        }

        @Test
        void missingSpritesUseFallback()
                        throws Exception {

                var preview = populatedPreview();

                preview.setSpriteResolver(
                                id -> null,
                                FALLBACK_ICON);

                assertEquals(
                                FALLBACK_ICON,
                                preview.tabs()
                                                .tabButton("wood")
                                                .icon());

                assertEquals(
                                FALLBACK_ICON,
                                preview.grid("wood")
                                                .item("log")
                                                .orElseThrow()
                                                .icon());
        }

        @Test
        void selectingTabUpdatesModel()
                        throws Exception {

                var preview = populatedPreview();

                preview.tabs()
                                .tabButton("metal")
                                .activate();

                assertEquals(
                                "metal",
                                preview.model()
                                                .selectedCategoryId()
                                                .orElseThrow());
        }

        @Test
        void modelSelectionUpdatesTab()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().selectCategory("metal");

                preview.refresh();

                assertEquals(
                                "metal",
                                preview.tabs().selectedTabId());
        }

        @Test
        void quantityRefreshPreservesExistingCells()
                        throws Exception {

                var preview = populatedPreview();

                var originalGrid = preview.grid("wood");

                var originalCell = originalGrid
                                .item("log")
                                .orElseThrow();

                preview.model().replace(List.of(
                                category("wood", "log", 100),
                                category("metal", "iron", 20)));

                preview.refresh();

                assertSame(
                                originalGrid,
                                preview.grid("wood"));

                assertSame(
                                originalCell,
                                preview.grid("wood")
                                                .item("log")
                                                .orElseThrow());

                assertEquals(
                                100,
                                originalCell.quantity());
        }

        @Test
        void rebuildsWhenCategoriesChange()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().replace(List.of(
                                category("wood", "log", 25),
                                category("stone", "rock", 50)));

                preview.refresh();

                assertEquals(
                                List.of("wood", "stone"),
                                preview.tabs().tabIds());

                assertNull(preview.grid("metal"));
                assertNotNull(preview.grid("stone"));
        }

        @Test
        void rebuildsWhenItemsChange()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().replace(List.of(
                                category("wood", "plank", 25),
                                category("metal", "iron", 10)));

                preview.refresh();

                assertTrue(
                                preview.grid("wood")
                                                .item("log")
                                                .isEmpty());

                assertTrue(
                                preview.grid("wood")
                                                .item("plank")
                                                .isPresent());
        }

        @Test
        void rebuildPreservesModelSelection()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().selectCategory("metal");

                preview.model().replace(List.of(
                                category("wood", "log", 25),
                                category("metal", "iron", 10),
                                category("stone", "rock", 50)));

                preview.refresh();

                assertEquals(
                                "metal",
                                preview.model()
                                                .selectedCategoryId()
                                                .orElseThrow());

                assertEquals(
                                "metal",
                                preview.tabs().selectedTabId());
        }

        @Test
        void supportsEmptyModel()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().clear();

                preview.refresh();

                assertEquals(
                                0,
                                preview.tabs().tabCount());

                assertNull(
                                preview.tabs().selectedTabId());

                assertNull(preview.grid("wood"));
        }

        @Test
        void supportsEmptyCategory()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().replace(List.of(
                                new UiMaterialsModel.Category(
                                                "empty",
                                                "Empty",
                                                "empty_icon",
                                                List.of())));

                preview.refresh();

                assertTrue(
                                preview.tabs().hasTab("empty"));

                assertTrue(
                                preview.grid("empty")
                                                .items()
                                                .isEmpty());
        }

        @Test
        void supportsModdedCategoriesAndItems()
                        throws Exception {

                var preview = populatedPreview();

                preview.model().replace(List.of(
                                category(
                                                "examplemod:metals",
                                                "examplemod:mithril",
                                                15)));

                preview.refresh();

                assertTrue(
                                preview.tabs()
                                                .hasTab("examplemod:metals"));

                assertEquals(
                                15,
                                preview.grid("examplemod:metals")
                                                .item("examplemod:mithril")
                                                .orElseThrow()
                                                .quantity());
        }
}