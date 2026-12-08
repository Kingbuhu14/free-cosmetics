package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class CosmeticsScreen extends Screen {
    private static int tab = 0;
    public static boolean pickerOpen = false;
    private static final int[] page = new int[Wardrobe.SLOTS.length + 2];
    private final Screen parent;
    private int pages = 1, listWidth;

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Cosmetics"));
        this.parent = parent;
    }

    private void button(String text, int x, int y, int w, boolean active, Runnable action) {
        Button b = Button.builder(Component.literal(text), btn -> {
            action.run();
            rebuildWidgets();
        }).pos(x, y).size(w, 20).build();
        b.active = active;
        addRenderableWidget(b);
    }

    @Override
    protected void init() {
        int favTab = Wardrobe.SLOTS.length, outfitTab = favTab + 1;
        int tabWidth = (width - 12) / (outfitTab + 1);
        for (int i = 0; i < Wardrobe.SLOTS.length; i++) {
            int slot = i;
            button(Wardrobe.SLOTS[i], 6 + i * tabWidth, 22, tabWidth - 2, tab != i, () -> tab = slot);
        }
        button("Favs", 6 + favTab * tabWidth, 22, tabWidth - 2, tab != favTab, () -> tab = favTab);
        button("Outfits", 6 + outfitTab * tabWidth, 22, tabWidth - 2, tab != outfitTab, () -> tab = outfitTab);
        listWidth = (int) (width * 0.62f);
        // Online: share your outfit and see other players' outfits
        String online = !Sync.available() ? "Online: soon" : Sync.enabled() ? "Online: \u00a7aOn" : "Online: Off";
        Button toggle = Button.builder(Component.literal(online), btn -> {
            Sync.toggle();
            rebuildWidgets();
        }).pos(width - 86, 2).size(80, 18).build();
        toggle.active = Sync.available();
        toggle.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
                "On: your player ID and outfit are sent to the cosmetics service, and you see other players' outfits.")));
        addRenderableWidget(toggle);
        if (tab == outfitTab) {
            int w = (listWidth - 6) / 3 - 2;
            int h = Math.max(40, (height - 46 - 44) / 2 - 24);
            for (int i = 0; i < Outfits.COUNT; i++) {
                int index = i, x = 6 + (i % 3) * (w + 2), y = 46 + (i / 3) * (h + 24);
                addRenderableWidget(new OutfitCard(x, y, w, h, index));
                button("Save current", x, y + h + 1, w, true, () -> Outfits.store(index));
            }
            addRenderableWidget(Button.builder(Component.literal("Done"), btn -> onClose())
                    .pos(width - 66, height - 38).size(60, 20).build());
            addRenderableWidget(new PreviewWidget(listWidth + 6, 46, width - listWidth - 12, height - 90));
            cameraButtons();
            return;
        }
        boolean favs = tab == favTab;
        int cols = Math.max(2, (listWidth - 6) / 60);
        int cardWidth = (listWidth - 6) / cols - 2;
        int space = height - 118 - (!favs && pickerOpen ? 60 : 0);
        int rows = Math.max(1, space / 64);
        int cardHeight = Math.min(72, space / rows - 2);
        List<int[]> entries = new ArrayList<>();
        if (favs) entries = Favorites.list();
        else for (int i = 0; i < Wardrobe.ITEMS.get(tab).size(); i++) entries.add(new int[]{tab, i});
        int perPage = cols * rows;
        pages = Math.max(1, (entries.size() + perPage - 1) / perPage);
        page[tab] = Math.min(page[tab], pages - 1);
        int first = page[tab] * perPage;
        for (int i = first; i < Math.min(entries.size(), first + perPage); i++) {
            int slot = entries.get(i)[0], item = entries.get(i)[1], n = i - first;
            addRenderableWidget(new ItemCard(6 + (n % cols) * (cardWidth + 2), 46 + (n / cols) * (cardHeight + 2),
                    cardWidth, cardHeight, slot, item, () -> {
                Wardrobe.selected[slot] = item;
                Wardrobe.save();
            }, this::rebuildWidgets));
        }
        int y = height - 38;
        button("<", 6, y, 20, page[tab] > 0, () -> page[tab]--);
        button(">", 28, y, 20, page[tab] < pages - 1, () -> page[tab]++);
        int rx = 52;
        if (!favs) {
            for (int c = 0; c < Wardrobe.COLOR_NAMES.length; c++)
                addRenderableWidget(new ColorSwatch(6 + c * 18, height - 60, 16, tab, c, this::rebuildWidgets));
            addRenderableWidget(new CustomSwatch(6 + Wardrobe.COLOR_NAMES.length * 18, height - 60, 16, tab, this::rebuildWidgets));
            if (pickerOpen) addRenderableWidget(new ColorPicker(6, height - 130, tab));
            button("Up", 52, y, 34, true, () -> move(1));
            button("Down", 88, y, 40, true, () -> move(-1));
            button("Reset", 130, y, 40, true, () -> move(-Wardrobe.height[tab]));
            rx = 172;
        }
        button("Random", rx, y, 50, true, () -> {
            java.util.Random r = new java.util.Random();
            for (int i = 0; i < Wardrobe.SLOTS.length; i++) {
                int n = Wardrobe.ITEMS.get(i).size();
                Wardrobe.selected[i] = r.nextInt(3) == 0 ? 0 : r.nextInt(n);
                Wardrobe.color[i] = r.nextBoolean() ? 0 : 1 + r.nextInt(9);
            }
            Wardrobe.save();
        });
        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> onClose())
                .pos(width - 66, y).size(60, 20).build());
        addRenderableWidget(new PreviewWidget(listWidth + 6, 46, width - listWidth - 12, height - 90));
        cameraButtons();
    }

    /** Kamera: Z-Drehung, Zoom, zurücksetzen (Ziehen mit der Maus dreht um X und Y). */
    private void cameraButtons() {
        int x = listWidth + 10, y = height - 68;
        String[] label = {"⟲", "⟳", "+", "-", "⌂"};
        Runnable[] action = {() -> PreviewWidget.roll -= 10f, () -> PreviewWidget.roll += 10f,
                () -> PreviewWidget.zoom = Math.min(2.5f, PreviewWidget.zoom * 1.2f),
                () -> PreviewWidget.zoom = Math.max(0.6f, PreviewWidget.zoom / 1.2f), PreviewWidget::resetCamera};
        for (int i = 0; i < label.length; i++) {
            Runnable run = action[i];
            addRenderableWidget(Button.builder(Component.literal(label[i]), btn -> run.run())
                    .pos(x + i * 22, y).size(20, 18).build());
        }
    }

    private void move(int by) {
        Wardrobe.height[tab] = Wardrobe.clampH(tab, Wardrobe.height[tab] + by);
        Wardrobe.save();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(listWidth + 6, 46, width - 6, height - 44, 0xAA10131C);
        graphics.outline(listWidth + 6, 46, width - listWidth - 12, height - 76, 0xFF4FD1C5);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (Sync.enabled()) {
            String st = Sync.status();
            graphics.text(font, st.substring(0, Math.min(120, st.length())), 6, height - 12, 0xFFFFE45C);
        }
        graphics.centeredText(font, Component.literal("\u00a7lCosmeti\u00a76X"), width / 2, 8, 0xFFFFFFFF);
        if (tab < Wardrobe.SLOTS.length)
            graphics.text(font, "Page " + (page[tab] + 1) + "/" + pages + "   Height " + Wardrobe.height[tab], 6, height - 72, 0xFFCCCCCC);
        else if (tab == Wardrobe.SLOTS.length) {
            graphics.text(font, "Page " + (page[tab] + 1) + "/" + pages, 6, height - 72, 0xFFCCCCCC);
            if (Favorites.list().isEmpty())
                graphics.text(font, "No favorites yet. Click the heart on an item.", 10, 54, 0xFF999999);
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
