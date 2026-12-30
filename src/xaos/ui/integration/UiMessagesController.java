
package xaos.ui.integration;

import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntFunction;

import xaos.ui.core.UiSystem;
import xaos.ui.rendering.UiTextMetrics;

import xaos.ui.integration.UiMessageLogModel.Channel;
import xaos.ui.integration.UiMessageLogModel.Entry;
import xaos.ui.integration.UiMessageLogModel.WorldPosition;

/**
 * Coordinates the modern Messages window.
 *
 * Reads legacy message data through an adapter,
 * but does not depend on Game or World.
 *
 * The gameplay integration layer supplies
 * entity lookup and camera navigation.
 */
public final class UiMessagesController {

    private final UiSystem ui;
    private final UiMessageLogModel model;
    private final UiLegacyMessagesReader reader;
    private final UiMessagesWindowPreview preview;

    private final IntFunction<WorldPosition> entityPosition;
    private final Consumer<WorldPosition> navigateWorld;

    /**
     * Production constructor.
     */
    public UiMessagesController(
            UiSystem ui,
            UiTextMetrics metrics,
            IntFunction<WorldPosition> entityPosition,
            Consumer<WorldPosition> navigateWorld) {

        this(
                ui,
                metrics,
                UiLegacyMessagesReader.forGame(),
                entityPosition,
                navigateWorld);
    }

    /**
     * Injectable constructor for isolated tests.
     */
    UiMessagesController(
            UiSystem ui,
            UiTextMetrics metrics,
            UiLegacyMessagesReader reader,
            IntFunction<WorldPosition> entityPosition,
            Consumer<WorldPosition> navigateWorld) {

        this.ui = Objects.requireNonNull(ui);
        this.reader = Objects.requireNonNull(reader);

        this.entityPosition = Objects.requireNonNull(entityPosition);

        this.navigateWorld = Objects.requireNonNull(navigateWorld);

        model = new UiMessageLogModel();

        preview = new UiMessagesWindowPreview(
                ui,
                model,
                Objects.requireNonNull(metrics));

        preview.setNavigationHandler(this::navigateTo);
    }

    /**
     * Open the requested message channel.
     *
     * Always read current game messages first.
     */
    public void open(Channel channel) {

        Objects.requireNonNull(channel);

        reader.refresh(model);
        preview.refresh();

        preview.selectChannel(channel);
        preview.open();
    }

    public void close() {

        if (!preview.window().isOpen()) {
            return;
        }

        ui.cancelInput();
        preview.close();
    }

    public boolean isOpen() {
        return preview.window().isOpen();
    }

    /**
     * Refresh an open window only when its
     * message history has changed.
     *
     * Avoids rebuilding rows unnecessarily.
     */
    public void refreshIfOpen() {

        if (!isOpen()) {
            return;
        }

        EnumMap<Channel, List<Entry>> previous = new EnumMap<>(Channel.class);

        for (Channel channel : Channel.values()) {
            previous.put(
                    channel,
                    model.messages(channel));
        }

        reader.refresh(model);

        for (Channel channel : Channel.values()) {

            if (!previous.get(channel).equals(
                    model.messages(channel))) {

                preview.refresh();
                return;
            }
        }
    }

    /**
     * Called when leaving gameplay.
     */
    public void leaveGameplay() {
        close();
    }

    /**
     * Navigate to the message target.
     *
     * Entity positions take priority because
     * creatures can move after a message
     * was originally created.
     */
    private void navigateTo(Entry entry) {

        WorldPosition target = null;

        if (entry.entityId() >= 0) {
            target = entityPosition.apply(
                    entry.entityId());
        }

        // Entity missing or position invalid:
        // use the message's saved location.
        if (target == null || target.x() < 0) {
            target = entry.position();
        }

        if (target == null || target.x() < 0) {
            return;
        }

        navigateWorld.accept(target);

        // Match the original panel's behaviour:
        // close after successful navigation.
        close();
    }

    UiMessagesWindowPreview preview() {
        return preview;
    }
}
