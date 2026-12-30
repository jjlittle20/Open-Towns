package xaos.ui.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import xaos.ui.core.UiContainer;
import xaos.ui.core.UiElement;

/**
 * Distributes visible children evenly along an axis,
 * retaining their measured dimensions.
 *
 * Each child receives an equal share of the remaining
 * space around its preferred dimensions.
 *
 * Suitable for toolbars, category tabs and navigation
 * controls.
 */
public final class UiDistributedLayout implements UiLayout {

    public static final UiDistributedLayout HORIZONTAL = new UiDistributedLayout(false);

    public static final UiDistributedLayout VERTICAL = new UiDistributedLayout(true);

    private final boolean vertical;

    private UiDistributedLayout(boolean vertical) {

        this.vertical = vertical;
    }

    @Override
    public UiSize measure(
            UiContainer container,
            UiSize available) {

        Objects.requireNonNull(container, "container");
        Objects.requireNonNull(available, "available");

        UiInsets padding = container.padding();

        UiSize inner = new UiSize(
                Math.max(
                        0,
                        available.width()
                                - padding.horizontal()),
                Math.max(
                        0,
                        available.height()
                                - padding.vertical()));

        int primary = 0;
        int secondary = 0;
        int count = 0;

        for (UiElement child : container.children()) {

            if (!child.visible()) {
                continue;
            }

            UiSize desired = child.measure(inner);

            primary += primarySize(desired);

            secondary = Math.max(
                    secondary,
                    secondarySize(desired));

            count++;
        }

        primary += Math.max(0, count - 1)
                * container.spacing();

        int width = vertical
                ? secondary
                : primary;

        int height = vertical
                ? primary
                : secondary;

        return new UiSize(
                Math.max(
                        container.minimumSize().width(),
                        Math.max(
                                container.preferredSize().width(),
                                width + padding.horizontal())),

                Math.max(
                        container.minimumSize().height(),
                        Math.max(
                                container.preferredSize().height(),
                                height + padding.vertical())));
    }

    @Override
    public void layout(
            UiContainer container,
            UiRect bounds) {

        Objects.requireNonNull(container, "container");
        Objects.requireNonNull(bounds, "bounds");

        UiInsets padding = container.padding();

        int innerX = bounds.x() + padding.left();
        int innerY = bounds.y() + padding.top();

        int innerWidth = Math.max(
                0,
                bounds.width() - padding.horizontal());

        int innerHeight = Math.max(
                0,
                bounds.height() - padding.vertical());

        UiSize available = new UiSize(
                innerWidth,
                innerHeight);

        List<UiElement> children = new ArrayList<>();
        List<UiSize> sizes = new ArrayList<>();

        int usedPrimary = 0;

        for (UiElement child : container.children()) {

            if (!child.visible()) {

                child.layout(new UiRect(
                        innerX,
                        innerY,
                        0,
                        0));

                continue;
            }

            UiSize desired = child.measure(available);

            children.add(child);
            sizes.add(desired);

            usedPrimary += primarySize(desired);
        }

        int count = children.size();

        if (count == 0) {
            return;
        }

        int spacing = container.spacing();

        usedPrimary += (count - 1) * spacing;

        int primaryAvailable = vertical
                ? innerHeight
                : innerWidth;

        int secondaryAvailable = vertical
                ? innerWidth
                : innerHeight;

        int remaining = Math.max(
                0,
                primaryAvailable - usedPrimary);

        int cursor = 0;

        for (int i = 0; i < count; i++) {

            UiElement child = children.get(i);
            UiSize desired = sizes.get(i);

            int childPrimary = primarySize(desired);
            int childSecondary = secondarySize(desired);

            // Distribute spare space around each child.
            int distributedOffset = (int) (((2L * i + 1) * remaining)
                    / (2L * count));

            int primaryPosition = cursor + distributedOffset;

            int secondaryPosition = Math.max(
                    0,
                    (secondaryAvailable
                            - childSecondary) / 2);

            int x = vertical
                    ? innerX + secondaryPosition
                    : innerX + primaryPosition;

            int y = vertical
                    ? innerY + primaryPosition
                    : innerY + secondaryPosition;

            child.layout(new UiRect(
                    x,
                    y,
                    desired.width(),
                    desired.height()));

            cursor += childPrimary + spacing;
        }
    }

    private int primarySize(UiSize size) {

        return vertical
                ? size.height()
                : size.width();
    }

    private int secondarySize(UiSize size) {

        return vertical
                ? size.width()
                : size.height();
    }
}