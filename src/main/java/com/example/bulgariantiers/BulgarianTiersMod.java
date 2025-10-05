
package com.example.bulgariantiers;

import com.google.gson.Gson;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.MinecraftClient;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

public class BulgarianTiersMod implements ClientModInitializer {
    private static final String CONFIG_PATH = "config/player_tiers.json";
    private Map<String, PlayerTier> playerTiers = new HashMap<>();

    @Override
    public void onInitializeClient() {
        loadConfig();

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, context, registrationHelper) -> {
            if (context instanceof net.minecraft.client.render.entity.PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new TierFeatureRenderer(playerRenderer));
            }
        });
    }

    private void loadConfig() {
        try (FileReader reader = new FileReader(CONFIG_PATH)) {
            Gson gson = new Gson();
            Map<String, PlayerTier> map = gson.fromJson(reader, Map.class);
            playerTiers.putAll(map);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private class TierFeatureRenderer extends FeatureRenderer<PlayerEntity, PlayerEntityModel<PlayerEntity>> {
        public TierFeatureRenderer(FeatureRendererContext<PlayerEntity, PlayerEntityModel<PlayerEntity>> context) { super(context); }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntity player, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
            String playerName = player.getName().getString();
            PlayerTier tier = playerTiers.get(playerName);
            if (tier != null && player.isCustomNameVisible()) {
                String text = playerName + " | " + tier.getTier();
                int color = Integer.parseInt(tier.getColor().substring(1), 16);
                TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
                float yOffset = -0.6f;
                matrices.push();
                matrices.translate(0, yOffset, 0);
                textRenderer.draw(matrices, text, -textRenderer.getWidth(text)/2f, 0, color);
                matrices.pop();
            }
        }
    }

    private static class PlayerTier {
        private String tier;
        private String color;
        public String getTier() { return tier; }
        public String getColor() { return color; }
    }
}
