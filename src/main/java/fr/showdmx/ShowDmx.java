package fr.showdmx;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(ShowDmx.ID)
public class ShowDmx {
    public static final String ID = "showdmx";
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().strength(1.5f).noOcclusion();
    }
    private static RegistryObject<Block> fixture(String name, FixtureType type) {
        RegistryObject<Block> b = BLOCKS.register(name, () -> new FixtureBlock(props(), type));
        ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        return b;
    }

    public static final RegistryObject<Block> PAR = fixture("par", FixtureType.PAR);
    public static final RegistryObject<Block> DERBY = fixture("derby", FixtureType.DERBY);
    public static final RegistryObject<Block> LYRE = fixture("lyre", FixtureType.LYRE);
    public static final RegistryObject<Block> LASER = fixture("laser", FixtureType.LASER);
    public static final RegistryObject<Block> CONSOLE = BLOCKS.register("console", () -> new ConsoleBlock(props()));
    static {
        ITEMS.register("console", () -> new BlockItem(CONSOLE.get(), new Item.Properties()));
    }

    public static final RegistryObject<BlockEntityType<FixtureBlockEntity>> FIXTURE = ENTITIES.register("fixture",
        () -> BlockEntityType.Builder.of(FixtureBlockEntity::new, PAR.get(), DERBY.get(), LYRE.get(), LASER.get()).build(null));

    static {
        TABS.register("tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.showdmx"))
            .icon(() -> new ItemStack(CONSOLE.get()))
            .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
            .build());
    }

    public ShowDmx() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        Network.init();
    }
}
