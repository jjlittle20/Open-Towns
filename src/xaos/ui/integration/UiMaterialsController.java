package xaos.ui.integration;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.LongSupplier;

import xaos.panels.menus.MenuDefinition;
import xaos.ui.core.UiSystem;
import xaos.ui.rendering.UiSprite;
import xaos.ui.rendering.UiTextMetrics;

/**
 * Coordinates the modern Materials window.
 *
 * Controls data refresh frequency and window lifecycle
 * independently of the gameplay rendering loop.
 */
public final class UiMaterialsController {

    private static final long REFRESH_INTERVAL_NANOS = 1_000_000_000L;

    private final UiSystem ui;

    private final UiMaterialsModel model;

    private final UiLegacyMaterialsReader reader;

    private final UiMaterialsWindowPreview preview;

    private final LongSupplier clock;

    private long lastRefresh;

    /**
     * Production constructor.
     */
    public UiMaterialsController(
            UiSystem ui,
            UiTextMetrics metrics,
            MenuDefinition definition,
            Function<String, UiSprite> spriteResolver,
            UiSprite fallbackSprite,
            Function<String, String> localize) {

        this(
                ui,
                metrics,
                definition,
                spriteResolver,
                fallbackSprite,
                localize,
                new UiLegacyMaterialsReader(),
                System::nanoTime);
    }

    /**
     * Injectable constructor for isolated tests.
     */
    UiMaterialsController(
            UiSystem ui,
            UiTextMetrics metrics,
            MenuDefinition definition,
            Function<String, UiSprite> spriteResolver,
            UiSprite fallbackSprite,
            Function<String, String> localize,
            UiLegacyMaterialsReader reader,
            LongSupplier clock) {

        this.ui = Objects.requireNonNull(ui);

        this.reader = Objects.requireNonNull(reader);

        this.clock = Objects.requireNonNull(clock);

        model = new UiMaterialsModel();

        preview = new UiMaterialsWindowPreview(
                ui,
                model,
                metrics,
                definition,
                localize);

        preview.setSpriteResolver(
                spriteResolver,
                fallbackSprite);
    }

    /**
     * Opens the Materials window with current quantities.
     */
    public void open() {

        reader.refresh(model);

        preview.open();

        lastRefresh = clock.getAsLong();
    }

    /**
     * Closes the Materials window.
     */
    public void close() {

        if (!isOpen()) {
            return;
        }

        ui.cancelInput();

        preview.close();
    }

    public boolean isOpen() {

        return preview.window().isOpen();
    }

    /**
     * Toggles the Materials window.
     */
    public void toggle() {

        if (isOpen()) {

            close();

        } else {

            open();
        }
    }

    /**
     * Refreshes an open window at a controlled interval.
     *
     * Safe to call from the gameplay update loop.
     */
    public void refreshIfOpen() {

        if (!isOpen()) {
            return;
        }

        long now = clock.getAsLong();

        if (now - lastRefresh < REFRESH_INTERVAL_NANOS) {
            return;
        }

        var previous = model.categories();

        reader.refresh(model);

        if (!previous.equals(model.categories())) {

            preview.refresh();
        }

        lastRefresh = clock.getAsLong();
    }

    /**
     * Releases gameplay-specific window state.
     */
    public void leaveGameplay() {

        close();

        model.clear();

        preview.refresh();
    }

    /**
     * Permanently removes this controller's window
     * from the UI runtime.
     *
     * Used when gameplay menu definitions are reloaded.
     */
    public void dispose() {

        leaveGameplay();

        ui.windows().unregister(preview.window());
    }

    // Package-private access for isolated tests.

    UiMaterialsWindowPreview preview() {

        return preview;
    }
}