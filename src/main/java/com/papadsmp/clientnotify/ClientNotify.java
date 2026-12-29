package com.papadsmp.clientnotify;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ClientNotify extends JavaPlugin implements Listener {

    private final MiniMessage mm = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("ClientNotify enabled!");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Wait 1 second (20 ticks) so the client brand packet finishes arriving
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!player.isOnline()) return;

            Component alert = formatPlayerInfo(player, "joined using");
            for (Player staff : Bukkit.getOnlinePlayers()) {
                if (staff.hasPermission("clientnotify.alerts")) {
                    staff.sendMessage(alert);
                }
            }
            getLogger().info(player.getName() + " joined using " + formatClientBrand(player.getClientBrandName()) + " (" + getClientVersion(player) + ")");
        }, 20L);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (Bukkit.getOnlinePlayers().isEmpty()) {
                sender.sendMessage(mm.deserialize("<yellow>No players are currently online.</yellow>"));
                return true;
            }
            sender.sendMessage(mm.deserialize("<dark_gray>--- <aqua>Online Players' Clients & Versions</aqua> ---</dark_gray>"));
            for (Player online : Bukkit.getOnlinePlayers()) {
                sender.sendMessage(formatPlayerInfo(online, "is using"));
            }
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(mm.deserialize("<red>Player '" + args[0] + "' is not online!</red>"));
            return true;
        }

        sender.sendMessage(formatPlayerInfo(target, "is using"));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            String typed = args[0].toLowerCase();
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.getName().toLowerCase().startsWith(typed)) {
                    names.add(online.getName());
                }
            }
            return names;
        }
        return List.of();
    }

    private Component formatPlayerInfo(Player player, String verb) {
        String clientName = formatClientBrand(player.getClientBrandName());
        String versionName = getClientVersion(player);

        return mm.deserialize("<dark_gray>[<aqua>ClientInfo</aqua>]</dark_gray> <yellow>" + player.getName()
                + "</yellow> <gray>" + verb + "</gray> <green>" + clientName
                + "</green> <gray>(</gray><gold>" + versionName + "</gold><gray>)</gray>");
    }

    private String formatClientBrand(String rawBrand) {
        if (rawBrand == null || rawBrand.isEmpty()) {
            return "Unknown / Modded";
        }
        String lower = rawBrand.toLowerCase();
        if (lower.equals("vanilla")) return "Vanilla";
        if (lower.contains("fabric")) return "Fabric";
        if (lower.contains("forge")) return "Forge";
        if (lower.contains("neoforge")) return "NeoForge";
        if (lower.contains("quilt")) return "Quilt";
        if (lower.contains("lunar")) return "Lunar Client";
        if (lower.contains("badlion")) return "Badlion Client";
        if (lower.contains("feather")) return "Feather Client";
        if (lower.contains("labymod")) return "LabyMod";
        if (lower.contains("geyser")) return "Bedrock (Geyser)";
        return rawBrand;
    }

    private String getClientVersion(Player player) {
        int proto = player.getProtocolVersion();

        if (Bukkit.getPluginManager().isPluginEnabled("ViaVersion")) {
            try {
                proto = Via.getAPI().getPlayerVersion(player.getUniqueId());
                ProtocolVersion pv = ProtocolVersion.getProtocol(proto);
                if (pv != null && pv.getName() != null && !pv.getName().startsWith("Unknown")) {
                    return pv.getName();
                }
            } catch (Exception ignored) {
            }
        }

        return switch (proto) {
            // 26.x Releases
            case 779 -> "26.4.1";
            case 778 -> "26.4";
            case 777 -> "26.3";
            case 776 -> "26.2";
            case 775 -> "26.1 / 26.1.1 / 26.1.2";

            // 1.21.x Releases
            case 774 -> "1.21.11";
            case 773 -> "1.21.9 / 1.21.10";
            case 772 -> "1.21.7 / 1.21.8";
            case 771 -> "1.21.6";
            case 770 -> "1.21.5";
            case 769 -> "1.21.4";
            case 768 -> "1.21.2 / 1.21.3";
            case 767 -> "1.21 / 1.21.1";

            // 1.20.x Releases
            case 766 -> "1.20.5 / 1.20.6";
            case 765 -> "1.20.3 / 1.20.4";
            case 764 -> "1.20.2";
            case 763 -> "1.20 / 1.20.1";

            // 1.19.x Releases
            case 762 -> "1.19.4";
            case 761 -> "1.19.3";
            case 760 -> "1.19.1 / 1.19.2";
            case 759 -> "1.19";

            // 1.18.x Releases
            case 758 -> "1.18.2";
            case 757 -> "1.18 / 1.18.1";

            // 1.17.x Releases
            case 756 -> "1.17.1";
            case 755 -> "1.17";

            // 1.16.x Releases
            case 754 -> "1.16.4 / 1.16.5";
            case 753 -> "1.16.3";
            case 751 -> "1.16.2";
            case 736 -> "1.16.1";
            case 735 -> "1.16";

            // 1.15.x Releases
            case 578 -> "1.15.2";
            case 575 -> "1.15.1";
            case 573 -> "1.15";

            // 1.14.x Releases
            case 498 -> "1.14.4";
            case 490 -> "1.14.3";
            case 485 -> "1.14.2";
            case 480 -> "1.14.1";
            case 477 -> "1.14";

            // 1.13.x Releases
            case 404 -> "1.13.2";
            case 401 -> "1.13.1";
            case 393 -> "1.13";

            // 1.12.x Releases
            case 340 -> "1.12.2";
            case 338 -> "1.12.1";
            case 335 -> "1.12";

            // 1.11.x Releases
            case 316 -> "1.11.1 / 1.11.2";
            case 315 -> "1.11";

            // 1.10.x & 1.9.x Releases
            case 210 -> "1.10 - 1.10.2";
            case 110 -> "1.9.3 / 1.9.4";
            case 109 -> "1.9.2";
            case 108 -> "1.9.1";
            case 107 -> "1.9";

            // 1.8.x Releases
            case 47 -> "1.8 - 1.8.9";

            default -> "Protocol " + proto;
        };
    }
}
