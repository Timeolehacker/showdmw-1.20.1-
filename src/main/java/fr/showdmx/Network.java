package fr.showdmx;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Network {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ShowDmx.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    // target : 0 = tout, sinon FixtureType + 1
    public record Command(BlockPos console, int target, int channel, int value) {}

    static void init() {
        CHANNEL.registerMessage(0, Command.class,
            (m, b) -> { b.writeBlockPos(m.console()); b.writeVarInt(m.target()); b.writeVarInt(m.channel()); b.writeVarInt(m.value()); },
            b -> new Command(b.readBlockPos(), b.readVarInt(), b.readVarInt(), b.readVarInt()),
            (m, ctx) -> {
                ctx.get().enqueueWork(() -> apply(ctx.get().getSender(), m));
                ctx.get().setPacketHandled(true);
            });
    }

    private static void apply(ServerPlayer player, Command m) {
        if (player == null || player.distanceToSqr(m.console().getCenter()) > 64) return;
        var level = player.serverLevel();
        if (!level.getBlockState(m.console()).is(ShowDmx.CONSOLE.get())) return;
        for (BlockPos p : BlockPos.betweenClosed(m.console().offset(-32, -16, -32), m.console().offset(32, 16, 32))) {
            if (!level.isLoaded(p)) continue;
            if (level.getBlockState(p).getBlock() instanceof FixtureBlock f
                    && (m.target() == 0 || f.type.ordinal() + 1 == m.target())
                    && level.getBlockEntity(p) instanceof FixtureBlockEntity be) {
                be.set(m.channel(), m.value());
            }
        }
    }
}
