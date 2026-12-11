package dev.astralharvest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class RootBlock extends Block implements EntityBlock {
    public static final IntegerProperty AGE=IntegerProperty.create("age",0,3);
    public static final BooleanProperty ATTUNED=BooleanProperty.create("attuned");
    public static final BooleanProperty AWAKENED=BooleanProperty.create("awakened");
    private static final int DELAY=100;
    public RootBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(AGE,0).setValue(ATTUNED,false).setValue(AWAKENED,false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(AGE,ATTUNED,AWAKENED); }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s) { return new RootEntity(p,s); }
    public static GrowthPlan.Kind kind(BlockState s) {
        for(var k:GrowthPlan.Kind.values()) if(s.is(AstralHarvest.ROOTS.get(k).get())) return k;
        throw new IllegalArgumentException("Not an astral root");
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving) {
        super.onPlace(s,l,p,old,moving);
        if(!l.isClientSide && !old.is(this)) l.scheduleTick(p,this,DELAY);
    }
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random) {
        if(s.getValue(AGE)>=3) return;
        var k=kind(s); int next=s.getValue(AGE)+1;
        if(s.getValue(ATTUNED) && condition(l,p,k) && room(l,p,k,next)) {
            for(var c:GrowthPlan.stage(k,next)) l.setBlock(p.offset(c.x(),c.y(),c.z()),AstralHarvest.PARTS.get(k).get(c.part()).get().defaultBlockState(),Block.UPDATE_ALL);
            l.setBlock(p,s.setValue(AGE,next),Block.UPDATE_ALL);
            l.sendParticles(ParticleTypes.END_ROD,p.getX()+.5,p.getY()+1.5,p.getZ()+.5,30,1,1,1,.03);
            l.playSound(null,p,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1F,.8F+next*.2F);
        }
        if(l.getBlockState(p).getValue(AGE)<3) l.scheduleTick(p,this,DELAY);
    }
    private static boolean room(ServerLevel l,BlockPos p,GrowthPlan.Kind k,int stage) {
        // Reserve the entire footprint at the first stage; never overwrite any occupied cell.
        for(var c:GrowthPlan.cells(k)) if(c.stage()>=stage) {
            BlockPos q=p.offset(c.x(),c.y(),c.z());
            if(l.isOutsideBuildHeight(q)||!l.hasChunkAt(q)||!l.getBlockState(q).isAir()) return false;
        }
        return true;
    }
    private static boolean condition(ServerLevel l,BlockPos p,GrowthPlan.Kind k) {
        if(!l.dimensionType().hasSkyLight()||!l.isNight()||l.isRaining()) return false;
        // Check above the tallest potential cell, so the plant does not shade its own root.
        BlockPos sky=p.above(6);
        if(!l.canSeeSky(sky)) return false;
        return switch(k) {
            case STAR -> l.getBlockState(p.below()).is(Blocks.FARMLAND);
            case MOON -> l.getBlockState(p.below()).is(Blocks.CALCITE) && (l.getMoonPhase()==0||l.getMoonPhase()==1||l.getMoonPhase()==7);
            case TOWER -> l.getBlockState(p.below()).is(Blocks.OBSIDIAN) && p.getY()>=80;
        };
    }
    public boolean hasParts(LevelAccessor l,BlockPos p,BlockState s) {
        var k=kind(s);
        for(var c:GrowthPlan.cells(k)) if(c.stage()<=s.getValue(AGE)) {
            BlockPos q=p.offset(c.x(),c.y(),c.z());
            if(!l.hasChunkAt(q)||l.getBlockState(q).is(AstralHarvest.PARTS.get(k).get(c.part()).get())) return true;
        }
        return false;
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit) {
        var k=kind(s);
        if(!stack.is(AstralHarvest.CARDS.get(k).get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(!l.isClientSide) {
            if(!s.getValue(ATTUNED)) {
                l.setBlock(p,s.setValue(ATTUNED,true),Block.UPDATE_ALL); l.scheduleTick(p,this,DELAY);
                player.displayClientMessage(Component.translatable("message.astralharvest.attuned"),true);
            } else if(k==GrowthPlan.Kind.TOWER&&s.getValue(AGE)==3&&!s.getValue(AWAKENED)) {
                summon((ServerLevel)l,p,s,player);
            } else info(s,(ServerLevel)l,p,player);
        }
        return ItemInteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit) {
        if(l instanceof ServerLevel sl) info(s,sl,p,player);
        return InteractionResult.SUCCESS;
    }
    private static void info(BlockState s,ServerLevel l,BlockPos p,Player player) {
        String key=!s.getValue(ATTUNED)?"needs_card":s.getValue(AGE)==3?"mature":!condition(l,p,kind(s))?"needs_conditions":!room(l,p,kind(s),s.getValue(AGE)+1)?"blocked":"growing";
        player.displayClientMessage(Component.translatable("message.astralharvest."+key,s.getValue(AGE)),true);
    }
    private void summon(ServerLevel l,BlockPos p,BlockState s,Player player) {
        if(l.getDifficulty()==Difficulty.PEACEFUL) { player.displayClientMessage(Component.translatable("message.astralharvest.peaceful"),true); return; }
        for(int[] o:new int[][]{{3,0},{-3,0},{0,3},{0,-3}}) {
            BlockPos q=p.offset(o[0],0,o[1]);
            if(!l.hasChunkAt(q)||!l.getBlockState(q).isAir()||!l.getBlockState(q.above()).isAir()||l.getBlockState(q.below()).isAir()) continue;
            var mob=EntityType.EVOKER.create(l);
            if(mob==null) return;
            mob.moveTo(q.getX()+.5,q.getY(),q.getZ()+.5,0,0);
            if(!l.noCollision(mob)) continue;
            mob.setCustomName(Component.translatable("entity.astralharvest.guardian")); mob.setCustomNameVisible(true);
            var hp=mob.getAttribute(Attributes.MAX_HEALTH); if(hp!=null) hp.setBaseValue(80); mob.setHealth(80);
            mob.setGlowingTag(true); mob.setPersistenceRequired(); mob.getPersistentData().putBoolean("astralharvest_guardian",true);
            if(l.addFreshEntity(mob)) {
                l.setBlock(p,s.setValue(AWAKENED,true),Block.UPDATE_ALL); mob.setTarget(player);
                l.sendParticles(ParticleTypes.WITCH,q.getX()+.5,q.getY()+1,q.getZ()+.5,80,.7,1,.7,.08);
                player.displayClientMessage(Component.translatable("message.astralharvest.awakened"),true); return;
            }
        }
        player.displayClientMessage(Component.translatable("message.astralharvest.spawn_blocked"),true);
    }
    @Override public void animateTick(BlockState s,Level l,BlockPos p,RandomSource r) {
        if(!s.getValue(ATTUNED)) return;
        double t=l.getGameTime()*.08+r.nextDouble(); double radius=.75+s.getValue(AGE)*.2;
        l.addParticle(ParticleTypes.END_ROD,p.getX()+.5+Math.cos(t)*radius,p.getY()+.4+r.nextDouble()*2,p.getZ()+.5+Math.sin(t)*radius,0,.015,0);
    }
}
