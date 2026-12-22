package fr.showdmx;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class FixtureBlockEntity extends BlockEntity {
    // 0=allume, 1=couleur, 2=effet, 3=mouvement, 4=vitesse (1-5), 5=dimmer (1-4)
    public final int[] dmx = {0, 0, 0, 1, 2, 4};

    public FixtureBlockEntity(BlockPos pos, BlockState state) {
        super(ShowDmx.FIXTURE.get(), pos, state);
    }
    public void set(int channel, int value) {
        if (channel < 0 || channel >= dmx.length) return;
        dmx[channel] = value;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putIntArray("dmx", dmx);
    }
    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int[] v = tag.getIntArray("dmx");
        if (v.length == dmx.length) System.arraycopy(v, 0, dmx, 0, v.length);
    }
    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(32);
    }
}
