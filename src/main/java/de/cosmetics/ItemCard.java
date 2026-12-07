package de.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Karte mit 3D-Vorschau eines einzelnen Cosmetics. */
public class ItemCard extends AbstractWidget {
    private final int slot, item;
    private final Runnable action, favChanged;

    public ItemCard(int x, int y, int w, int h, int slot, int item, Runnable action, Runnable favChanged) {
        super(x, y, w, h, Component.literal(Wardrobe.ITEMS.get(slot).get(item).name()));
        this.slot = slot;
        this.item = item;
        this.action = action;
        this.favChanged = favChanged;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean chosen = Wardrobe.selected[slot] == item;
        graphics.fill(getX(), getY(), getX() + width, getY() + height, isHovered() ? 0xCC2A3348 : 0xAA10131C);
        graphics.outline(getX(), getY(), width, height, chosen ? 0xFF55FF7F : isHovered() ? 0xFFFFFFFF : 0xFF3A4258);
        if (item > 0) {
            int[] selected = new int[Wardrobe.SLOTS.length];
            selected[slot] = item;
            Wardrobe.Look look = new Wardrobe.Look(selected, Wardrobe.color, new int[Wardrobe.SLOTS.length]);
            // Bildausschnitt je Tab: Drehung, Mitte, Höhe
            float[] view = switch (slot) {
                case Wardrobe.HATS -> new float[]{150, -9, 20};
                case Wardrobe.WINGS -> new float[]{180, 3, 36};
                case Wardrobe.FACE -> new float[]{165, -4, 13};
                case Wardrobe.BACK -> new float[]{25, 8, 28};
                case Wardrobe.AURA -> new float[]{160, 6, 46};
                case Wardrobe.SHOES -> new float[]{160, 20, 18};
                case Wardrobe.EXTRA -> new float[]{165, -6, 13};
                case Wardrobe.PETS -> {
                    // Eule schwebt, die anderen sitzen am Boden
                    boolean owl = Wardrobe.ITEMS.get(slot).get(item).type().equals("owl");
                    yield new float[]{185, owl ? -28 : -8f, owl ? 17 : 17};
                }
                default -> new float[]{170, -8, 36};
            };
            // 0 Grad zeigt die Vorderseite
            float rotation = slot == Wardrobe.WINGS || slot == Wardrobe.BACK ? 160 : view[0] - 150;
            PreviewState state = PreviewState.of(look, rotation,
                    getX() + 1, getY() + 1, width - 2, height - 13, view[1], view[2]);
            graphics.guiRenderState.addPicturesInPictureState(slot == Wardrobe.PETS ? state.asPet() : state);
        }
        if (item > 0) {
            boolean fav = Favorites.has(slot, item);
            graphics.text(Minecraft.getInstance().font, "\u2665", getX() + width - 10, getY() + 3,
                    fav ? 0xFFFF4D6A : isHovered() ? 0xFFAAAAAA : 0x66FFFFFF);
        }
        graphics.centeredText(Minecraft.getInstance().font, getMessage(), getX() + width / 2,
                getY() + height - 10, chosen ? 0xFF55FF7F : 0xFFFFFFFF);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        if (item > 0 && event.x() >= getX() + width - 13 && event.y() <= getY() + 13) {
            Favorites.toggle(slot, item);
            favChanged.run();
            return;
        }
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
