
package xaos.ui.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import xaos.panels.menus.MenuDefinition;
import xaos.panels.menus.MenuManager;
import xaos.panels.menus.MenuXmlLoader;
import xaos.ui.components.UiMessageRow;
import xaos.ui.components.UiTabbedPane;
import xaos.ui.core.UiSystem;
import xaos.ui.integration.UiMessageLogModel.Channel;
import xaos.ui.integration.UiMessageLogModel.Entry;
import xaos.ui.integration.UiMessageLogModel.WorldPosition;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiColor;
import xaos.ui.rendering.UiTextMetrics;

class UiMessagesWindowPreviewTest {

        private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

        private static Entry message(String text) {

                return new Entry(
                                text,
                                UiColor.WHITE,
                                null,
                                -1);
        }

        private static MenuDefinition loadMessagesXml()
                        throws Exception {

                URL resource = UiMessagesWindowPreviewTest.class
                                .getClassLoader()
                                .getResource("data/menus/messages/root.xml");

                assertNotNull(resource);

                return MenuXmlLoader.load(
                                Path.of(resource.toURI()).toFile());
        }

        @Test
        void createsWindowFromXmlDefinition()
                        throws Exception {

                MenuDefinition definition = loadMessagesXml();

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(),
                                new UiMessageLogModel(),
                                FONT,
                                definition);

                assertEquals("Messages", preview.window().title());

                assertEquals(
                                UiTabbedPane.Placement.TOP,
                                preview.tabs().placement());

                assertEquals(
                                "Announcements",
                                preview.tabs()
                                                .tabButton("game.messages.announcements")
                                                .text());

                assertEquals(
                                "Combat",
                                preview.tabs()
                                                .tabButton("game.messages.combat")
                                                .text());

                preview.selectChannel(Channel.HEROES);

                assertEquals(
                                "game.messages.heroes",
                                preview.tabs().selectedTabId());

