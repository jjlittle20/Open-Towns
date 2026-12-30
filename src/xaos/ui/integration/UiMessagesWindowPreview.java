
package xaos.ui.integration;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

import xaos.panels.menus.MenuDefinition;
import xaos.panels.menus.MenuTabDefinition;
import xaos.panels.menus.MenuTabsDefinition;

import xaos.ui.components.UiLabel;
import xaos.ui.components.UiMessageRow;
import xaos.ui.components.UiScrollContainer;
import xaos.ui.components.UiTabbedPane;
import xaos.ui.components.UiWindow;
import xaos.ui.core.UiSystem;
import xaos.ui.layout.UiInsets;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiTextMetrics;

import xaos.ui.integration.UiMessageLogModel.Channel;
import xaos.ui.integration.UiMessageLogModel.Entry;

/**
 * Modern Messages window.
 *
 * XML defines the window and tabs.
 * Java supplies the message history and callbacks.
 *
 * The legacy Messages panel remains active
 * until live integration is complete.
 */
public final class UiMessagesWindowPreview {

    public static final String ROOT_MENU = "game.messages.root";

    private final UiSystem ui;
    private final UiMessageLogModel model;
    private final UiTextMetrics metrics;

    private final UiWindow window;
    private final UiTabbedPane tabs;

    private final EnumMap<Channel, UiScrollContainer> lists = new EnumMap<>(Channel.class);

    private Consumer<Entry> navigationHandler;

    /**
     * Compatibility constructor for existing
     * controller and unit tests.
     *
     * Live gameplay will supply the shared XML
     * menu definition in the next migration step.
     */
    public UiMessagesWindowPreview(
            UiSystem ui,
            UiMessageLogModel model,
            UiTextMetrics metrics) {

        this(
                ui,
                model,
                metrics,
                compatibilityDefinition(),
                Function.identity());
    }

    /**
     * Build directly from a parsed XML definition.
     */
    public UiMessagesWindowPreview(
            UiSystem ui,
            UiMessageLogModel model,
            UiTextMetrics metrics,
            MenuDefinition definition) {

        this(
                ui,
                model,
                metrics,
                definition,
                Function.identity());
    }

