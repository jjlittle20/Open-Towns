
package xaos.ui.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import xaos.ui.layout.UiInsets;
import xaos.ui.layout.UiSize;
import xaos.ui.layout.UiSizePolicy;
import xaos.ui.rendering.UiColor;
import xaos.ui.rendering.UiTextMetrics;

/**
 * A reusable, wrapped and optionally clickable
 * message row.
 *
 * Inherits the framework's existing mouse,
 * keyboard focus and activation behaviour.
 *
 * Does not depend on Game, World or OpenGL.
 */
public final class UiMessageRow extends UiButton {

    private final String message;
    private final UiColor textColor;
    private final UiTextMetrics metrics;

    public UiMessageRow(
            String message,
            UiColor textColor,
            UiTextMetrics metrics,
            Runnable onClick) {

        super("", Objects.requireNonNull(metrics));

        this.message = Objects.requireNonNull(message);
        this.textColor = Objects.requireNonNull(textColor);
        this.metrics = metrics;

        setPadding(new UiInsets(4, 8, 4, 8));
        setMinimumSize(UiSize.ZERO);
        setBackgroundVisible(false);

        setHorizontalSizePolicy(UiSizePolicy.FILL);

        // Only messages with an action should
        // receive mouse clicks or keyboard focus.
        if (onClick != null) {
            setOnClick(onClick);
            setTooltip("Jump to message location");
        } else {
            setEnabled(false);
        }
    }

    public String message() {
        return message;
    }

    public UiColor textColor() {
        return textColor;
    }

    public int lineHeight() {
        return Math.max(
                1,
                metrics.measure("Ag").height());
    }

    /**
     * Wrap text to fit the row's total width,
     * including padding.
     *
     * Supports explicit newlines and long words.
     */
    public List<String> wrappedLines(int totalWidth) {

        int availableWidth = Math.max(
                1,
                totalWidth - padding().horizontal());

        List<String> result = new ArrayList<>();

        String[] paragraphs = message.split("\\R", -1);

        for (String paragraph : paragraphs) {

            if (paragraph.isBlank()) {
                result.add("");
                continue;
            }

            String current = "";

            for (String word : paragraph.strip().split("\\s+")) {

                if (!current.isEmpty()) {

                    String candidate = current + " " + word;

                    if (fits(candidate, availableWidth)) {
                        current = candidate;
                        continue;
                    }

                    result.add(current);
                    current = "";
                }

                // Words wider than the available
                // area must be broken into pieces.
                String remaining = word;

                while (!remaining.isEmpty()
                        && !fits(remaining, availableWidth)) {

                    int length = longestPrefix(
                            remaining, availableWidth);

                    result.add(remaining.substring(0, length));

                    remaining = remaining.substring(length);
                }

                current = remaining;
            }

            if (!current.isEmpty()) {
                result.add(current);
            }
        }

        return List.copyOf(result);
    }

    private boolean fits(String text, int maxWidth) {

        return metrics.measure(text).width() <= maxWidth;
    }

    /**
     * Finds the longest prefix fitting a width.
     * Always consumes at least one code point,
     * even if a single character is oversized.
     */
    private int longestPrefix(String text, int maxWidth) {

        int best = 0;
        int offset = 0;

        while (offset < text.length()) {

            int next = offset + Character.charCount(
                    text.codePointAt(offset));

            if (best > 0
                    && !fits(text.substring(0, next), maxWidth)) {
                break;
            }

            best = next;
            offset = next;
        }

        return best;
    }

    @Override
    public UiSize measure(UiSize available) {

        Objects.requireNonNull(available);

        if (!visible()) {
            return UiSize.ZERO;
        }

        int width = Math.max(0, available.width());

        int height = wrappedLines(width).size()
                * lineHeight()
                + padding().vertical();

        return new UiSize(
                width,
                Math.max(minimumSize().height(), height));
    }
}
