package de.cosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;

public class CosmeticsClient implements ClientModInitializer {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitializeClient() {
        Wardrobe.load();
        Sync.load();
        ClientTickEvents.END_CLIENT_TICK.register(Sync::tick);
        // Echten Umhang ausblenden, solange ein Cape aus der Mod angezogen ist
        LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER.register(state -> {
            Wardrobe.Look look = CosmeticsLayer.lookFor(state.id);
            return look == null || !look.item(Wardrobe.BACK, 0).type().equals("cape");
        });
        PictureInPictureRendererRegistry.register(context -> new PreviewRenderer());

        // Hauptmenü: rechts der eigene Skin, darunter der Menü-Knopf
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof TitleScreen)) return;
            int x = width / 2 + 132;
            int w = Math.min(120, width - x - 4);
            if (w >= 50) {
                int h = Math.min(170, height - 70);
                int y = Math.max(20, height / 2 - h / 2);
                Screens.getWidgets(screen).add(new PreviewWidget(x, y, w, h));
                Screens.getWidgets(screen).add(Button.builder(Component.literal("Cosmetics"),
                        b -> client.gui.setScreen(new CosmeticsScreen(screen))).pos(x, y + h + 4).size(w, 20).build());
            } else {
                Screens.getWidgets(screen).add(Button.builder(Component.literal("Cosmetics"),
                        b -> client.gui.setScreen(new CosmeticsScreen(screen))).pos(width - 84, 4).size(80, 20).build());
            }
        });
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("freecosmetics", "main"));
        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecosmetics.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category));

        KeyMapping wheel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecosmetics.wheel", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (wheel.consumeClick()) {
                if (client.player != null) client.gui.setScreen(new WheelScreen());
            }
            while (open.consumeClick()) {
                if (client.player != null) client.gui.setScreen(new CosmeticsScreen(null));
            }
        });

        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer avatar) {
                helper.register(new CosmeticsLayer(avatar));
            }
        });
    }
}
