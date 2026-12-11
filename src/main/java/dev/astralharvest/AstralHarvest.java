package dev.astralharvest;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.minecraft.world.entity.item.ItemEntity;

@Mod(AstralHarvest.ID)
public class AstralHarvest {
    public static final String ID = "astralharvest";
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final Map<GrowthPlan.Kind,DeferredBlock<RootBlock>> ROOTS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final Map<GrowthPlan.Kind,Map<GrowthPlan.Part,DeferredBlock<Block>>> PARTS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final Map<GrowthPlan.Kind,DeferredItem<Item>> CARDS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final Map<GrowthPlan.Kind,DeferredItem<BlockItem>> SEEDS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final List<DeferredItem<?>> DISPLAY = new ArrayList<>();
    public static final DeferredItem<Item> FIBER = item("astral_fiber",new Item.Properties());
    public static final DeferredItem<Item> DUST = item("constellation_dust",new Item.Properties());
    public static final DeferredItem<Item> STAR_CRYSTAL = item("star_crystal",new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> MOON_CRYSTAL = item("moon_crystal",new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> TOWER_CRYSTAL = item("tower_crystal",new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> HEART = item("guardian_heart",new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> SWORD = ITEMS.register("astral_blade", () -> new SwordItem(Tiers.DIAMOND,new Item.Properties().rarity(Rarity.RARE).attributes(SwordItem.createAttributes(Tiers.DIAMOND,5,-2.2F))));
    static {
        for(var kind:GrowthPlan.Kind.values()) {
            String name=kind.name().toLowerCase(Locale.ROOT);
            var root=BLOCKS.register(name+"_root",()->new RootBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.2F).noCollission().sound(SoundType.AMETHYST).noOcclusion().lightLevel(s->3+s.getValue(RootBlock.AGE)*2)));
            ROOTS.put(kind,root);
            var seed=ITEMS.register(name+"_seed",()->new BlockItem(root.get(),new Item.Properties()));
            SEEDS.put(kind,seed); DISPLAY.add(seed);
            CARDS.put(kind,item("tarot_"+name,new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
            var parts=new EnumMap<GrowthPlan.Part,DeferredBlock<Block>>(GrowthPlan.Part.class);
            for(var part:GrowthPlan.Part.values()) {
                var block=BLOCKS.register(name+"_"+part.name().toLowerCase(Locale.ROOT),()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(part==GrowthPlan.Part.FRUIT?1.5F:0.65F).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s->switch(part){case STEM->2;case LEAF->3;case PETAL->8;case FRUIT->12;})));
                parts.put(part,block);
            }
            PARTS.put(kind,parts);
        }
        DISPLAY.add(SWORD);
    }
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<RootEntity>> ROOT_ENTITY = BLOCK_ENTITIES.register("root",()->BlockEntityType.Builder.of(RootEntity::new,ROOTS.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> TAB = TABS.register("garden",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.astralharvest.garden")).icon(()->new ItemStack(STAR_CRYSTAL.get())).displayItems((p,o)->{ for(var kind:GrowthPlan.Kind.values()) o.accept(SEEDS.get(kind).get()); for(var kind:GrowthPlan.Kind.values()) o.accept(CARDS.get(kind).get()); o.accept(FIBER.get()); o.accept(DUST.get()); o.accept(STAR_CRYSTAL.get()); o.accept(MOON_CRYSTAL.get()); o.accept(TOWER_CRYSTAL.get()); o.accept(HEART.get()); o.accept(SWORD.get()); }).build());
    private static DeferredItem<Item> item(String name,Item.Properties props) { var i=ITEMS.registerSimpleItem(name,props); DISPLAY.add(i); return i; }
    public AstralHarvest(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); BLOCK_ENTITIES.register(bus); TABS.register(bus);
        NeoForge.EVENT_BUS.addListener(AstralHarvest::onBreak);
        NeoForge.EVENT_BUS.addListener(AstralHarvest::onDrops);
    }
    private static void onBreak(BlockEvent.BreakEvent e) {
        if(e.getPlayer().isCreative()) return;
        if(e.getState().getBlock() instanceof RootBlock root && root.hasParts(e.getLevel(),e.getPos(),e.getState())) {
            e.setCanceled(true); e.getPlayer().displayClientMessage(Component.translatable("message.astralharvest.harvest_first"),true);
        }
    }
    private static void onDrops(LivingDropsEvent e) {
        var entity=e.getEntity();
        if(entity.getPersistentData().getBoolean("astralharvest_guardian")) {
            e.getDrops().add(new ItemEntity(entity.level(),entity.getX(),entity.getY(),entity.getZ(),new ItemStack(HEART.get())));
        }
    }
}
