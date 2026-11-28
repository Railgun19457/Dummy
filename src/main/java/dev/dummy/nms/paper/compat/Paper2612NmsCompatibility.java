package dev.dummy.nms.paper.compat;

import java.lang.reflect.Method;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

class Paper2612NmsCompatibility implements PaperNmsCompatibility {
    private final Method motionPacketIdMethod = requireMethod("id");
    private final Method motionPacketMovementMethod = requireMethod("movement");

    static boolean isSupported() {
        return findMethod("id") != null && findMethod("movement") != null;
    }

    @Override
    public String name() {
        return "Paper 26.1.2";
    }

    @Override
    public Integer motionPacketEntityId(ClientboundSetEntityMotionPacket packet) {
        Object value = invoke(motionPacketIdMethod, packet);
        return value instanceof Integer id ? id : null;
    }

    @Override
    public Vec3 motionPacketMovement(ClientboundSetEntityMotionPacket packet) {
        Object value = invoke(motionPacketMovementMethod, packet);
        return value instanceof Vec3 movement ? movement : null;
    }

    @Override
    public ServerboundAcceptTeleportationPacket createAcceptTeleportationPacket(
            ClientboundPlayerPositionPacket packet,
            ServerPlayer player
    ) {
        return new ServerboundAcceptTeleportationPacket(packet.id());
    }

    private static Method findMethod(String name) {
        try {
            return ClientboundSetEntityMotionPacket.class.getMethod(name);
        } catch (NoSuchMethodException ex) {
            return null;
        }
    }

    private Method requireMethod(String name) {
        Method method = findMethod(name);
        if (method == null) {
            throw new IllegalStateException("Unsupported Paper 26 motion packet accessor: " + name);
        }
        return method;
    }

    private Object invoke(Method method, Object target) {
        try {
            return method.invoke(target);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }
}
