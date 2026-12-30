package xaos.ui.integration;

import java.util.Objects;
import java.util.function.Function;

import xaos.panels.menus.MenuDefinition;
import xaos.panels.menus.MenuTabsDefinition;

import xaos.ui.components.UiTabbedPane;
import xaos.ui.components.UiWindow;
import xaos.ui.core.UiSystem;
import xaos.ui.layout.UiInsets;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiTextMetrics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import xaos.ui.components.UiItemCell;
import xaos.ui.components.UiItemGrid;
import xaos.ui.components.UiScrollContainer;
import xaos.ui.core.UiContainer;
import xaos.ui.rendering.UiSprite;
import xaos.ui.components.UiButton;
import xaos.ui.components.UiButtonAppearance;
import xaos.ui.layout.UiSize;
import xaos.ui.layout.UiInsets;
import xaos.ui.components.UiItemCellAppearance;

/**
 * Modern Materials window.
 *
 * XML defines the static window structure.
 * The materials model supplies dynamic categories
 * and item quantities.
 *
 * The legacy Materials panel remains active
 * until live integration is complete.
 */
public final class UiMaterialsWindowPreview {

    public static final String ROOT_MENU = "game.materials.root";

    public static final String TABS_ID = "game.materials.tabs";

    private final UiSystem ui;

    private final UiMaterialsModel model;

    private final UiTextMetrics metrics;

    private final UiWindow window;

    private final UiTabbedPane tabs;
    private static final int CATEGORY_BUTTON_SIZE = 64;
    private static final int CATEGORY_ICON_SIZE = 48;
    private static final int CELL_WIDTH = 64;
    private static final int CELL_HEIGHT = 64;
    private static final int CELL_SPACING = 4;

    private static final int ITEM_ICON_SIZE = 48;

    private final Map<String, UiItemGrid> grids = new LinkedHashMap<>();

    private List<UiMaterialsModel.Category> renderedCategories = List.of();

    private Function<String, UiSprite> spriteResolver;

    private UiSprite fallbackSprite;

    private boolean rebuilding;

    UiItemGrid grid(String categoryId) {

        return grids.get(categoryId);
    }

    public UiMaterialsWindowPreview(
            UiSystem ui,
            UiMaterialsModel model,
            UiTextMetrics metrics,
            MenuDefinition definition) {

        this(
                ui,
                model,
                metrics,
                definition,
                Function.identity());
    }

    public UiMaterialsWindowPreview(
            UiSystem ui,
            UiMaterialsModel model,
            UiTextMetrics metrics,
            MenuDefinition definition,
            Function<String, String> localize) {

        this.ui = Objects.requireNonNull(ui);
        this.model = Objects.requireNonNull(model);
        this.metrics = Objects.requireNonNull(metrics);

        Objects.requireNonNull(definition);
        Objects.requireNonNull(localize);

        if (!ROOT_MENU.equals(definition.getId())) {

            throw new IllegalArgumentException(
                    "Expected Materials menu: "
                            + ROOT_MENU);
        }

        if (definition.getContent().size() != 1
                || !(definition.getContent().get(0) instanceof MenuTabsDefinition group)) {

            throw new IllegalArgumentException(
                    "Materials menu requires one tabs group");
        }

        if (!TABS_ID.equals(group.getId())) {

            throw new IllegalArgumentException(
                    "Expected Materials tabs: "
                            + TABS_ID);
        }

        String title = definition.getTitleKey() != null
                ? Objects.requireNonNull(
                        localize.apply(
                                definition.getTitleKey()))
                : Objects.requireNonNull(
                        definition.getTitle());

        // -----------------------------------------
        // Window
        // -----------------------------------------

        window = new UiWindow(title);

        window.setCentered(true);
        window.setModal(false);
        window.setDraggable(true);
        window.setResizable(true);

        window.setUserSize(new UiSize(540, 400));

        window.content().setPadding(UiInsets.all(8));
        window.content().setSpacing(8);

        window.setCloseAction(metrics, this::close);

        // -----------------------------------------
        // XML-defined tab group
        // -----------------------------------------

        tabs = new UiTabbedPane(
                metrics,
                UiTabbedPane.Placement.valueOf(
                        group.getPlacement().name()));
        tabs.setDistributedTabs(true);
        window.content().add(tabs);
        tabs.setOnSelectionChanged(id -> {

            if (!rebuilding && id != null) {
                model.selectCategory(id);
            }
        });
        // Register without opening.

        window.close();

        ui.windows().register(window);
    }

    public void open() {

        refresh();

        ui.windows().open(window);
    }

    public void close() {

        ui.windows().close(window);
    }

    public UiWindow window() {

        return window;
    }

    public UiMaterialsModel model() {

        return model;
    }

    // Package-private access for tests.

