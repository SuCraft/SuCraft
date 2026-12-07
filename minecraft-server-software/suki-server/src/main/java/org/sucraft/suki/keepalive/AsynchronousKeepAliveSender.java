package org.sucraft.suki.keepalive;

import net.minecraft.server.MinecraftServer;

public final class AsynchronousKeepAliveSender {

    private AsynchronousKeepAliveSender() {
        throw new UnsupportedOperationException();
    }

    public static void start() {
        new Thread(() -> {
            while (true) {
                try {
                    for (var player : MinecraftServer.getServer().getPlayerList().getPlayers()) {
                        player.connection.keepConnectionAlive();
                    }
                } catch (Throwable e) {
                    e.printStackTrace();
                }
                try {
                    Thread.sleep(750);
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

}
