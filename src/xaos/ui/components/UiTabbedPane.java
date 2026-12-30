
package xaos.ui.components;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import xaos.ui.core.UiContainer;
import xaos.ui.layout.UiInsets;
import xaos.ui.layout.UiLinearLayout;
import xaos.ui.layout.UiSizePolicy;
import xaos.ui.rendering.UiTextMetrics;
import java.util.List;
import java.util.function.Consumer;
import xaos.ui.layout.UiDistributedLayout;

/**
 * Reusable tab bar with a single visible content page.
 *
 * Tab definitions can come from XML or Java.
 * The component only manages display and selection.
 */
public final class UiTabbedPane extends UiContainer {

    public enum Placement {
        TOP, BOTTOM, LEFT, RIGHT
    }

    private record Tab(
            UiButton button,
            UiContainer page) {
    }

    private final Map<String, Tab> tabs = new LinkedHashMap<>();

    private final UiContainer tabBar = new UiContainer();
    private final UiContainer pages = new UiContainer();
    private final UiTextMetrics metrics;

    private Placement placement;
    private boolean distributedTabs;
    private String selectedTabId;
    private Consumer<String> onSelectionChanged = id -> {
    };

    /**
     * Registers a listener for changes to the selected tab.
     *
     * A null ID indicates that no tab is selected.
     * Passing a null listener removes the callback.
     */
    public void setOnSelectionChanged(
            Consumer<String> listener) {

        onSelectionChanged = listener != null
                ? listener
                : id -> {
                };
    }

    public UiTabbedPane(UiTextMetrics metrics) {
        this(metrics, Placement.TOP);
    }

    public UiTabbedPane(
            UiTextMetrics metrics,
            Placement placement) {

        this.metrics = Objects.requireNonNull(
                metrics, "metrics");

        setHorizontalSizePolicy(UiSizePolicy.FILL);
        setVerticalSizePolicy(UiSizePolicy.FILL);
        setSpacing(4);

        tabBar.setSpacing(4);
        tabBar.setPadding(UiInsets.all(2));

        pages.setHorizontalSizePolicy(UiSizePolicy.FILL);
        pages.setVerticalSizePolicy(UiSizePolicy.FILL);
        pages.setClipChildren(true);

        setPlacement(placement);
    }

    /**
     * Registers a tab and returns its content container.
     */
    public UiContainer addTab(String id, String label) {

        if (id == null || id.isBlank()
                || tabs.containsKey(id)) {

            throw new IllegalArgumentException(
                    "Invalid or duplicate tab ID: " + id);
        }

        UiButton button = new UiButton(
                Objects.requireNonNull(label, "label"),
                metrics);

        button.setOnClick(() -> selectTab(id));

        UiContainer page = new UiContainer();

        page.setHorizontalSizePolicy(UiSizePolicy.FILL);
        page.setVerticalSizePolicy(UiSizePolicy.FILL);
        page.setVisible(false);

        tabBar.add(button);
        pages.add(page);

        tabs.put(id, new Tab(button, page));

        if (selectedTabId == null) {
            selectTab(id);
        }

        return page;
    }

    public boolean selectTab(String id) {

        if (!tabs.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Unknown tab ID: " + id);
        }

        if (Objects.equals(selectedTabId, id)) {
            return false;
        }

        selectedTabId = id;

        for (var entry : tabs.entrySet()) {

            boolean active = entry.getKey().equals(id);

            entry.getValue().button().setSelected(active);
            entry.getValue().page().setVisible(active);
        }

        invalidateLayout();

        onSelectionChanged.accept(selectedTabId);

        return true;
    }

    /**
     * Returns the registered tab IDs in display order.
     */
    public List<String> tabIds() {

        return List.copyOf(tabs.keySet());
    }

    /**
     * Returns the number of registered tabs.
     */
    public int tabCount() {

        return tabs.size();
    }

    /**
     * Checks whether a tab is registered.
     */
    public boolean hasTab(String id) {

        return tabs.containsKey(id);
    }

    public boolean removeTab(String id) {

        Tab removed = tabs.remove(id);

        if (removed == null) {
            return false;
        }

        tabBar.remove(removed.button());
        pages.remove(removed.page());

        if (Objects.equals(selectedTabId, id)) {

            selectedTabId = null;

            if (!tabs.isEmpty()) {

                selectTab(
                        tabs.keySet().iterator().next());

            } else {

                onSelectionChanged.accept(null);
            }
        }

        invalidateLayout();

        return true;
    }

    public void clearTabs() {

        boolean hadSelection = selectedTabId != null;

        tabBar.clear();
        pages.clear();

        tabs.clear();

        selectedTabId = null;

        invalidateLayout();

        if (hadSelection) {
            onSelectionChanged.accept(null);
        }
    }

    public String selectedTabId() {
        return selectedTabId;
    }

    public UiContainer page(String id) {

        Tab tab = tabs.get(id);

        if (tab == null) {
            throw new IllegalArgumentException(
                    "Unknown tab ID: " + id);
        }

        return tab.page();
    }

    public UiButton tabButton(String id) {

        Tab tab = tabs.get(id);

        if (tab == null) {
            throw new IllegalArgumentException(
                    "Unknown tab ID: " + id);
        }

        return tab.button();
    }

    public Placement placement() {
        return placement;
    }

    /**
     * Returns whether tabs are distributed across
     * the available tab bar space.
     */
    public boolean distributedTabs() {

        return distributedTabs;
    }

    /**
     * Enables or disables distributed tab spacing.
     */
    public void setDistributedTabs(boolean distributed) {

        if (distributedTabs == distributed) {
            return;
        }

        distributedTabs = distributed;

        updateTabBarLayout();

        invalidateLayout();
    }

    /**
     * Selects the appropriate layout for the current
     * placement and distribution settings.
     */
    private void updateTabBarLayout() {

        boolean horizontal = placement == Placement.TOP
                || placement == Placement.BOTTOM;

        if (distributedTabs) {

            tabBar.setLayoutStrategy(
                    horizontal
                            ? UiDistributedLayout.HORIZONTAL
                            : UiDistributedLayout.VERTICAL);

        } else {

            tabBar.setLayoutStrategy(
                    horizontal
                            ? UiLinearLayout.HORIZONTAL
                            : UiLinearLayout.VERTICAL);
        }
    }

    /**
     * Repositions the strip while retaining all tabs.
     */
    public void setPlacement(Placement next) {

        Objects.requireNonNull(next, "placement");

        if (next == placement) {
            return;
        }

        placement = next;

        boolean horizontal = next == Placement.TOP
                || next == Placement.BOTTOM;

        setLayoutStrategy(
                horizontal
                        ? UiLinearLayout.VERTICAL
                        : UiLinearLayout.HORIZONTAL);

        updateTabBarLayout();

        tabBar.setHorizontalSizePolicy(
                horizontal
                        ? UiSizePolicy.FILL
                        : UiSizePolicy.PREFERRED);

        tabBar.setVerticalSizePolicy(
                horizontal
                        ? UiSizePolicy.PREFERRED
                        : UiSizePolicy.FILL);

        clear();

        if (next == Placement.TOP
                || next == Placement.LEFT) {

            add(tabBar);
            add(pages);

        } else {

            add(pages);
            add(tabBar);
        }
    }
}