    UiTabbedPane tabs() {

        return tabs;
    }

    /**
     * Configures sprite resolution independently of
     * the gameplay rendering implementation.
     */
    public void setSpriteResolver(
            Function<String, UiSprite> resolver,
            UiSprite fallback) {

        spriteResolver = Objects.requireNonNull(
                resolver, "resolver");

        fallbackSprite = Objects.requireNonNull(
                fallback, "fallback");

        rebuildCategories();
    }

    private UiSprite resolveSprite(String iconId) {

        UiSprite sprite = spriteResolver.apply(iconId);

        return sprite != null
                ? sprite
                : fallbackSprite;
    }

    /**
     * Rebuilds the category structure from the model.
     */
    private void rebuildCategories() {

        if (spriteResolver == null) {
            return;
        }

        String selectedId = model.selectedCategoryId().orElse(null);

        rebuilding = true;

        try {

            tabs.clearTabs();
            grids.clear();

            for (UiMaterialsModel.Category category : model.categories()) {

                UiContainer page = tabs.addTab(
                        category.id(),
                        category.name());

                UiButton categoryButton = tabs.tabButton(category.id());

                categoryButton.setAppearance(
                        UiButtonAppearance.MENU_ACTION);

                categoryButton.setText("");

                categoryButton.setIcon(
                        resolveSprite(category.iconId()));

                categoryButton.setIconSize(
                        new UiSize(
                                CATEGORY_ICON_SIZE,
                                CATEGORY_ICON_SIZE));

                categoryButton.setPadding(
                        UiInsets.all(8));

                categoryButton.setMinimumSize(
                        new UiSize(
                                CATEGORY_BUTTON_SIZE,
                                CATEGORY_BUTTON_SIZE));

                categoryButton.setTooltip(
                        category.name(),
                        metrics);

                UiScrollContainer scroll = new UiScrollContainer();

                UiItemGrid grid = new UiItemGrid(
                        CELL_WIDTH,
                        CELL_HEIGHT,
                        CELL_SPACING,
                        CELL_SPACING);

                for (UiMaterialsModel.Entry entry : category.entries()) {

                    UiItemCell cell = new UiItemCell(
                            entry.itemId(),
                            entry.name(),
                            resolveSprite(entry.iconId()),
                            entry.quantity(),
                            metrics);

                    cell.setItemAppearance(
                            UiItemCellAppearance.OVERLAY);

                    cell.setIconSize(
                            new UiSize(
                                    ITEM_ICON_SIZE,
                                    ITEM_ICON_SIZE));

                    grid.addItem(cell);
                }

                scroll.content().add(grid);

                page.add(scroll);

                grids.put(category.id(), grid);
            }

            if (selectedId != null
                    && tabs.hasTab(selectedId)) {

                tabs.selectTab(selectedId);
            }

            renderedCategories = List.copyOf(model.categories());

        } finally {

            rebuilding = false;
        }
    }

    /**
     * Determines whether the category or item
     * definitions have changed.
     *
     * Quantity changes do not require rebuilding.
     */
    private boolean structureMatches() {

        List<UiMaterialsModel.Category> current = model.categories();

        if (current.size() != renderedCategories.size()) {
            return false;
        }

        for (int i = 0; i < current.size(); i++) {

            UiMaterialsModel.Category before = renderedCategories.get(i);

            UiMaterialsModel.Category after = current.get(i);

            if (!before.id().equals(after.id())
                    || !before.name().equals(after.name())
                    || !before.iconId().equals(after.iconId())
                    || before.entries().size() != after.entries().size()) {

                return false;
            }

            for (int j = 0; j < after.entries().size(); j++) {

                UiMaterialsModel.Entry oldEntry = before.entries().get(j);

                UiMaterialsModel.Entry newEntry = after.entries().get(j);

                if (!oldEntry.itemId().equals(newEntry.itemId())
                        || !oldEntry.name().equals(newEntry.name())
                        || !oldEntry.iconId().equals(
                                newEntry.iconId())) {

                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Synchronises the window with the current model.
     *
     * Existing cells and scroll containers are retained
     * when only quantities have changed.
     */
    public void refresh() {

        if (spriteResolver == null) {
            return;
        }

        if (!structureMatches()) {

            rebuildCategories();

            return;
        }

        for (UiMaterialsModel.Category category : model.categories()) {

            UiItemGrid grid = grids.get(category.id());

            for (UiMaterialsModel.Entry entry : category.entries()) {

                grid.updateQuantity(
                        entry.itemId(),
                        entry.quantity());
            }
        }

        String selectedId = model.selectedCategoryId().orElse(null);

        if (selectedId != null
                && tabs.hasTab(selectedId)) {

            tabs.selectTab(selectedId);
        }

        renderedCategories = List.copyOf(model.categories());
    }
}