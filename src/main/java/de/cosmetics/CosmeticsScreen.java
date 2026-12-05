package de.cosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private int tab = 0;

    public CosmeticsScreen() {
        super(Component.literal("Cosmetics"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        for (int i = 0; i < Wardrobe.SLOTS.size(); i++) {
            int slot = i;
            Button b = Button.builder(Component.literal(Wardrobe.SLOTS.get(i)), btn -> {
                tab = slot;
                rebuildWidgets();
            }).pos(left + i * 54, 32).size(52, 20).build();
            b.active = tab != i;
            addRenderableWidget(b);
        }
        for (int i = 0; i < Wardrobe.ITEMS[tab].length; i++) {
            int item = i;
            String mark = Wardrobe.selected[tab] == i ? "§a✔ " : "";
            addRenderableWidget(Button.builder(Component.literal(mark + Wardrobe.ITEMS[tab][i]), btn -> {
                Wardrobe.selected[tab] = item;
                Wardrobe.save();
                rebuildWidgets();
            }).pos(left, 60 + i * 22).size(160, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Fertig"), btn -> onClose())
                .pos(width / 2 - 60, height - 26).size(120, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, Component.literal("§l✦ FREE COSMETICS ✦"), width / 2, 12, 0xFFFFFFFF);

        int x1 = width / 2 + 20, x2 = width / 2 + 155, y1 = 32, y2 = height - 34;
        graphics.fill(x1, y1, x2, y2, 0xAA10131C);
        graphics.outline(x1, y1, x2 - x1, y2 - y1, 0xFF4FD1C5);
        graphics.centeredText(font, Component.literal("Vorschau"), (x1 + x2) / 2, y1 + 5, 0xFFAAAAAA);
        if (minecraft.player != null) {
            // Die Figur dreht sich leicht zur Maus
            int size = Math.max(25, (y2 - y1) / 4);
            InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x1 + 1, y1 + 16, x2 - 1, y2 - 1,
                    size, 0.0625f, mouseX, mouseY, minecraft.player);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false; // damit die Animationen weiterlaufen
    }
}
