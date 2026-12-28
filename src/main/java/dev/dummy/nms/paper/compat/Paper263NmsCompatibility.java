package dev.dummy.nms.paper.compat;

import java.lang.reflect.Constructor;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.server.level.ServerPlayer;

final class Paper263NmsCompatibility extends Paper2612NmsCompatibility {
    private final Constructor<ServerboundAcceptTeleportationPacket> acceptTeleportConstructor = requireAcceptTeleportConstructor();

    static boolean isSupported() {
        return Paper2612NmsCompatibility.isSupported() && findAcceptTeleportConstructor() != null;
    }

    @Override
    public String name() {
        return "Paper 26.3 / 26.4";
    }

    @Override
    public ServerboundAcceptTeleportationPacket createAcceptTeleportationPacket(
            ClientboundPlayerPositionPacket packet,
            ServerPlayer player
    ) {
        float yRot = Float.isFinite(player.getYRot()) ? player.getYRot() : 0.0F;
        float xRot = Float.isFinite(player.getXRot()) ? player.getXRot() : 0.0F;
        try {
            return acceptTeleportConstructor.newInstance(
                    packet.id(),
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    yRot,
                    xRot
            );
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Failed to construct Paper 26.3 ServerboundAcceptTeleportationPacket", ex);
        }
    }

    private static Constructor<ServerboundAcceptTeleportationPacket> findAcceptTeleportConstructor() {
        try {
            return ServerboundAcceptTeleportationPacket.class.getConstructor(
                    int.class,
                    double.class,
                    double.class,
                    double.class,
                    float.class,
                    float.class
            );
        } catch (NoSuchMethodException ex) {
            return null;
        }
    }

    private static Constructor<ServerboundAcceptTeleportationPacket> requireAcceptTeleportConstructor() {
        Constructor<ServerboundAcceptTeleportationPacket> constructor = findAcceptTeleportConstructor();
        if (constructor == null) {
            throw new IllegalStateException("Unsupported Paper 26.3 ServerboundAcceptTeleportationPacket constructor");
        }
        return constructor;
    }
}
