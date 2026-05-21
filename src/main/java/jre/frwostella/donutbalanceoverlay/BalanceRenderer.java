package jre.frwostella.donutbalanceoverlay;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3x2fStack;

public class BalanceRenderer {
    private static final int TEXT_COLOR = 0xFF55FF55;
    private static final double FULL_SIZE_DISTANCE = 4.0D;
    private static final float MIN_SCALE = 0.18F;
    private static final float MAX_SCALE = 1.45F;
    private static final int NAMEPLATE_VERTICAL_OFFSET = 12;

    public static void render(DrawContext context, BalanceManager manager, BalanceConfig config) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!config.enabled || client.world == null || client.player == null || !config.hasApiKey()) return;

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player && !config.showSelf) continue;
            if (player.isInvisible()) continue;

            double distance = client.player.distanceTo(player);
            if (distance > config.maxDistance) continue;

            String username = player.getGameProfile().name();
            if (!isValidUsername(username)) continue;

            String balance = manager.getBalance(username);
            if (balance == null) continue;

            String display = config.showNameWithBalance ? "$" + balance + " | " + username : "$" + balance;
            renderText(client, context, player, display, distance);
        }
    }

    private static void renderText(MinecraftClient client, DrawContext context, PlayerEntity player, String text, double distance) {
        Vec3d headPos = new Vec3d(player.getX(), player.getY() + player.getHeight() + 0.55D, player.getZ());
        Vec3d projected = client.gameRenderer.project(headPos);

        if (!Double.isFinite(projected.x) || !Double.isFinite(projected.y) || projected.z < -1.0D || projected.z > 1.0D) {
            return;
        }

        if (projected.x < -1.0D || projected.x > 1.0D || projected.y < -1.0D || projected.y > 1.0D) {
            return;
        }

        int screenX = (int) Math.round((projected.x + 1.0D) * 0.5D * context.getScaledWindowWidth());
        int screenY = (int) Math.round((1.0D - projected.y) * 0.5D * context.getScaledWindowHeight());
        int width = client.textRenderer.getWidth(text);
        float scale = getDistanceScale(distance);
        int yOffset = Math.round(NAMEPLATE_VERTICAL_OFFSET * scale);

        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(screenX, screenY - yOffset);
        matrices.scale(scale);
        context.drawTextWithShadow(client.textRenderer, text, -width / 2, 0, TEXT_COLOR);
        matrices.popMatrix();
    }

    private static float getDistanceScale(double distance) {
        if (distance <= 0.0D) return MAX_SCALE;
        float scale = (float) (FULL_SIZE_DISTANCE / distance);
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
    }

    private static boolean isValidUsername(String username) {
        return username != null && username.matches("\\.?[A-Za-z0-9_]{3,16}");
    }
}
