package dev.astralharvest;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class AstralHarvest implements ModInitializer {
    public static final String ID = "astralharvest";
    public static final String GUARDIAN_TAG = "astralharvest_guardian";
    public static final Map<GrowthPlan.Kind,RootBlock> ROOTS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final Map<GrowthPlan.Kind,Map<GrowthPlan.Part,Block>> PARTS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final Map<GrowthPlan.Kind,Item> CARDS = new EnumMap<>(GrowthPlan.Kind.class);
    public static final Map<GrowthPlan.Kind,BlockItem> SEEDS = new EnumMap<>(GrowthPlan.Kind.class);
    public static Item FIBER,DUST,STAR_CRYSTAL,MOON_CRYSTAL,TOWER_CRYSTAL,HEART,SWORD;
    public static BlockEntityType<RootEntity> ROOT_ENTITY;
    public static ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath(ID,name); }
    private static <T extends Item> T item(String name,T value) { return Registry.register(BuiltInRegistries.ITEM,id(name),value); }
    private static <T extends Block> T block(String name,T value) { return Registry.register(BuiltInRegistries.BLOCK,id(name),value); }

    @Override public void onInitialize() {
        FIBER=item("astral_fiber",new Item(new Item.Properties()));
        DUST=item("constellation_dust",new Item(new Item.Properties()));
        STAR_CRYSTAL=item("star_crystal",new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        MOON_CRYSTAL=item("moon_crystal",new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        TOWER_CRYSTAL=item("tower_crystal",new Item(new Item.Properties().rarity(Rarity.RARE)));
        HEART=item("guardian_heart",new Item(new Item.Properties().rarity(Rarity.RARE)));
        SWORD=item("astral_blade",new SwordItem(Tiers.DIAMOND,new Item.Properties().rarity(Rarity.RARE).attributes(SwordItem.createAttributes(Tiers.DIAMOND,5,-2.2F))));
        for(var kind:GrowthPlan.Kind.values()) {
            String name=kind.name().toLowerCase(Locale.ROOT);
            RootBlock root=block(name+"_root",new RootBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.2F).noCollission().sound(SoundType.AMETHYST).noOcclusion().lightLevel(s->3+s.getValue(RootBlock.AGE)*2)));
            ROOTS.put(kind,root);
            SEEDS.put(kind,item(name+"_seed",new BlockItem(root,new Item.Properties())));
            CARDS.put(kind,item("tarot_"+name,new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON))));
            var parts=new EnumMap<GrowthPlan.Part,Block>(GrowthPlan.Part.class);
            for(var part:GrowthPlan.Part.values()) {
                Block b=block(name+"_"+part.name().toLowerCase(Locale.ROOT),new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(part==GrowthPlan.Part.FRUIT?1.5F:0.65F).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s->switch(part){case STEM->2;case LEAF->3;case PETAL->8;case FRUIT->12;})));
                parts.put(part,b);
            }
            PARTS.put(kind,parts);
        }
        ROOT_ENTITY=Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,id("root"),FabricBlockEntityTypeBuilder.create(RootEntity::new,ROOTS.values().toArray(Block[]::new)).build());
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,id("garden"),FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.astralharvest.garden"))
            .icon(()->new ItemStack(STAR_CRYSTAL))
            .displayItems((p,o)->{
                for(var kind:GrowthPlan.Kind.values()) o.accept(SEEDS.get(kind));
                for(var kind:GrowthPlan.Kind.values()) o.accept(CARDS.get(kind));
                for(Item i:List.of(FIBER,DUST,STAR_CRYSTAL,MOON_CRYSTAL,TOWER_CRYSTAL,HEART,SWORD)) o.accept(i);
            }).build());
        PlayerBlockBreakEvents.BEFORE.register((world,player,pos,state,blockEntity)->{
            if(!player.isCreative() && state.getBlock() instanceof RootBlock root && root.hasParts(world,pos,state)) {
                player.displayClientMessage(Component.translatable("message.astralharvest.harvest_first"),true);
                return false;
            }
            return true;
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{
            if(entity.getTags().contains(GUARDIAN_TAG)) entity.spawnAtLocation(new ItemStack(HEART));
        });
    }
}
