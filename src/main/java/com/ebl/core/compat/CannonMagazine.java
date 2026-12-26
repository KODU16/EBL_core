package com.ebl.core.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.neoforge.items.ItemStackHandler;
import rbasamoyai.createbigcannons.cannon_control.contraption.*;
import rbasamoyai.createbigcannons.cannons.big_cannons.*;
import rbasamoyai.createbigcannons.munitions.big_cannon.*;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.*;
import java.util.*;

/** A real, persisted 64-item magazine per category; only spent cases are externally extractable. */
public final class CannonMagazine extends ItemStackHandler {
    private final AbstractMountedCannonContraption cannon;
    public CannonMagazine(AbstractMountedCannonContraption cannon) { super(192); this.cannon=cannon; }
    public static int category(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) return -1;
        if (item.getBlock() instanceof BigCannonPropellantBlock) return 1;
        if (item.getBlock() instanceof BigCannonMunitionBlock) return 0;
        return -1;
    }
    public int count(int group) {
        int n=0; for(int i=group*64;i<(group+1)*64;i++) n+=getStackInSlot(i).getCount();
        return n;
    }
    @Override public int getSlotLimit(int slot) { return 1; }
    @Override public boolean isItemValid(int slot, ItemStack stack) {
        return slot<128 && category(stack)==slot/64;
    }
    @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate) {
        return super.insertItem(slot,stack,simulate);
    }
    @Override public ItemStack extractItem(int slot,int amount,boolean simulate) {
        return slot>=128 ? super.extractItem(slot,amount,simulate) : ItemStack.EMPTY;
    }
    private BigCannonBehavior at(BlockPos p) {
        var be=cannon.presentBlockEntities.get(p);
        return be instanceof rbasamoyai.createbigcannons.cannons.ICannonBlockEntity<?> b && b.cannonBehavior() instanceof BigCannonBehavior behavior ? behavior : null;
    }
    private void sync(PitchOrientedContraptionEntity entity,Set<BlockPos> changed) {
        if(!changed.isEmpty()) BigCannonBlock.writeAndSyncMultipleBlockData(changed,entity,cannon);
    }
    private void output(ItemStack stack) {
        // Only called after capacity was reserved; preserve the case's complete item data.
        for(int i=128;i<192&&!stack.isEmpty();i++) if(getStackInSlot(i).isEmpty()) {
            setStackInSlot(i,stack.copyWithCount(1));stack.shrink(1);
        }
        if(!stack.isEmpty()) throw new IllegalStateException("CBC case reservation exceeded");
    }
    public void collect(PitchOrientedContraptionEntity entity) {
        if(entity.level().isClientSide) return;
        Set<BlockPos> changed=new HashSet<>();
        for(var e:cannon.presentBlockEntities.entrySet()) if(at(e.getKey())!=null) {
            var behavior=at(e.getKey()); var info=behavior.block();
            if(info.state().getBlock() instanceof BigCartridgeBlock cartridge
                    && BigCartridgeBlock.getPowerFromData(info)==0 && count(2)<64) {
                var item=cartridge.getExtractedItem(info,entity.level().registryAccess());
                if(item.isEmpty()) continue;
                output(item.copyWithCount(1));behavior.removeBlock();changed.add(e.getKey());
            }
        }
        sync(entity,changed);
    }
    public boolean prepare(PitchOrientedContraptionEntity entity) {
        collect(entity);
        if(count(2)>=64 || at(cannon.getStartPos())==null) return false;
        // Preserve both inventory and bore until the proposed shot has a projectile and usable charge.
        Map<BlockPos,StructureBlockInfo> before=new HashMap<>();
        for(var p:cannon.presentBlockEntities.keySet()) if(at(p)!=null) {
            var info=at(p).block();
            before.put(p,new StructureBlockInfo(info.pos(),info.state(),info.nbt()==null?null:info.nbt().copy()));
        }
        ItemStack[] inventory=new ItemStack[128];
        for(int i=0;i<128;i++) inventory[i]=getStackInSlot(i).copy();
        boolean empty=before.values().stream().allMatch(info->info.state().isAir());
        if(empty) {
            loadGroup(entity,0);
            // CBCMS supports a single live barrel; a second round is optional when available.
            if(cannon.getClass().getName().endsWith("MountedDualCannonContraption")) loadGroup(entity,0);
        }
        int heads=0,cases=0;float charge=0;
        for(var p:before.keySet()) {
            var info=at(p).block();var block=info.state().getBlock();
            if(block instanceof BigCannonMunitionBlock && !(block instanceof BigCannonPropellantBlock)) {
                heads++;
                if(block instanceof IntegratedPropellantProjectile integrated) charge+=integrated.getChargePower();
            }
            if(block instanceof BigCannonPropellantBlock propellant) charge+=propellant.getChargePower(info);
        }
        // Never ram propellant alone or add an unnecessary charge to an integrated projectile.
        if(heads>0 && charge<=0) loadGroup(entity,1);
        charge=0;
        for(var p:before.keySet()) {
            var info=at(p).block();var block=info.state().getBlock();
            if(block instanceof BigCannonPropellantBlock propellant) charge+=propellant.getChargePower(info);
            if(block instanceof IntegratedPropellantProjectile integrated) charge+=integrated.getChargePower();
            if(block instanceof BigCartridgeBlock && BigCartridgeBlock.getPowerFromData(info)>0) cases++;
        }
        if(heads>0 && charge>0 && count(2)+cases<=64) return true;
        // Missing ammunition, invalid alignment or blocked bore must not consume buffered items.
        for(int i=0;i<128;i++) setStackInSlot(i,inventory[i]);
        before.forEach((p,info)->at(p).loadBlock(info));
        sync(entity,before.keySet());
        return false;
    }
    private void loadGroup(PitchOrientedContraptionEntity entity,int group) {
        var start=cannon.getStartPos();var axis=cannon.initialOrientation();
        for(int slot=group*64;slot<(group+1)*64;slot++) {
            var item=getStackInSlot(slot);if(item.isEmpty()) continue;
            if(!(item.getItem() instanceof BlockItem block) || !(block.getBlock() instanceof BigCannonMunitionBlock munition)) continue;
            // Never insert a second charge behind an existing propellant or spent case.
            var first=at(start);if(first==null) return;
            var old=first.block();
            if(group==1 && old.state().getBlock() instanceof BigCannonPropellantBlock) return;
            var info=munition.getHandloadingInfo(item,start,axis,entity.level().registryAccess());
            // Magazine loading replaces manual ramming; validate axis without the occupied-cell predicate.
            if(!munition.canBeLoaded(info.state(),axis.getAxis())) return;
            List<BlockPos> move=new ArrayList<>();BlockPos p=start;
            while(at(p)!=null&&!at(p).block().state().isAir()) {
                move.add(p);p=p.relative(axis);
                if(move.size()>cannon.presentBlockEntities.size()) return;
            }
            if(at(p)==null) return;
            // Preflight the entire transaction before modifying the live bore.
            for(int k=move.size()-1;k>=0;k--) {
                var from=move.get(k);var to=from.relative(axis);
                var src=at(from).block();
                if(!(src.state().getBlock() instanceof BigCannonMunitionBlock oldMunition)
                        || !oldMunition.canBeLoaded(src.state(),axis.getAxis())) return;
            }
            Set<BlockPos> changed=new HashSet<>();
            for(int k=move.size()-1;k>=0;k--) {
                var from=move.get(k);var to=from.relative(axis);var src=at(from).block();
                at(to).loadBlock(new StructureBlockInfo(to,src.state(),src.nbt()));changed.add(to);
            }
            first.loadBlock(info);setStackInSlot(slot,ItemStack.EMPTY);changed.add(start);sync(entity,changed);
            return;
        }
    }
    public void drop(PitchOrientedContraptionEntity entity) {
        if(entity.level().isClientSide) return;
        // Clear each slot before spawning, so repeated removal callbacks cannot duplicate items.
        for(int i=0;i<getSlots();i++) {
            var stack=getStackInSlot(i);setStackInSlot(i,ItemStack.EMPTY);
            if(!stack.isEmpty()) entity.spawnAtLocation(stack);
        }
    }
}
