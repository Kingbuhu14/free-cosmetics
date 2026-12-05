package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public class CosmeticsScreen extends Screen {
    private static int tab = 0;
    private static final int[] page = new int[Wardrobe.SLOTS.length];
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
        int tabWidth = (width - 12) / Wardrobe.SLOTS.length;
        for (int i = 0; i < Wardrobe.SLOTS.length; i++) {
            int slot = i;
            button(Wardrobe.SLOTS[i], 6 + i * tabWidth, 22, tabWidth - 2, tab != i, () -> tab = slot);
        }
        listWidth = (int) (width * 0.58f);
        int itemWidth = (listWidth - 8) / 2;
        int rows = Math.max(1, (height - 46 - 54) / 22);
        List<Wardrobe.Item> items = Wardrobe.ITEMS.get(tab);
        pages = Math.max(1, (items.size() + rows * 2 - 1) / (rows * 2));
        page[tab] = Math.min(page[tab], pages - 1);
        int first = page[tab] * rows * 2;
        for (int i = first; i < Math.min(items.size(), first + rows * 2); i++) {
            int item = i, n = i - first;
            String mark = Wardrobe.selected[tab] == i ? "§a✔ " : "";
            button(mark + items.get(i).name(), 6 + (n % 2) * (itemWidth + 2), 46 + (n / 2) * 22, itemWidth, true, () -> {
                Wardrobe.selected[tab] = item;
                Wardrobe.save();
            });
        }
        int y = height - 50;
        button("<", 6, y, 24, page[tab] > 0, () -> page[tab]--);
        button(">", 32, y, 24, page[tab] < pages - 1, () -> page[tab]++);
        button("▲ Höher", 62, y, 56, Wardrobe.height[tab] < 12, () -> move(1));
        button("▼ Tiefer", 120, y, 56, Wardrobe.height[tab] > -12, () -> move(-1));
        button("Reset", 178, y, 40, Wardrobe.height[tab] != 0, () -> move(-Wardrobe.height[tab]));
        addRenderableWidget(Button.builder(Component.literal("Fertig"), btn -> onClose())
                .pos(width / 2 - 60, height - 24).size(120, 20).build());
        addRenderableWidget(new PreviewWidget(listWidth + 10, 46, width - listWidth - 16, height - 76));
    }

    private void move(int by) {
        Wardrobe.height[tab] += by;
        Wardrobe.save();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(listWidth + 10, 46, width - 6, height - 30, 0xAA10131C);
        graphics.outline(listWidth + 10, 46, width - listWidth - 16, height - 76, 0xFF4FD1C5);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, Component.literal("§l✦ FREE COSMETICS ✦"), width / 2, 8, 0xFFFFFFFF);
        graphics.text(font, "Seite " + (page[tab] + 1) + "/" + pages + "   Höhe: " + Wardrobe.height[tab], 6, height - 62, 0xFFCCCCCC);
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