                assertEquals(
                                Channel.HEROES,
                                preview.selectedChannel());
        }

        @Test
        void rendersModExtendedTabFromXml(
                        @TempDir Path directory)
                        throws Exception {

                MenuManager manager = new MenuManager();

                manager.registerMenu(loadMessagesXml());

                Path extension = directory.resolve(
                                "messages-extension.xml");

                Files.writeString(extension, """
                                <menu-extension
                                    id="examplemod:messages"
                                    targetMenu="game.messages.root">

                                    <tab
                                        id="examplemod:events"
                                        targetTabs="game.messages.tabs"
                                        title="Mod Events"
                                        after="game.messages.system" />

                                </menu-extension>
                                """);

                manager.applyExtension(extension.toFile());

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(),
                                new UiMessageLogModel(),
                                FONT,
                                manager.requireMenu(
                                                UiMessagesWindowPreview.ROOT_MENU));

                assertEquals(
                                "Mod Events",
                                preview.tabs()
                                                .tabButton("examplemod:events")
                                                .text());

                preview.tabs()
                                .tabButton("examplemod:events")
                                .activate();

                assertEquals(
                                "examplemod:events",
                                preview.tabs().selectedTabId());

                // Updating built-in messages must not
                // force the player off a mod-supplied tab.
                preview.refresh();

                assertEquals(
                                "examplemod:events",
                                preview.tabs().selectedTabId());

                assertTrue(
                                preview.tabs()
                                                .page("examplemod:events")
                                                .visible());
        }

        @Test
        void createsHiddenWindowWithFourTabs() {

                UiSystem ui = new UiSystem();

                UiMessageLogModel model = new UiMessageLogModel();

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                ui, model, FONT);

                assertFalse(preview.window().isOpen());

                assertTrue(
                                ui.windows().isManaged(preview.window()));

                assertEquals(
                                Channel.ANNOUNCEMENTS,
                                preview.selectedChannel());

                for (Channel channel : Channel.values()) {

                        String tabId = "game.messages."
                                        + channel.name().toLowerCase(java.util.Locale.ROOT);

                        assertNotNull(preview.tabs().page(tabId));

                        assertNotNull(preview.scrollFor(channel));
                }
        }

        @Test
        void clickingTabsChangesSelectedChannel() {

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(),
                                new UiMessageLogModel(),
                                FONT);

                preview.open();

                preview.tabs().tabButton("game.messages.combat")
                                .activate();

                assertEquals(
                                Channel.COMBAT,
                                preview.selectedChannel());

                assertTrue(
                                preview.tabs().tabButton("game.messages.combat")
                                                .visible());

                assertFalse(
                                preview.tabs()
                                                .page("game.messages.announcements")
                                                .visible());
        }

        @Test
        void displaysMessagesFromModel() {

                UiMessageLogModel model = new UiMessageLogModel();

                model.replace(
                                Channel.SYSTEM,
                                List.of(
                                                message("First message"),
                                                message("Second message")));

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(), model, FONT);

                var children = preview
                                .scrollFor(Channel.SYSTEM)
                                .content()
                                .children();

                assertEquals(2, children.size());

                assertEquals(
                                "First message",
                                ((UiMessageRow) children.get(0)).message());

                assertEquals(
                                "Second message",
                                ((UiMessageRow) children.get(1)).message());
        }

        @Test
        void refreshUpdatesMessagesWithoutReplacingTabs() {

                UiMessageLogModel model = new UiMessageLogModel();

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(), model, FONT);

                var originalTabs = preview.tabs();

                var originalScroll = preview.scrollFor(Channel.HEROES);

                model.replace(
                                Channel.HEROES,
                                List.of(message("A hero arrived")));

                preview.refresh();

                assertSame(originalTabs, preview.tabs());

                assertSame(
                                originalScroll,
                                preview.scrollFor(Channel.HEROES));

                assertEquals(
                                1,
                                originalScroll.content().children().size());

                assertEquals(
                                "A hero arrived",
                                ((UiMessageRow) originalScroll
                                                .content()
                                                .children()
                                                .get(0)).message());
        }

        @Test
        void closeButtonClosesWindow() {

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(),
                                new UiMessageLogModel(),
                                FONT);

                preview.open();

                assertTrue(preview.window().isOpen());

                preview.window()
                                .closeButton()
                                .orElseThrow()
                                .activate();

                assertFalse(preview.window().isOpen());
        }

        @Test
        void navigationTargetsUseConfiguredCallback() {

                UiMessageLogModel model = new UiMessageLogModel();

                Entry positionMessage = new Entry(
                                "A citizen is under attack",
                                UiColor.rgb(255, 100, 100),
                                new WorldPosition(12, 24, 8),
                                -1);

                Entry entityMessage = new Entry(
                                "A hero needs attention",
                                UiColor.WHITE,
                                null,
                                42);

                model.replace(
                                Channel.COMBAT,
                                List.of(positionMessage, entityMessage));

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(),
                                model,
                                FONT);

                AtomicReference<Entry> selected = new AtomicReference<>();

                preview.setNavigationHandler(selected::set);

                preview.selectChannel(Channel.COMBAT);
                preview.open();

                var rows = preview
                                .scrollFor(Channel.COMBAT)
                                .content()
                                .children();

                UiMessageRow positionRow = (UiMessageRow) rows.get(0);

                UiMessageRow entityRow = (UiMessageRow) rows.get(1);

                assertTrue(positionRow.enabled());
                assertTrue(entityRow.enabled());

                assertEquals(
                                UiColor.rgb(255, 100, 100),
                                positionRow.textColor());

                positionRow.activate();

                assertSame(positionMessage, selected.get());

                assertEquals(
                                12,
                                selected.get().position().x());

                entityRow.activate();

                assertSame(entityMessage, selected.get());
                assertEquals(42, selected.get().entityId());
        }

        @Test
        void messagesWithoutNavigationTargetsRemainDisabled() {

                UiMessageLogModel model = new UiMessageLogModel();

                model.replace(
                                Channel.SYSTEM,
                                List.of(message("The game was saved")));

                UiMessagesWindowPreview preview = new UiMessagesWindowPreview(
                                new UiSystem(),
                                model,
                                FONT);

                AtomicReference<Entry> selected = new AtomicReference<>();

                preview.setNavigationHandler(selected::set);

                UiMessageRow row = (UiMessageRow) preview
                                .scrollFor(Channel.SYSTEM)
                                .content()
                                .children()
                                .get(0);

                assertFalse(row.enabled());
                assertFalse(row.canReceiveFocus());

                row.activate();

                assertNull(selected.get());
        }

}
