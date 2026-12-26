package com.ebl.core.fleet;

import dev.rew1nd.sableschematicapi.blueprint.SableBlueprint;
import dev.rew1nd.sableschematicapi.blueprint.SableBlueprintPlacer;
import dev.rew1nd.sableschematicapi.survival.BlueprintPlacementPlan;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import world.landfall.deepspace.planet.PlanetRegistry;

/** Deliver a curated, player-piloted ship only to empty, already available space. */
final class ShipDelivery {
    static String place(ServerPlayer player,FleetOrder.Offer offer) throws java.io.IOException {
        var world=player.serverLevel();
        boolean space=world.dimension().location().toString().equals("deepspace:space");
        if(!space && !world.dimension().equals(Level.OVERWORLD)) return "请在主世界或初始星系太空交付";
        var container=SubLevelContainer.getContainer(world);
        if(container==null)return "Sable 尚未就绪";
        try(var stream=ShipDelivery.class.getResourceAsStream("/fleet/"+offer.file()+".nbt")){
            if(stream==null)return "船厂没有该蓝图";
            var tag=NbtIo.readCompressed(stream,NbtAccounter.create(64L<<20));
            var decoded=SableBlueprint.loadWithDiagnostics(tag);
            var bp=decoded.blueprint();
            if(!decoded.diagnostics().isEmpty() || bp==null || bp.isEmpty() || bp.subLevels().size()!=1)
                return "蓝图存在缺失部件，已取消订单";
            // Resolve the player's world-space position even when their coordinates are inside a plot.
            var host=dev.ryanhcode.sable.Sable.HELPER.getContaining(world,player.blockPosition());
            var origin=host==null?player.position():host.logicalPose().transformPosition(player.position());
            Vec3 dir=Vec3.directionFromRotation(0,player.getYRot());
            var plan=BlueprintPlacementPlan.forLookTarget(bp,origin.add(dir.scale(54)).add(0,space?0:14,0),0);
            AABB box=plan.bounds().toMojang().inflate(2);
            if(!world.getWorldBorder().isWithinBounds(box) || box.intersects(player.getBoundingBox()))return "交付位置超出边界";
            for(var ship:container.getAllSubLevels())if(!ship.isRemoved() && box.intersects(ship.boundingBox().toMojang()))
                return "前方有其他船只，请换个方向";
            if(space){
                for(var planet:PlanetRegistry.getPlanetsForGalaxy(world.dimension()))
                    if(box.inflate(100).intersects(new AABB(planet.getBoundingBoxMin(),planet.getBoundingBoxMax())))
                        return "交付位置距天体或星门过近";
                for(var other:world.players()) if(box.intersects(other.getBoundingBox()))return "交付区内有玩家";
            } else {
                if(box.minY<world.getMinBuildHeight() || box.maxY>=world.getMaxBuildHeight()
                        || !world.hasChunksAt(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ)))
                    return "交付区尚未加载或高度不足";
                if(!world.getEntities(player,box).isEmpty())return "交付区内有实体";
                for(var pos:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ)))
                    if(!world.isEmptyBlock(pos))return "前方空间不足，请朝向开阔处";
            }
            var result=SableBlueprintPlacer.place(world,bp,plan);
            return result.subLevelUuidMap().isEmpty()?"船厂未能生成舰船":null;
        }
    }
}
