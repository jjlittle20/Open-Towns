package xaos.ui.components;

import java.util.Objects;

import xaos.ui.layout.UiInsets;
import xaos.ui.layout.UiSize;
import xaos.ui.rendering.UiSprite;
import xaos.ui.rendering.UiTextMetrics;

/**
 * Reusable display component for an item sprite
 * and its associated quantity.
 *
 * Can be used for inventories, material displays,
 * trading windows and other item-based interfaces.
 *
 * Does not depend on Towns gameplay classes.
 */
public final class UiItemCell extends UiButton {

    private final String itemId;

    private String itemName;

    private int quantity;

    private boolean nameVisible;
    private UiItemCellAppearance itemAppearance = UiItemCellAppearance.STANDARD;
    private Runnable action;

    public UiItemCell(
            String itemId,
            String itemName,
            UiSprite icon,
            int quantity,
            UiTextMetrics metrics) {

        super(
                Integer.toString(validateQuantity(quantity)),
                Objects.requireNonNull(icon, "icon"),
                Objects.requireNonNull(metrics, "metrics"));

        this.itemId = Objects.requireNonNull(
                itemId, "itemId");

        this.itemName = Objects.requireNonNull(
                itemName, "itemName");

        this.quantity = quantity;

        setMinimumSize(UiSize.ZERO);
        setPadding(UiInsets.all(4));
        setContentSpacing(4);
        setBackgroundVisible(false);

        setOnClick(() -> {

            if (action != null) {
                action.run();
            }
        });

        updateDisplay();
    }

    // ------------------------------------------------------------
    // Item identity
    // ------------------------------------------------------------

    public String itemId() {
        return itemId;
    }

    public String itemName() {
        return itemName;
    }

    public void setItemName(String itemName) {

        this.itemName = Objects.requireNonNull(
                itemName, "itemName");

        updateDisplay();
    }

    // ------------------------------------------------------------
    // Quantity
    // ------------------------------------------------------------

    public int quantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {

        validateQuantity(quantity);

        if (this.quantity != quantity) {

            this.quantity = quantity;

            updateDisplay();
        }
    }

    private static int validateQuantity(int quantity) {

        if (quantity < 0) {

            throw new IllegalArgumentException(
                    "Quantity cannot be negative");
        }

        return quantity;
    }

    // ------------------------------------------------------------
    // Display options
    // ------------------------------------------------------------
    /**
     * Returns the requested item presentation.
     */
    public UiItemCellAppearance itemAppearance() {

        return itemAppearance;
    }

    /**
     * Changes the item presentation without changing
     * its identity, quantity or interaction behaviour.
     */
    public void setItemAppearance(
            UiItemCellAppearance appearance) {

        UiItemCellAppearance next = Objects.requireNonNull(
                appearance, "appearance");

        if (itemAppearance != next) {

            itemAppearance = next;

            updateDisplay();

            invalidateLayout();
        }
    }

    public boolean nameVisible() {
        return nameVisible;
    }

    public void setNameVisible(boolean visible) {

        if (nameVisible != visible) {

            nameVisible = visible;

            updateDisplay();
        }
    }

    private void updateDisplay() {

        String quantityText = Integer.toString(quantity);

        if (itemAppearance == UiItemCellAppearance.OVERLAY) {

            setText(quantityText);

        } else {

            setText(nameVisible
                    ? itemName + " (" + quantityText + ")"
                    : quantityText);
        }

        setTooltip(itemName + "\n" + quantityText);
    }

    // ------------------------------------------------------------
    // Optional interaction
    // ------------------------------------------------------------

    public boolean interactive() {
        return action != null;
    }

    public void setAction(Runnable action) {
        this.action = action;
    }

    @Override
    public boolean canReceiveFocus() {

        return interactive()
                && super.canReceiveFocus();
    }

    @Override
    public void activate() {

        if (interactive()) {
            super.activate();
        }
    }
}