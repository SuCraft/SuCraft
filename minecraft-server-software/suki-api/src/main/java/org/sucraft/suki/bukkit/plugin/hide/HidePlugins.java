package org.sucraft.suki.bukkit.plugin.hide;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;

public final class HidePlugins {

    private HidePlugins() {
        throw new UnsupportedOperationException();
    }

    private static @Nullable Permission seeAllPermission = null;
    private static final Map<String, Permission> cachedSeePermissions = new HashMap<>();

    public static Permission getSeePermission(String pluginName) {
        return cachedSeePermissions.computeIfAbsent(pluginName, targetName -> {
            var permissionName = getSeePermissionName(targetName);
            var permission = Bukkit.getPluginManager().getPermission(permissionName);
            if (permission == null) {
                permission = new Permission(permissionName);
                Bukkit.getPluginManager().addPermission(permission);
                permission.addParent(getSeeAllPermission(), true);
            }
            return permission;
        });
    }

    public static String getSeePermissionName(String pluginName) {
        StringBuilder alphanumericPluginNameBuilder = new StringBuilder();
        for (char c : pluginName.toCharArray()) {
            if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                alphanumericPluginNameBuilder.append(Character.toLowerCase(c));
            }
        }
        String alphanumericPluginName = alphanumericPluginNameBuilder.toString();
        if (alphanumericPluginName.isEmpty()) {
            alphanumericPluginName = "other";
        }
        return "suki.seeplugin." + alphanumericPluginName;
    }

    public static Permission getSeeAllPermission() {
        var permission = seeAllPermission;
        if (permission == null) {
            String permissionName = "suki.seeplugin.*";
            permission = Bukkit.getPluginManager().getPermission(permissionName);
            if (permission == null) {
                permission = new Permission(permissionName);
                Bukkit.getPluginManager().addPermission(permission);
            }
            seeAllPermission = permission;
        }
        return permission;
    }

    public static boolean canBeSeenBy(String pluginName, CommandSender sender) {
        return !Bukkit.getServer().getHidePlugins() || sender.hasPermission(getSeePermission(pluginName)) || sender.hasPermission(getSeeAllPermission());
    }

    public static boolean canBeSeenBy(Plugin plugin, CommandSender sender) {
        return canBeSeenBy(plugin.getName(), sender);
    }

    public static boolean canBeSeenBy(PluginMeta pluginMeta, CommandSender sender) {
        return canBeSeenBy(pluginMeta.getName(), sender);
    }

}
