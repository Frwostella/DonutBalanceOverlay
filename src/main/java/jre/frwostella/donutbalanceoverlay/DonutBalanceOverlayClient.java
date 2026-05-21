package jre.frwostella.donutbalanceoverlay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;

public class DonutBalanceOverlayClient implements ClientModInitializer {
    public static final String MOD_ID = "donutbalanceoverlay";

    public static BalanceConfig config;
    public static BalanceManager balanceManager;

    @Override
    public void onInitializeClient() {
        config = BalanceConfig.load();
        balanceManager = new BalanceManager(config);

        DonutBalanceCommands.register();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (!config.hasApiKey()) {
                client.execute(DonutBalanceCommands::sendMissingApiKeyMessage);
            }
        });

        HudElementRegistry.addLast(
                Identifier.of(MOD_ID, "balance_overlay"),
                (context, tickCounter) -> BalanceRenderer.render(context, balanceManager, config)
        );
    }

    public static void reloadConfig() {
        config = BalanceConfig.load();
        balanceManager = new BalanceManager(config);
    }
}
