
package xaos.ui.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import xaos.ui.components.UiMessageRow;
import xaos.ui.core.UiSystem;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiTextMetrics;
import xaos.ui.integration.UiLegacyMessagesReader.LegacyMessage;
import xaos.ui.integration.UiMessageLogModel.Channel;
import xaos.ui.integration.UiMessageLogModel.WorldPosition;
import xaos.utils.ColorGL;
import xaos.utils.Point3DShort;

class UiMessagesControllerTest {

    private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

    private static LegacyMessage message(String text) {
        return new LegacyMessage(
                text,
                ColorGL.WHITE,
                null,
                -1);
    }

    @Test
    void openingLoadsMessagesAndSelectsChannel() {

        Map<Integer, List<LegacyMessage>> source = new HashMap<>();

        source.put(
                3,
                List.of(message("Game started")));

        UiLegacyMessagesReader reader = new UiLegacyMessagesReader(
                type -> source.getOrDefault(
                        type, List.of()));

        UiMessagesController controller = new UiMessagesController(
                new UiSystem(),
                FONT,
                reader,
                id -> null,
                position -> {
                });

        assertFalse(controller.isOpen());

        controller.open(Channel.SYSTEM);

        assertTrue(controller.isOpen());

        assertEquals(
                Channel.SYSTEM,
                controller.preview().selectedChannel());

        UiMessageRow row = (UiMessageRow) controller
                .preview()
                .scrollFor(Channel.SYSTEM)
                .content()
                .children()
                .get(0);

        assertEquals("Game started", row.message());
    }

    @Test
    void unchangedMessagesDoNotRebuildRows() {

        UiLegacyMessagesReader reader = new UiLegacyMessagesReader(
                type -> type == 3
                        ? List.of(message("Hello"))
                        : List.of());

        UiMessagesController controller = new UiMessagesController(
                new UiSystem(),
                FONT,
                reader,
                id -> null,
                position -> {
                });

        controller.open(Channel.SYSTEM);

        var originalRow = controller
                .preview()
                .scrollFor(Channel.SYSTEM)
                .content()
                .children()
                .get(0);

        controller.refreshIfOpen();

        assertSame(
                originalRow,
                controller.preview()
                        .scrollFor(Channel.SYSTEM)
                        .content()
                        .children()
                        .get(0));
    }

    @Test
    void refreshDisplaysNewMessages() {

        Map<Integer, List<LegacyMessage>> source = new HashMap<>();

        source.put(
                3,
                List.of(message("First")));

        UiLegacyMessagesReader reader = new UiLegacyMessagesReader(
                type -> source.getOrDefault(
                        type, List.of()));

        UiMessagesController controller = new UiMessagesController(
                new UiSystem(),
                FONT,
                reader,
                id -> null,
                position -> {
                });

        controller.open(Channel.SYSTEM);

        source.put(
                3,
                List.of(
                        message("First"),
                        message("Second")));

        controller.refreshIfOpen();

        var rows = controller
                .preview()
                .scrollFor(Channel.SYSTEM)
                .content()
                .children();

        assertEquals(2, rows.size());

        assertEquals(
                "Second",
                ((UiMessageRow) rows.get(1)).message());
    }

    @Test
    void navigationPrefersCurrentEntityPosition() {

        Point3DShort saved = new Point3DShort(
                (short) 10,
                (short) 20,
                (short) 5);

        UiLegacyMessagesReader reader = new UiLegacyMessagesReader(
                type -> type == 1
                        ? List.of(new LegacyMessage(
                                "Citizen attacked",
                                ColorGL.WHITE,
                                saved,
                                42))
                        : List.of());

        AtomicReference<WorldPosition> destination = new AtomicReference<>();

        UiMessagesController controller = new UiMessagesController(
                new UiSystem(),
                FONT,
                reader,

                // The citizen has moved.
                id -> id == 42
                        ? new WorldPosition(
                                50, 60, 7)
                        : null,

                destination::set);

        controller.open(Channel.COMBAT);

        UiMessageRow row = (UiMessageRow) controller
                .preview()
                .scrollFor(Channel.COMBAT)
                .content()
                .children()
                .get(0);

        row.activate();

        assertEquals(
                new WorldPosition(50, 60, 7),
                destination.get());

        assertFalse(controller.isOpen());
    }

    @Test
    void navigationFallsBackToSavedPosition() {

        Point3DShort saved = new Point3DShort(
                (short) 12,
                (short) 24,
                (short) 8);

        UiLegacyMessagesReader reader = new UiLegacyMessagesReader(
                type -> type == 1
                        ? List.of(new LegacyMessage(
                                "Creature no longer exists",
                                ColorGL.WHITE,
                                saved,
                                99))
                        : List.of());

        AtomicReference<WorldPosition> destination = new AtomicReference<>();

        UiMessagesController controller = new UiMessagesController(
                new UiSystem(),
                FONT,
                reader,
                id -> null,
                destination::set);

        controller.open(Channel.COMBAT);

        UiMessageRow row = (UiMessageRow) controller
                .preview()
                .scrollFor(Channel.COMBAT)
                .content()
                .children()
                .get(0);

        row.activate();

        assertEquals(
                new WorldPosition(12, 24, 8),
                destination.get());

        assertFalse(controller.isOpen());
    }

    @Test
    void leavingGameplayClosesMessagesWindow() {

        UiMessagesController controller = new UiMessagesController(
                new UiSystem(),
                FONT,
                new UiLegacyMessagesReader(
                        type -> List.of()),
                id -> null,
                position -> {
                });

        controller.open(Channel.ANNOUNCEMENTS);

        assertTrue(controller.isOpen());

        controller.leaveGameplay();

        assertFalse(controller.isOpen());
    }
}
