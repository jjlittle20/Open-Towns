
package xaos.ui.components;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiColor;
import xaos.ui.rendering.UiTextMetrics;

class UiMessageRowTest {

    private static final UiTextMetrics FONT = text -> new UiSize(text.length() * 7, 16);

    @Test
    void wrapsLongMessagesAtWordBoundaries() {

        UiMessageRow row = new UiMessageRow(
                "A caravan has arrived near town",
                UiColor.WHITE,
                FONT,
                null);

        // 11 characters of text space,
        // plus 16 units of horizontal padding.
        assertEquals(
                List.of(
                        "A caravan",
                        "has arrived",
                        "near town"),
                row.wrappedLines(93));
    }

    @Test
    void breaksWordsThatExceedAvailableWidth() {

        UiMessageRow row = new UiMessageRow(
                "ABCDEFGHIJ",
                UiColor.WHITE,
                FONT,
                null);

        assertEquals(
                List.of("ABCD", "EFGH", "IJ"),
                row.wrappedLines(44));
    }

    @Test
    void preservesExplicitLineBreaks() {

        UiMessageRow row = new UiMessageRow(
                "First line\nSecond line",
                UiColor.WHITE,
                FONT,
                null);

        assertEquals(
                List.of("First line", "Second line"),
                row.wrappedLines(300));
    }

    @Test
    void rowHeightIncreasesWhenTextWraps() {

        UiMessageRow row = new UiMessageRow(
                "First line followed by another line",
                UiColor.WHITE,
                FONT,
                null);

        int wide = row.measure(
                new UiSize(400, 500)).height();

        int narrow = row.measure(
                new UiSize(100, 500)).height();

        assertTrue(narrow > wide);
    }

    @Test
    void clickableMessageExecutesCallback() {

        AtomicInteger clicks = new AtomicInteger();

        UiMessageRow row = new UiMessageRow(
                "Citizen under attack",
                UiColor.WHITE,
                FONT,
                clicks::incrementAndGet);

        assertTrue(row.enabled());
        assertTrue(row.canReceiveFocus());

        row.activate();

        assertEquals(1, clicks.get());
    }

    @Test
    void ordinaryMessageCannotBeActivated() {

        UiMessageRow row = new UiMessageRow(
                "A new day begins",
                UiColor.WHITE,
                FONT,
                null);

        assertFalse(row.enabled());
        assertFalse(row.canReceiveFocus());
    }

    @Test
    void preservesMessageColour() {

        UiColor red = UiColor.rgb(220, 50, 40);

        UiMessageRow row = new UiMessageRow(
                "Danger!",
                red,
                FONT,
                null);

        assertEquals(red, row.textColor());
    }
}
