
package xaos.panels.menus;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MenuMessagesXmlTest {

    @TempDir
    Path tempDir;

    private static MenuManager loadMessages()
            throws Exception {

        URL resource = MenuMessagesXmlTest.class
                .getClassLoader()
                .getResource("data/menus/messages/root.xml");

        assertNotNull(
                resource,
                "Missing Messages XML definition");

        MenuManager manager = new MenuManager();

        manager.registerMenu(
                Path.of(resource.toURI()).toFile());

        return manager;
    }

    private static MenuTabsDefinition tabs(
            MenuManager manager) {

        MenuDefinition menu = manager.requireMenu(
                "game.messages.root");

        assertEquals(1, menu.getContent().size());

        return assertInstanceOf(
                MenuTabsDefinition.class,
                menu.getContent().get(0));
    }

    @Test
    void messagesWindowDefinesFourChannels()
            throws Exception {

        MenuManager manager = loadMessages();

        MenuDefinition menu = manager.requireMenu(
                "game.messages.root");

        assertEquals("Messages", menu.getTitle());

        MenuTabsDefinition group = tabs(manager);

        assertEquals(
                "game.messages.tabs",
                group.getId());

        assertEquals(
                MenuTabsDefinition.Placement.TOP,
                group.getPlacement());

        assertEquals(
                List.of(
                        "game.messages.announcements",
                        "game.messages.combat",
                        "game.messages.heroes",
                        "game.messages.system"),
                group.getTabs()
                        .stream()
                        .map(MenuTabDefinition::getId)
                        .toList());

        assertEquals(
                List.of(
                        "Announcements",
                        "Combat",
                        "Heroes",
                        "System"),
                group.getTabs()
                        .stream()
                        .map(MenuTabDefinition::getTitle)
                        .toList());

        // Message content comes from Java,
        // not static XML items.
        for (MenuTabDefinition tab : group.getTabs()) {
            assertTrue(tab.getItems().isEmpty());
        }

        assertDoesNotThrow(
                () -> manager.validateMenuTree(
                        "game.messages.root"));
    }

    @Test
    void modCanExtendMessagesTabDefinition()
            throws Exception {

        MenuManager manager = loadMessages();

        Path extension = tempDir.resolve(
                "messages-extension.xml");

        Files.writeString(extension, """
                <menu-extension
                    id="examplemod:messages-extension"
                    targetMenu="game.messages.root">

                    <tab
                        id="examplemod:events"
                        targetTabs="game.messages.tabs"
                        title="Mod Events"
                        after="game.messages.system">

                        <item
                            id="examplemod:events-info"
                            type="text"
                            title="Mod event history" />

                    </tab>

                </menu-extension>
                """);

        manager.applyExtension(
                extension.toFile());

        MenuTabsDefinition group = tabs(manager);

        assertEquals(
                List.of(
                        "game.messages.announcements",
                        "game.messages.combat",
                        "game.messages.heroes",
                        "game.messages.system",
                        "examplemod:events"),
                group.getTabs()
                        .stream()
                        .map(MenuTabDefinition::getId)
                        .toList());

        assertEquals(
                "Mod Events",
                group.getTabs().get(4).getTitle());

        assertDoesNotThrow(
                () -> manager.validateMenuTree(
                        "game.messages.root"));
    }
}