    /**
     * XML-backed constructor with localisation
     * support for titleKey attributes.
     */
    public UiMessagesWindowPreview(
            UiSystem ui,
            UiMessageLogModel model,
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
                    "Expected Messages menu: " + ROOT_MENU);
        }

        // This window currently supports one
        // XML-defined tab group.
        if (definition.getContent().size() != 1
                || !(definition.getContent().get(0) instanceof MenuTabsDefinition group)) {

            throw new IllegalArgumentException(
                    "Messages menu requires one tabs group");
        }

        // -----------------------------------------
        // Window
        // -----------------------------------------

        window = new UiWindow(
                resolveTitle(
                        definition.getTitleKey(),
                        definition.getTitle(),
                        localize));

        window.setCentered(true);
        window.setModal(false);
        window.setDraggable(true);
        window.setResizable(true);

        window.setUserSize(new UiSize(540, 400));

        window.content().setPadding(UiInsets.all(8));
        window.content().setSpacing(8);

        window.setCloseAction(metrics, this::close);

        // -----------------------------------------
        // XML-defined tabs
        // -----------------------------------------

        tabs = new UiTabbedPane(
                metrics,
                UiTabbedPane.Placement.valueOf(
                        group.getPlacement().name()));

        for (MenuTabDefinition tab : group.getTabs()) {
            addTab(tab, localize);
        }

        // All built-in message channels must exist.
        for (Channel channel : Channel.values()) {

            if (!lists.containsKey(channel)) {
                throw new IllegalArgumentException(
                        "Missing Messages tab: "
                                + tabId(channel));
            }
        }

        window.content().add(tabs);

        selectChannel(model.selectedChannel());
        refresh();

        // Register the window without opening it.
        window.close();
        ui.windows().register(window);
    }

    private void addTab(
            MenuTabDefinition definition,
            Function<String, String> localize) {

        String id = definition.getId();

        String title = resolveTitle(
                definition.getTitleKey(),
                definition.getTitle(),
                localize);

        var page = tabs.addTab(id, title);

        UiScrollContainer scroll = new UiScrollContainer();

        scroll.content().setPadding(UiInsets.all(4));
        scroll.content().setSpacing(5);

        page.add(scroll);

        Channel channel = channelForTab(id);

        if (channel != null) {

            lists.put(channel, scroll);

            tabs.tabButton(id).setOnClick(
                    () -> selectChannel(channel));

        } else {

            // A mod can add a tab through the
            // existing XML extension mechanism.
            //
            // Custom message providers will be
            // implemented separately.
            scroll.content().add(
                    new UiLabel(
                            "No message provider registered",
                            metrics));
        }
    }

    private static String resolveTitle(
            String titleKey,
            String title,
            Function<String, String> localize) {

        return titleKey != null
                ? Objects.requireNonNull(
                        localize.apply(titleKey))
                : Objects.requireNonNull(title);
    }

    private static String tabId(Channel channel) {

        return "game.messages."
                + channel.name().toLowerCase(Locale.ROOT);
    }

    private static Channel channelForTab(String id) {

        for (Channel channel : Channel.values()) {

            if (tabId(channel).equals(id)) {
                return channel;
            }
        }

        return null;
    }

    /**
     * Temporary compatibility definition.
     *
     * Keeps existing constructors working until
     * Game supplies its shared MenuManager.
     */
    private static MenuDefinition compatibilityDefinition() {

        MenuDefinition menu = new MenuDefinition(
                ROOT_MENU,
                null,
                "Messages");

        List<MenuTabDefinition> channels = List.of(
                new MenuTabDefinition(
                        tabId(Channel.ANNOUNCEMENTS),
                        null,
                        "Announcements",
                        List.of()),
                new MenuTabDefinition(
                        tabId(Channel.COMBAT),
                        null,
                        "Combat",
                        List.of()),
                new MenuTabDefinition(
                        tabId(Channel.HEROES),
                        null,
                        "Heroes",
                        List.of()),
                new MenuTabDefinition(
                        tabId(Channel.SYSTEM),
                        null,
                        "System",
                        List.of()));

        menu.addTabs(new MenuTabsDefinition(
                "game.messages.tabs",
                MenuTabsDefinition.Placement.TOP,
                channels));

        return menu;
    }

    public void selectChannel(Channel channel) {

        Objects.requireNonNull(channel);

        model.selectChannel(channel);
        tabs.selectTab(tabId(channel));
    }

    public void setNavigationHandler(
            Consumer<Entry> handler) {

        navigationHandler = Objects.requireNonNull(handler);
        refresh();
    }

    /**
     * Refresh built-in message histories without
     * recreating tabs or scroll containers.
     */
    public void refresh() {

        for (Channel channel : Channel.values()) {

            UiScrollContainer scroll = lists.get(channel);

            scroll.content().clear();

            List<Entry> entries = model.messages(channel);

            if (entries.isEmpty()) {

                scroll.content().add(
                        new UiLabel(
                                "No messages",
                                metrics));

                continue;
            }

            for (Entry entry : entries) {

                Runnable onClick = entry.hasNavigationTarget()
                        && navigationHandler != null
                                ? () -> navigationHandler.accept(entry)
                                : null;

                scroll.content().add(
                        new UiMessageRow(
                                entry.text(),
                                entry.color(),
                                metrics,
                                onClick));
            }
        }

        // Preserve a selected mod-supplied tab.
        // Otherwise keep the built-in channel
        // selection synchronized with the model.
        if (channelForTab(tabs.selectedTabId()) != null) {

            tabs.selectTab(
                    tabId(model.selectedChannel()));
        }
    }

    public void open() {
        ui.windows().open(window);
    }

    public void close() {
        ui.windows().close(window);
    }

    public UiWindow window() {
        return window;
    }

    public Channel selectedChannel() {
        return model.selectedChannel();
    }

    // Package-private access for tests.
    UiTabbedPane tabs() {
        return tabs;
    }

    UiScrollContainer scrollFor(Channel channel) {
        return lists.get(channel);
    }
}
