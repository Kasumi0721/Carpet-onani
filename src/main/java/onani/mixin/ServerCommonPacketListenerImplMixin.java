package onani.mixin;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import onani.HiddenArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerCommonPacketListenerImpl.class)
public class ServerCommonPacketListenerImplMixin {
    @ModifyVariable(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), argsOnly = true)
    private Packet<?> onani$filterEquipment(Packet<?> packet) {
        Object self = this;
        if (self instanceof ServerGamePacketListenerImpl listener) {
            ServerPlayer player = listener.player;
            if (player != null) {
                return HiddenArmor.filter(player, packet);
            }
        }
        return packet;
    }
}
