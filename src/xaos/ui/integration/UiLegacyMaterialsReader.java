package xaos.ui.integration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

import xaos.main.World;
import xaos.panels.MatsPanelData;
import xaos.tiles.Tile;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.utils.UtilsIniHeaders;

import xaos.ui.integration.UiMaterialsModel.Category;
import xaos.ui.integration.UiMaterialsModel.Entry;

/**
 * Reads material categories and quantities from
 * the original Towns gameplay systems.
 *
 * Preserves existing matspanel.xml definitions,
 * including modifications supplied by mods.
 */
public final class UiLegacyMaterialsReader {

    record CategoryDefinition(
            String id,
            String name,
            String iconId,
            List<String> itemIds) {

        CategoryDefinition {
            Objects.requireNonNull(id);
            Objects.requireNonNull(name);
            Objects.requireNonNull(iconId);

            itemIds = List.copyOf(itemIds);
        }
    }

    private final Supplier<List<CategoryDefinition>> categorySource;

    private final Function<String, String> itemNameLookup;

    private final ToIntFunction<String> itemCountLookup;

    /**
     * Production constructor.
     */
    public UiLegacyMaterialsReader() {

        this(
                UiLegacyMaterialsReader::readLegacyCategories,

                itemId -> {
                    var item = ItemManager.getItem(itemId);

                    return item == null
                            ? itemId
                            : item.getName();
                },

                itemId -> Item.getNumItems(
                        UtilsIniHeaders.getIntIniHeader(itemId),
                        false,
                        World.MAP_DEPTH));
    }

    /**
     * Injectable constructor for isolated tests.
     */
    UiLegacyMaterialsReader(
            Supplier<List<CategoryDefinition>> categorySource,
            Function<String, String> itemNameLookup,
            ToIntFunction<String> itemCountLookup) {

        this.categorySource = Objects.requireNonNull(categorySource);

        this.itemNameLookup = Objects.requireNonNull(itemNameLookup);

        this.itemCountLookup = Objects.requireNonNull(itemCountLookup);
    }

    /**
     * Reads a fresh snapshot of all material categories
     * and their current quantities.
     */
    public List<Category> read() {

        List<Category> categories = new ArrayList<>();

        for (CategoryDefinition definition : categorySource.get()) {

            List<Entry> entries = new ArrayList<>();

            for (String itemId : definition.itemIds()) {

                entries.add(new Entry(
                        itemId,
                        itemNameLookup.apply(itemId),
                        itemId,
                        itemCountLookup.applyAsInt(itemId)));
            }

            categories.add(new Category(
                    definition.id(),
                    definition.name(),
                    definition.iconId(),
                    entries));
        }

        return List.copyOf(categories);
    }

    /**
     * Refreshes the model while preserving its
     * selected category wherever possible.
     */
    public void refresh(UiMaterialsModel model) {

        Objects.requireNonNull(model);

        model.replace(read());
    }

    /**
     * Reads the already-loaded legacy category data.
     *
     * Category and item ordering are preserved.
     */
    private static List<CategoryDefinition> readLegacyCategories() {

        if (MatsPanelData.idGroups == null) {
            return List.of();
        }

        List<CategoryDefinition> categories = new ArrayList<>();

        for (int i = 0; i < MatsPanelData.numGroups; i++) {

            List<String> itemIds = new ArrayList<>();

            for (Tile tile : MatsPanelData.tileGroups.get(i)) {

                itemIds.add(tile.getIniHeader());
            }

            categories.add(new CategoryDefinition(
                    MatsPanelData.idGroups.get(i),
                    MatsPanelData.nameGroups.get(i),
                    MatsPanelData.iconGroups.get(i),
                    itemIds));
        }

        return List.copyOf(categories);
    }
}