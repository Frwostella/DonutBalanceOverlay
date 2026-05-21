package jre.frwostella.donutbalanceoverlay;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class DonutBalanceCommands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("dbo")
                        .executes(context -> {
                            sendHelp();
                            return 1;
                        })
                        .then(ClientCommandManager.literal("apikey")
                                .then(ClientCommandManager.argument("key", StringArgumentType.word())
                                        .executes(context -> {
                                            String key = StringArgumentType.getString(context, "key");
                                            DonutBalanceOverlayClient.config.apiKey = key;
                                            DonutBalanceOverlayClient.config.save();
                                            DonutBalanceOverlayClient.balanceManager.clearCache();
                                            send(Text.literal("[DonutBalanceOverlay] API key saved. Balances will refresh automatically.").formatted(Formatting.GREEN));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("reload")
                                .executes(context -> {
                                    DonutBalanceOverlayClient.reloadConfig();
                                    send(Text.literal("[DonutBalanceOverlay] Config reloaded.").formatted(Formatting.GREEN));
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("toggle")
                                .executes(context -> {
                                    BalanceConfig config = DonutBalanceOverlayClient.config;
                                    config.enabled = !config.enabled;
                                    config.save();
                                    send(Text.literal("[DonutBalanceOverlay] Overlay is now " + (config.enabled ? "enabled" : "disabled") + ".")
                                            .formatted(config.enabled ? Formatting.GREEN : Formatting.RED));
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("refresh")
                                .executes(context -> {
                                    DonutBalanceOverlayClient.balanceManager.clearCache();
                                    send(Text.literal("[DonutBalanceOverlay] Balance cache cleared. Nearby players will refresh.").formatted(Formatting.YELLOW));
                                    return 1;
                                })
                                .then(ClientCommandManager.argument("username", StringArgumentType.word())
                                        .executes(context -> {
                                            String username = StringArgumentType.getString(context, "username");
                                            DonutBalanceOverlayClient.balanceManager.refresh(username);
                                            send(Text.literal("[DonutBalanceOverlay] Refreshing balance for " + username + ".").formatted(Formatting.YELLOW));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("test")
                                .then(ClientCommandManager.argument("username", StringArgumentType.word())
                                        .executes(context -> {
                                            String username = StringArgumentType.getString(context, "username");
                                            send(Text.literal("[DonutBalanceOverlay] Testing API for " + username + "...").formatted(Formatting.YELLOW));
                                            DonutBalanceOverlayClient.balanceManager.testFetchBalance(username).whenComplete((balance, error) ->
                                                    MinecraftClient.getInstance().execute(() -> {
                                                        if (error != null) {
                                                            send(Text.literal("[DonutBalanceOverlay] API test failed. Check latest.log.").formatted(Formatting.RED));
                                                            error.printStackTrace();
                                                        } else if (balance == null || balance.isBlank()) {
                                                            send(Text.literal("[DonutBalanceOverlay] API test returned no balance for " + username + ".").formatted(Formatting.RED));
                                                        } else {
                                                            send(Text.literal("[DonutBalanceOverlay] " + username + " balance: $" + balance).formatted(Formatting.GREEN));
                                                        }
                                                    }));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("status")
                                .executes(context -> {
                                    BalanceConfig config = DonutBalanceOverlayClient.config;
                                    send(Text.literal("[DonutBalanceOverlay] Enabled: " + config.enabled).formatted(Formatting.AQUA));
                                    send(Text.literal("[DonutBalanceOverlay] API key: " + (config.hasApiKey() ? "set" : "missing")).formatted(config.hasApiKey() ? Formatting.GREEN : Formatting.RED));
                                    send(Text.literal("[DonutBalanceOverlay] Config: " + BalanceConfig.getConfigPath()).formatted(Formatting.GRAY));
                                    return 1;
                                }))
        ));
    }

    public static void sendMissingApiKeyMessage() {
        MutableText message = Text.literal("[DonutBalanceOverlay] No API key found. Run ")
                .formatted(Formatting.YELLOW)
                .append(Text.literal("/api").formatted(Formatting.AQUA))
                .append(Text.literal(" on DonutSMP, then click here to paste it.").formatted(Formatting.YELLOW));

        message.setStyle(message.getStyle()
                .withClickEvent(new ClickEvent.SuggestCommand("/dbo apikey "))
                .withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to prepare /dbo apikey"))));

        send(message);
    }

    private static void sendHelp() {
        send(Text.literal("[DonutBalanceOverlay] Commands:").formatted(Formatting.GOLD));
        send(Text.literal("/dbo apikey <key> - Save your DonutSMP API key").formatted(Formatting.YELLOW));
        send(Text.literal("/dbo reload - Reload config").formatted(Formatting.YELLOW));
        send(Text.literal("/dbo toggle - Enable/disable overlay").formatted(Formatting.YELLOW));
        send(Text.literal("/dbo refresh [username] - Refresh balances").formatted(Formatting.YELLOW));
        send(Text.literal("/dbo test <username> - Test API balance lookup").formatted(Formatting.YELLOW));
        send(Text.literal("/dbo status - Show current status").formatted(Formatting.YELLOW));
    }

    private static void send(Text text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(text, false);
        }
    }
}
