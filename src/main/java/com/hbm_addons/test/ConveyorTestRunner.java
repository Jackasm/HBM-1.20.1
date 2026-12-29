package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.network.BlockConveyor.Kind;
import com.hbm.entity.item.EntityConveyorItem;
import com.hbm.items.ModItems;
import com.hbm.items.tool.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.level.BlockEvent;
import java.util.*;
import java.util.function.Consumer;

/** Серверная приёмка маршрутов, расхода, отката и реальной транспортировки стека. */
public final class ConveyorTestRunner extends TestRunner {
    private final BlockPos origin = new BlockPos(80, 180, 80);
    private FakePlayer player;
    private ItemEntity dropped;
    private EntityConveyorItem regular, express, curve, lift, chute, full, laneA, laneB;
    private BlockPos chestPos;
    public ConveyorTestRunner(ServerLevel level, String scenario) { super(level, scenario); }

    private BlockPos p(int x, int y, int z) { return origin.offset(x, y, z); }
    private void belt(BlockPos pos, Kind kind, Direction input) {
        level.setBlock(pos, BlockConveyor.of(kind).defaultBlockState().setValue(BlockConveyor.PATH, input.getOpposite().get3DDataValue()), 3);
    }
    private EntityConveyorItem moving(BlockPos pos, ItemStack stack) {
        var item = new EntityConveyorItem(level, new Vec3(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5), stack);
        item.setNeverPickUp();
        level.addFreshEntity(item); return item;
    }
    private ConveyorRoute.Plan route(Kind kind, BlockPos a, BlockPos b, int count) {
        return ConveyorRoute.plan(level, kind, a.below(), Direction.UP, b.below(), Direction.UP, Direction.SOUTH, count);
    }
    private void use(BlockPos pos, Direction side) {
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false);
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        player.getMainHandItem().useOn(context);
    }

    @Override public boolean tick(MinecraftServer server) {
        try {
            if (++tickCount == 1) {
                clearArea(origin, 20, 8, 20);
                player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "conveyor_test"));
                player.setPos(Vec3.atCenterOf(origin));
                player.getAbilities().mayBuild = true;
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CONVEYOR_REGULAR.get(), 64));
                var held = player.getMainHandItem();
                check("real_items", held.getItem() instanceof ItemConveyorWand
                        && ModItems.CONVEYOR_EXPRESS.get() instanceof ItemConveyorWand
                        && ModItems.CONVEYOR_DOUBLE.get() instanceof ItemConveyorWand
                        && ModItems.CONVEYOR_TRIPLE.get() instanceof ItemConveyorWand);
                var straight = route(Kind.REGULAR, p(0,0,0), p(6,0,0), 64);
                check("straight_plan", straight.valid() && straight.blocks().size() == 7);
                check("plan_is_pure", level.getBlockState(p(0,0,0)).isAir() && held.getCount() == 64);
                check("shortage", route(Kind.REGULAR,p(0,0,0),p(6,0,0),6).error().equals("shortage"));
                check("range_bound", route(Kind.REGULAR,p(0,0,0),p(300,0,0),256).error().equals("range"));
                var turn = route(Kind.REGULAR,p(0,0,0),p(5,0,4),64);
                check("bend_plan", turn.valid() && turn.blocks().stream().anyMatch(b -> BlockConveyor.turn(b.state()) > 0));
                check("regular_elevation", route(Kind.REGULAR,p(0,0,0),p(5,3,0),64).valid());
                for (Kind kind : List.of(Kind.EXPRESS,Kind.DOUBLE,Kind.TRIPLE))
                    check("horizontal_only_"+kind, route(kind,p(0,0,0),p(5,2,0),64).error().equals("vertical"));
                for (Kind kind : List.of(Kind.REGULAR,Kind.EXPRESS,Kind.DOUBLE,Kind.TRIPLE)) {
                    var single = route(kind,p(0,0,0),p(0,0,0),1);
                    check("single_"+kind, single.valid() && single.blocks().size()==1);
                    check("material_"+kind, ((BlockConveyor)single.blocks().get(0).state().getBlock()).material()
                            == switch(kind) {case EXPRESS->ModItems.CONVEYOR_EXPRESS.get();case DOUBLE->ModItems.CONVEYOR_DOUBLE.get();case TRIPLE->ModItems.CONVEYOR_TRIPLE.get();default->ModItems.CONVEYOR_REGULAR.get();});
                }
                ItemStack silk = new ItemStack(Items.DIAMOND_PICKAXE);
                silk.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH,1);
                for(Kind kind:Kind.values()) {
                    var block=BlockConveyor.of(kind);
                    for(ItemStack tool:List.of(new ItemStack(Items.DIAMOND_PICKAXE),silk)) {
                        var drops=Block.getDrops(block.defaultBlockState(),level,origin,null,player,tool);
                        check("drop_"+kind+"_"+(tool.isEnchanted()?"silk":"plain"),drops.size()==1 && drops.get(0).is(block.material()) && drops.get(0).getCount()==1);
                    }
                }
                // Отмена второго Forge-события должна вернуть и первый блок, и весь инвентарь.
                Consumer<BlockEvent.EntityPlaceEvent> cancel = e -> { if(e.getPos().equals(p(1,0,0))) e.setCanceled(true); };
                MinecraftForge.EVENT_BUS.addListener(cancel);
                try { check("event_cancel", !ItemConveyorWand.build(player,held,straight,7)); }
                finally { MinecraftForge.EVENT_BUS.unregister(cancel); }
                check("atomic_rollback", level.getBlockState(p(0,0,0)).isAir() && level.getBlockState(p(1,0,0)).isAir() && held.getCount()==64);
                level.setBlock(p(3,0,0),Blocks.STONE.defaultBlockState(),3);
                level.setBlock(p(6,0,0),Blocks.STONE.defaultBlockState(),3);
                check("obstructed_plan", !route(Kind.REGULAR,p(0,0,0),p(6,0,0),64).valid());
                check("stale_plan_preflight", !ItemConveyorWand.build(player,held,straight,7) && held.getCount()==64 && level.getBlockState(p(0,0,0)).isAir());
                level.removeBlock(p(3,0,0),false);
                level.removeBlock(p(6,0,0),false);
                check("build", ItemConveyorWand.build(player,held,straight,7));
                check("survival_cost", held.getCount()==57);
                check("direction", ((BlockConveyor)level.getBlockState(p(0,0,0)).getBlock()).output(level.getBlockState(p(0,0,0)))==Direction.EAST);
                player.getAbilities().instabuild=true;
                var creative=route(Kind.REGULAR,p(0,0,2),p(3,0,2),256);
                check("creative_build",ItemConveyorWand.build(player,held,creative,4) && held.getCount()==57);
                player.getAbilities().instabuild=false;
                // Два клика используют те же ID и не расходуют предмет на выборе начала.
                use(p(-5,-1,-5),Direction.UP);
                check("first_click",ItemConveyorWand.selected(held) && held.getCount()==57);
                use(p(-2,-1,-5),Direction.UP);
                check("second_click",!ItemConveyorWand.selected(held) && held.getCount()==53 && level.getBlockState(p(-5,0,-5)).is(ModBlocks.CONVEYOR.get()));
                use(p(-5,-1,-7),Direction.UP);
                held.getItem().use(level,player,InteractionHand.MAIN_HAND);
                check("air_cancel",!ItemConveyorWand.selected(held));
                player.setShiftKeyDown(true); use(p(-5,-1,-9),Direction.UP); player.setShiftKeyDown(false);
                check("sneak_single",level.getBlockState(p(-5,0,-9)).is(ModBlocks.CONVEYOR.get()) && held.getCount()==52);
                // При недостатке актуального инвентаря записанный маршрут не даёт бесплатных секций.
                var scarce=route(Kind.REGULAR,p(0,0,-10),p(6,0,-10),64);
                held.setCount(1);
                check("inventory_rechecked",!ItemConveyorWand.build(player,held,scarce,7) && level.getBlockState(p(0,0,-10)).isAir() && held.getCount()==1);
                held.setCount(52);
                chestPos=p(8,0,8);
                for(int x=0;x<8;x++) belt(p(x,0,8),Kind.REGULAR,Direction.WEST);
                level.setBlock(chestPos,Blocks.CHEST.defaultBlockState(),3);
                dropped=new ItemEntity(level,p(0,0,8).getX()+0.5,p(0,0,8).getY()+0.35,p(0,0,8).getZ()+0.5,new ItemStack(Items.IRON_INGOT,17));
                dropped.setDeltaMovement(Vec3.ZERO); dropped.setNeverPickUp(); level.addFreshEntity(dropped);
                for(int x=0;x<10;x++) {belt(p(x,0,10),Kind.REGULAR,Direction.WEST);belt(p(x,0,12),Kind.EXPRESS,Direction.WEST);}
                regular=moving(p(0,0,10),new ItemStack(Items.COPPER_INGOT));
                express=moving(p(0,0,12),new ItemStack(Items.GOLD_INGOT));
                // Поворот: запад -> юг; затем должна выйти на южную прямую.
                for(var b:route(Kind.REGULAR,p(-10,0,0),p(-6,0,4),64).blocks()) level.setBlock(b.pos(),b.state(),3);
                curve=moving(p(-10,0,0),new ItemStack(Items.DIAMOND));
                for(int y=0;y<4;y++) {belt(p(-12,y,8),Kind.LIFT,Direction.WEST);belt(p(-15,y,6),Kind.CHUTE,Direction.WEST);}
                for(int x=-11;x<=-8;x++) belt(p(x,3,8),Kind.REGULAR,Direction.WEST);
                for(int x=-14;x<=-11;x++) belt(p(x,0,6),Kind.REGULAR,Direction.WEST);
                lift=moving(p(-12,0,8),new ItemStack(Items.EMERALD));
                chute=moving(p(-15,3,6),new ItemStack(Items.LAPIS_LAZULI));
                // Проверка полос и коэффициента скорости без накопления ошибок тиков.
                for(Kind kind:List.of(Kind.DOUBLE,Kind.TRIPLE)) {
                    var block=BlockConveyor.of(kind);var state=block.defaultBlockState().setValue(BlockConveyor.PATH,Direction.WEST.get3DDataValue());
                    Vec3 left=new Vec3(0.5,180.25,0.2),right=new Vec3(0.5,180.25,0.8);
                    check("lanes_"+kind,block.nextPosition(level,new BlockPos(0,180,0),state,left).z<0.5
                            && block.nextPosition(level,new BlockPos(0,180,0),state,right).z>0.5);
                }
                var state=BlockConveyor.of(Kind.REGULAR).defaultBlockState().setValue(BlockConveyor.PATH,4);
                var ex=BlockConveyor.of(Kind.EXPRESS).defaultBlockState().setValue(BlockConveyor.PATH,4);
                Vec3 centered=new Vec3(0.5,180.25,0.5);
                check("speed_x3",Math.abs(BlockConveyor.of(Kind.EXPRESS).nextPosition(level,new BlockPos(0,180,0),ex,centered).distanceTo(centered)
                        /BlockConveyor.of(Kind.REGULAR).nextPosition(level,new BlockPos(0,180,0),state,centered).distanceTo(centered)-3)<0.0001);
                // Полный сундук: остаток должен остаться на ленте.
                belt(p(0,0,15),Kind.REGULAR,Direction.WEST);
                level.setBlock(p(1,0,15),Blocks.CHEST.defaultBlockState(),3);
                var fullChest=(ChestBlockEntity)level.getBlockEntity(p(1,0,15));
                for(int i=0;i<fullChest.getContainerSize();i++) fullChest.setItem(i,new ItemStack(Items.STONE,64));
                full=moving(p(0,0,15),new ItemStack(Items.REDSTONE,9));
                full.lifespan=20;
                for(int x=-10;x<0;x++) belt(p(x,0,14),Kind.DOUBLE,Direction.WEST);
                laneA=new EntityConveyorItem(level,new Vec3(origin.getX()-9.5,origin.getY()+0.25,origin.getZ()+14.25),new ItemStack(Items.QUARTZ,9));
                laneB=new EntityConveyorItem(level,new Vec3(origin.getX()-9.5,origin.getY()+0.25,origin.getZ()+14.75),new ItemStack(Items.QUARTZ,11));
                laneA.setNeverPickUp();laneB.setNeverPickUp();level.addFreshEntity(laneA);level.addFreshEntity(laneB);
                // NBT сохраняет стек, UUID, возраст и принадлежность сущности.
                CompoundTag saved=regular.saveWithoutId(new CompoundTag());
                var restored=new EntityConveyorItem(com.hbm.entity.ModEntities.CONVEYOR_ITEM.get(),level);restored.load(saved);
                check("entity_nbt",restored.getItem().is(Items.COPPER_INGOT) && restored.getUUID().equals(regular.getUUID()));
            }
            if(tickCount==25) {
                check("captured_drop",!dropped.isAlive());
                check("lanes_do_not_merge",laneA.isAlive() && laneB.isAlive() && laneA.getItem().getCount()==9 && laneB.getItem().getCount()==11);
                check("express_faster",express.getX()-p(0,0,12).getX()>2*(regular.getX()-p(0,0,10).getX()));
                check("chute_descends",chute.getY()<origin.getY()+2);
                // Демонтаж не удаляет перевозимый стек.
                BlockPos under=regular.blockPosition();level.removeBlock(under,false);
            }
            if(tickCount==35) check("broken_belt_releases",regular.isAlive() && !regular.isNoGravity() && regular.getItem().getCount()==1);
            if(tickCount==60) check("full_inventory_wait",full.isAlive() && full.getItem().getCount()==9 && full.getX()<p(1,0,15).getX());
            if(tickCount==70) ((ChestBlockEntity)level.getBlockEntity(p(1,0,15))).setItem(0,new ItemStack(Items.REDSTONE,60));
            if(tickCount==90) {
                check("partial_insert",full.isAlive() && full.getItem().getCount()==5
                        && ((ChestBlockEntity)level.getBlockEntity(p(1,0,15))).getItem(0).getCount()==64);
            }
            if(tickCount==100) ((ChestBlockEntity)level.getBlockEntity(p(1,0,15))).setItem(1,ItemStack.EMPTY);
            if(tickCount==90) check("lift_transport",lift.getX()>p(-12,0,8).getX()+1 && lift.getY()>origin.getY()+2.5);
            if(tickCount==175) {
                var chest=(ChestBlockEntity)level.getBlockEntity(chestPos);
                int received=0;for(int i=0;i<chest.getContainerSize();i++) if(chest.getItem(i).is(Items.IRON_INGOT)) received+=chest.getItem(i).getCount();
                check("inventory_delivery_exact",received==17);
                check("turn_transport",curve.getZ()>p(-6,0,3).getZ() && curve.getItem().is(Items.DIAMOND));
                check("remainder_delivery",!full.isAlive() && ((ChestBlockEntity)level.getBlockEntity(p(1,0,15))).getItem(1).getCount()==5);
                level.removeBlock(full.blockPosition(),false);
                checkPickupAndRiders();
                metric("checks",checks.size());
                finish(checks.stream().allMatch(c -> c.pass));return true;
            }
            return false;
        } catch(Throwable e) { e.printStackTrace();check("exception",false);finish(false);return true; }
    }

    private void checkPickupAndRiders() {
        BlockPos pos = p(5, 0, 0);
        belt(pos, Kind.REGULAR, Direction.WEST);
        var state = level.getBlockState(pos);
        var conveyor = (BlockConveyor) state.getBlock();
        Vec3 surface = Vec3.atBottomCenterOf(pos).add(0, BlockConveyor.SURFACE_HEIGHT, 0);
        var cargo = new EntityConveyorItem(level, surface, new ItemStack(Items.SUGAR, 4));
        cargo.setNoPickUpDelay();
        level.addFreshEntity(cargo);
        player.getInventory().clearContent();
        player.setPos(surface);
        cargo.playerTouch(player);
        check("belt_prevents_touch_pickup", cargo.isAlive() && cargo.getItem().getCount() == 4
                && !player.getInventory().contains(new ItemStack(Items.SUGAR)));

        var pig = EntityType.PIG.create(level);
        pig.setPos(surface.add(-2, 0, 0));
        level.removeBlock(pos.north(), false);
        ItemEntity loose = new ItemEntity(level, surface.x, surface.y, surface.z - 1, new ItemStack(Items.SUGAR));
        level.addFreshEntity(loose);
        var lodestone = (com.hbm.items.armor.ItemModLodestone) ModItems.LODESTONE.get();
        lodestone.modUpdate(pig, new ItemStack(lodestone));
        check("magnet_skips_only_belt_cargo", cargo.getDeltaMovement().equals(Vec3.ZERO)
                && loose.getDeltaMovement().lengthSqr() > 0);
        loose.discard();

        var hit = new BlockHitResult(surface, Direction.UP, pos, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        check("held_item_does_not_pick_up", conveyor.use(state, level, pos, player, InteractionHand.MAIN_HAND, hit)
                == InteractionResult.PASS && cargo.isAlive());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check("empty_hand_picks_up_belt_cargo", conveyor.use(state, level, pos, player, InteractionHand.MAIN_HAND, hit)
                == InteractionResult.CONSUME && !cargo.isAlive()
                && player.getInventory().countItem(Items.SUGAR) == 4);

        player.setOnGround(true);
        BlockConveyor.moveRider(player);
        check("regular_belt_carries_player", Math.abs(player.getX() - surface.x - 0.0625) < 1E-6);

        belt(pos, Kind.EXPRESS, Direction.WEST);
        pig.setPos(surface);
        pig.setNoAi(true);
        pig.setOnGround(true);
        pig.tick();
        check("express_belt_carries_mob", Math.abs(pig.getX() - surface.x - 0.1875) < 1E-6);
        pig.setPos(surface);
        pig.setOnGround(false);
        BlockConveyor.moveRider(pig);
        check("airborne_mob_not_carried", pig.getX() == surface.x);

        belt(pos, Kind.LIFT, Direction.EAST);
        pig.setPos(Vec3.atBottomCenterOf(pos.above()));
        pig.setOnGround(true);
        BlockConveyor.moveRider(pig);
        check("vertical_belt_not_carrying_mob", pig.getX() == surface.x && pig.getY() == pos.getY() + 1);

        boolean oldExtensions = com.hbm_addons.config.AddonConfig.enableConveyorExtensions;
        try {
            com.hbm_addons.config.AddonConfig.enableConveyorExtensions = false;
            belt(pos, Kind.REGULAR, Direction.WEST);
            var baseState = level.getBlockState(pos);
            player.setPos(surface);
            player.setOnGround(true);
            BlockConveyor.moveRider(player);
            check("extensions_off_no_rider", player.getX() == surface.x);
            var cargoOff = new EntityConveyorItem(level, surface, new ItemStack(Items.SUGAR, 3));
            cargoOff.setNoPickUpDelay();
            level.addFreshEntity(cargoOff);
            check("extensions_off_no_manual_pickup",
                    conveyor.use(baseState, level, pos, player, InteractionHand.MAIN_HAND, hit)
                            == InteractionResult.PASS && cargoOff.isAlive());
            pig.setPos(surface.add(-2, 0, 0));
            cargoOff.setDeltaMovement(Vec3.ZERO);
            lodestone.modUpdate(pig, new ItemStack(lodestone));
            check("extensions_off_no_magnet_filter", cargoOff.getDeltaMovement().lengthSqr() > 0);
            check("extensions_off_base_transport",
                    conveyor.nextPosition(level, pos, baseState, surface).distanceToSqr(surface) > 0);
            int before = player.getInventory().countItem(Items.SUGAR);
            cargoOff.playerTouch(player);
            check("extensions_off_normal_pickup", !cargoOff.isAlive()
                    && player.getInventory().countItem(Items.SUGAR) == before + 3);
            cargoOff.discard();
        } finally {
            com.hbm_addons.config.AddonConfig.enableConveyorExtensions = oldExtensions;
        }
    }
}
