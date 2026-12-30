package xaos.ui.layout;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import xaos.ui.core.UiContainer;

class UiDistributedLayoutTest {

    private static UiContainer container(
            UiDistributedLayout layout,
            int count) {

        UiContainer container = new UiContainer();

        container.setLayoutStrategy(layout);

        for (int i = 0; i < count; i++) {

            UiContainer child = new UiContainer();

            child.setPreferredSize(
                    new UiSize(40, 40));

            container.add(child);
        }

        return container;
    }

    @Test
    void distributesChildrenHorizontally() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                3);

        container.layout(
                new UiRect(0, 0, 300, 40));

        assertEquals(
                new UiRect(30, 0, 40, 40),
                container.children().get(0).bounds());

        assertEquals(
                new UiRect(130, 0, 40, 40),
                container.children().get(1).bounds());

        assertEquals(
                new UiRect(230, 0, 40, 40),
                container.children().get(2).bounds());
    }

    @Test
    void distributesChildrenVertically() {

        var container = container(
                UiDistributedLayout.VERTICAL,
                3);

        container.layout(
                new UiRect(0, 0, 40, 300));

        assertEquals(
                new UiRect(0, 30, 40, 40),
                container.children().get(0).bounds());

        assertEquals(
                new UiRect(0, 130, 40, 40),
                container.children().get(1).bounds());

        assertEquals(
                new UiRect(0, 230, 40, 40),
                container.children().get(2).bounds());
    }

    @Test
    void redistributesChildrenWhenResized() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                3);

        container.layout(
                new UiRect(0, 0, 300, 40));

        container.layout(
                new UiRect(0, 0, 600, 40));

        assertEquals(
                new UiRect(80, 0, 40, 40),
                container.children().get(0).bounds());

        assertEquals(
                new UiRect(280, 0, 40, 40),
                container.children().get(1).bounds());

        assertEquals(
                new UiRect(480, 0, 40, 40),
                container.children().get(2).bounds());
    }

    @Test
    void centresSingleChild() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                1);

        container.layout(
                new UiRect(0, 0, 200, 100));

        assertEquals(
                new UiRect(80, 30, 40, 40),
                container.children().get(0).bounds());
    }

    @Test
    void respectsPadding() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                2);

        container.setPadding(UiInsets.all(10));

        container.layout(
                new UiRect(0, 0, 220, 60));

        assertEquals(
                new UiRect(40, 10, 40, 40),
                container.children().get(0).bounds());

        assertEquals(
                new UiRect(140, 10, 40, 40),
                container.children().get(1).bounds());
    }

    @Test
    void respectsMinimumSpacing() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                3);

        container.setSpacing(10);

        container.layout(
                new UiRect(0, 0, 140, 40));

        assertEquals(
                0,
                container.children().get(0).bounds().x());

        assertEquals(
                50,
                container.children().get(1).bounds().x());

        assertEquals(
                100,
                container.children().get(2).bounds().x());
    }

    @Test
    void measuresRequiredSpace() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                3);

        container.setSpacing(10);
        container.setPadding(UiInsets.all(5));

        assertEquals(
                new UiSize(150, 50),
                container.measure(
                        new UiSize(600, 100)));
    }

    @Test
    void ignoresHiddenChildren() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                3);

        container.children().get(1)
                .setVisible(false);

        container.layout(
                new UiRect(0, 0, 200, 40));

        assertEquals(
                new UiRect(30, 0, 40, 40),
                container.children().get(0).bounds());

        assertEquals(
                0,
                container.children().get(1)
                        .bounds().width());

        assertEquals(
                new UiRect(130, 0, 40, 40),
                container.children().get(2).bounds());
    }

    @Test
    void respectsContainerPosition() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                1);

        container.layout(
                new UiRect(100, 50, 200, 100));

        assertEquals(
                new UiRect(180, 80, 40, 40),
                container.children().get(0).bounds());
    }

    @Test
    void handlesEmptyContainer() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                0);

        assertDoesNotThrow(() -> container.layout(
                new UiRect(0, 0, 300, 100)));
    }

    @Test
    void preservesChildSizeWhenSpaceIsInsufficient() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                3);

        container.layout(
                new UiRect(0, 0, 80, 40));

        assertEquals(
                40,
                container.children().get(0)
                        .bounds().width());

        assertEquals(
                40,
                container.children().get(2)
                        .bounds().width());

        assertEquals(
                80,
                container.children().get(2)
                        .bounds().x());
    }

    @Test
    void distributesUnequalChildSizes() {

        var container = container(
                UiDistributedLayout.HORIZONTAL,
                2);

        container.children().get(1)
                .setPreferredSize(
                        new UiSize(80, 40));

        container.layout(
                new UiRect(0, 0, 200, 40));

        assertEquals(
                new UiRect(20, 0, 40, 40),
                container.children().get(0).bounds());

        assertEquals(
                new UiRect(100, 0, 80, 40),
                container.children().get(1).bounds());
    }
}