package com.github.tartaricacid.touhoulittlemaid.gametest;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.block.BlockMaidBeacon;
import com.github.tartaricacid.touhoulittlemaid.block.multiblock.MultiBlockAltar;
import com.github.tartaricacid.touhoulittlemaid.compat.curios.CuriosCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataComponent;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.inventory.transfer.ItemStackHandler;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityAltar;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityGarageKit;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityMaidBeacon;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityModelSwitcher;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityShrine;
import com.github.tartaricacid.touhoulittlemaid.tileentity.TileEntityStatue;
import com.github.tartaricacid.touhoulittlemaid.util.MaidFluidUtil;
import com.github.tartaricacid.touhoulittlemaid.util.PosListData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;
import java.util.function.Consumer;


public class TLMGameTests {
    private static final String MOD_ID = TouhouLittleMaid.MOD_ID;
    private static final Identifier MAID_SPAWN = Identifier.fromNamespaceAndPath(MOD_ID, "maid_spawn");
    private static final Identifier BACKPACK_TRANSFER = Identifier.fromNamespaceAndPath(MOD_ID, "backpack_transfer");
    private static final Identifier CURIOS_TOMBSTONE = Identifier.fromNamespaceAndPath(MOD_ID, "curios_tombstone");
    private static final Identifier LEGACY_TOMBSTONE = Identifier.fromNamespaceAndPath(MOD_ID, "legacy_tombstone");
    private static final Identifier MULTIBLOCK_EXPLOSION = Identifier.fromNamespaceAndPath(MOD_ID, "multiblock_explosion");
    private static final Identifier BLOCK_REMOVAL = Identifier.fromNamespaceAndPath(MOD_ID, "block_removal");
    private static final Identifier MAID_DEFENSE = Identifier.fromNamespaceAndPath(MOD_ID, "maid_defense");
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, MOD_ID);

    static {
        FUNCTIONS.register(MAID_SPAWN.getPath(), () -> TLMGameTests::tlmMaidSpawn);
        FUNCTIONS.register(BACKPACK_TRANSFER.getPath(), () -> TLMGameTests::backpackTransfer);
        FUNCTIONS.register(CURIOS_TOMBSTONE.getPath(), () -> TLMGameTests::curiosTombstone);
        FUNCTIONS.register(LEGACY_TOMBSTONE.getPath(), () -> TLMGameTests::legacyTombstone);
        FUNCTIONS.register(MULTIBLOCK_EXPLOSION.getPath(), () -> TLMGameTests::multiblockExplosion);
        FUNCTIONS.register(BLOCK_REMOVAL.getPath(), () -> TLMGameTests::blockRemoval);
        FUNCTIONS.register(MAID_DEFENSE.getPath(), () -> TLMGameTests::maidDefense);
    }

    public static void register(IEventBus bus) {
        FUNCTIONS.register(bus);
        bus.addListener(TLMGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(Identifier.fromNamespaceAndPath(MOD_ID, "default"));
        var data = new TestData<>(environment, Identifier.fromNamespaceAndPath(MOD_ID, "game_test"), 40, 0, true);
        event.registerTest(MAID_SPAWN, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, MAID_SPAWN), data));
        event.registerTest(BACKPACK_TRANSFER, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, BACKPACK_TRANSFER), data));
        event.registerTest(LEGACY_TOMBSTONE, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, LEGACY_TOMBSTONE), data));
        event.registerTest(MULTIBLOCK_EXPLOSION, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, MULTIBLOCK_EXPLOSION), data));
        event.registerTest(BLOCK_REMOVAL, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, BLOCK_REMOVAL), data));
        event.registerTest(MAID_DEFENSE, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, MAID_DEFENSE), data));
        if (CuriosCompat.isLoadedOrEnable()) {
            event.registerTest(CURIOS_TOMBSTONE, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, CURIOS_TOMBSTONE), data));
        }
    }


    public static void tlmMaidSpawn(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.DEFAULT_MODE);
        ItemStack smartSlab = InitItems.SMART_SLAB_INIT.get().getDefaultInstance();
        player.setItemInHand(InteractionHand.MAIN_HAND, smartSlab);

        // 在中心位置放置女仆
        BlockPos groundPos = new BlockPos(7, 1, 7);
        useItemOn(helper, player, smartSlab, groundPos, Direction.UP);

        // 女仆生成在 groundPos 上方，延迟 2 tick 后验证
        helper.runAfterDelay(2, () -> {
            List<EntityMaid> entities = helper.getEntities(InitEntities.MAID.get(), groundPos.above(), 1);
            helper.assertTrue(entities.size() == 1, "The smart slab should spawn one maid");
            EntityMaid maid = entities.getFirst();
            maid.getSchedulePos().setHomeModeEnable(maid, maid.blockPosition());
            maid.setHomeModeEnable(true);
            helper.succeed();
        });
    }

    private static void backpackTransfer(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(2);
        var registries = helper.getLevel().registryAccess();
        var legacy = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        legacy.putInt("Size", 2);
        legacy.list("Items", ItemStackWithSlot.CODEC).add(new ItemStackWithSlot(1, Items.APPLE.getDefaultInstance()));
        inventory.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, legacy.buildResult()));
        helper.assertTrue(inventory.getStackInSlot(1).is(Items.APPLE), "Legacy inventory slot was not restored");

        var tank = new FluidStacksResourceHandler(1, 10_000);
        ItemStack waterBucket = Items.WATER_BUCKET.getDefaultInstance();
        MaidFluidUtil.bucketToTank(waterBucket, tank, inventory);
        helper.assertTrue(waterBucket.isEmpty() && tank.getResource(0).is(Fluids.WATER) && tank.getAmountAsInt(0) == 1000,
                "Emptying the water bucket must consume the item and fill the tank");
        helper.assertTrue(inventory.getStackInSlot(0).is(Items.BUCKET), "The empty bucket must go back into the backpack");

        inventory.setStackInSlot(0, Items.STONE.getDefaultInstance());
        ItemStack emptyBucket = Items.BUCKET.getDefaultInstance();
        MaidFluidUtil.tankToBucket(emptyBucket, tank, inventory);
        helper.assertTrue(emptyBucket.is(Items.BUCKET) && tank.getAmountAsInt(0) == 1000,
                "A full backpack must roll back the transfer");

        inventory.setStackInSlot(0, ItemStack.EMPTY);
        MaidFluidUtil.tankToBucket(emptyBucket, tank, inventory);
        helper.assertTrue(emptyBucket.isEmpty() && tank.getAmountAsInt(0) == 0 && inventory.getStackInSlot(0).is(Items.WATER_BUCKET),
                "Filling the bucket should consume it and return the filled item");
        helper.succeed();
    }

    private static void curiosTombstone(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.DEFAULT_MODE);
        EntityMaid maid = helper.spawn(InitEntities.MAID.get(), new BlockPos(7, 2, 7));
        maid.tame(player);

        var inventory = CuriosApi.getCuriosInventory(maid).orElseThrow();
        var ring = inventory.getStacksHandler("ring").orElseThrow().getStacks();
        var charm = inventory.getStacksHandler("charm").orElseThrow().getStacks();
        ring.setStackInSlot(0, new ItemStack(Items.DIAMOND, 2));
        helper.assertTrue(charm.getStackInSlot(0).isEmpty(), "The maid must have an empty Curios slot");

        var level = helper.getLevel();
        maid.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE);

        List<EntityTombstone> tombstones = helper.getEntities(InitEntities.TOMBSTONE.get());
        helper.assertTrue(tombstones.size() == 1, "The maid should leave one tombstone");
        helper.assertTrue(ring.getStackInSlot(0).isEmpty(), "The Curios item should be removed from the maid");
        tombstones.getFirst().interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 2, "The tombstone should return the full Curios stack");
        helper.succeed();
    }

    private static void legacyTombstone(GameTestHelper helper) {
        var level = helper.getLevel();
        Player owner = helper.makeMockPlayer(GameType.DEFAULT_MODE);
        EntityTombstone tombstone = helper.spawn(InitEntities.TOMBSTONE.get(), new BlockPos(7, 2, 7));
        var legacy = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        legacy.putIntArray("OwnerId", UUIDUtil.uuidToIntArray(owner.getUUID()));
        legacy.putString("MaidName", "\"Legacy Maid\"");
        legacy.child("TombstoneItems").list("Items", ItemStackWithSlot.CODEC)
                .add(new ItemStackWithSlot(255, new ItemStack(Items.DIAMOND, 2)));
        tombstone.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), legacy.buildResult()));
        helper.assertTrue(tombstone.getMaidName().getString().equals("Legacy Maid"), "The legacy maid name should load");
        tombstone.interact(owner, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(owner.getInventory().countItem(Items.DIAMOND) == 2, "The legacy owner should reclaim the full stack");
        helper.succeed();
    }

    private static void multiblockExplosion(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos altar = helper.absolutePos(new BlockPos(4, 2, 4));
        BlockPos pillar = altar.east();
        level.setBlockAndUpdate(altar, InitBlocks.ALTAR.get().defaultBlockState());
        level.setBlockAndUpdate(pillar, InitBlocks.ALTAR.get().defaultBlockState());
        PosListData altarBlocks = new PosListData();
        altarBlocks.add(altar);
        altarBlocks.add(pillar);

        var legacy = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        CompoundTag data = new CompoundTag();
        data.putBoolean("CanPlaceItem", true);
        data.putBoolean("IsRender", true);
        data.putString("Direction", "west");
        data.putInt("StorageBlockStateId", 135); // 1.21.1 spruce_log[axis=z]
        data.put("StorageBlockList", altarBlocks.serialize());
        data.put("CanPlaceItemPosList", altarBlocks.serialize());
        var forgeData = legacy.child("NeoForgeData");
        forgeData.store(data);
        forgeData.child("StorageItem").list("Items", ItemStackWithSlot.CODEC)
                .add(new ItemStackWithSlot(0, Items.EMERALD.getDefaultInstance()));
        var loaded = (TileEntityAltar) level.getBlockEntity(altar);
        loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), legacy.buildResult()));
        helper.assertTrue(loaded.isCanPlaceItem() && loaded.isRender() && loaded.getDirection() == Direction.WEST
                && loaded.getCanPlaceItemPosList().getData().equals(altarBlocks.getData()), "The legacy altar layout should load");
        helper.assertTrue(loaded.getStorageItem().is(Items.EMERALD), "The legacy offering should load");
        helper.assertTrue(loaded.getStorageState().equals(Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)),
                "The original type and axis should survive migration");
        legacy.child("AltarData").putInt("StorageBlockStateId", 0);
        loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), legacy.buildResult()));
        helper.assertTrue(loaded.getStorageItem().is(Items.EMERALD) && loaded.getStorageState().is(Blocks.SPRUCE_LOG),
                "The legacy data should survive an earlier save with an empty altar layout");
        var saved = loaded.saveWithoutMetadata(level.registryAccess());
        loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
        helper.assertTrue(loaded.getStorageItem().is(Items.EMERALD) && loaded.getStorageState().is(Blocks.SPRUCE_LOG),
                "Saving the migrated altar should preserve its offering and original state");
        ((TileEntityAltar) level.getBlockEntity(pillar)).setForgeData(Blocks.OAK_LOG.defaultBlockState(), false, false,
                Direction.WEST, altarBlocks, new PosListData());

        BlockPos statue = helper.absolutePos(new BlockPos(8, 2, 4));
        level.setBlockAndUpdate(statue, InitBlocks.STATUE.get().defaultBlockState());
        level.setBlockAndUpdate(statue.above(), InitBlocks.STATUE.get().defaultBlockState());
        ((TileEntityStatue) level.getBlockEntity(statue)).setForgeData(TileEntityStatue.Size.SMALL, true, statue,
                Direction.NORTH, List.of(statue, statue.above()), null);
        for (BlockPos hit : List.of(altar, statue)) {
            var explosion = new ServerExplosion(level, null, null, null, Vec3.atCenterOf(hit), 2, false, Explosion.BlockInteraction.DESTROY);
            level.getBlockState(hit).onExplosionHit(level, hit, explosion, (stack, pos) -> {});
            helper.assertTrue(level.getBlockState(hit).isAir(), "The hit block should be destroyed");
        }
        helper.assertTrue(level.getBlockState(pillar).is(Blocks.OAK_LOG) && level.getBlockState(statue.above()).is(Blocks.CLAY),
                "The unhit parts should revert to their original blocks");
        helper.assertItemEntityPresent(Items.EMERALD);

        BlockPos fallback = helper.absolutePos(new BlockPos(12, 2, 8));
        level.setBlockAndUpdate(fallback, InitBlocks.ALTAR.get().defaultBlockState());
        var template = new MultiBlockAltar().getTemplate(level, Direction.WEST).palettes.getFirst().blocks();
        var wool = template.stream().filter(part -> part.state().is(Blocks.WOOL.red())).findFirst().orElseThrow();
        BlockPos origin = fallback.subtract(wool.pos());
        PosListData legacyPositions = new PosListData();
        template.forEach(part -> legacyPositions.add(origin.offset(part.pos())));
        var unknown = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        var unknownData = new CompoundTag();
        unknownData.putInt("StorageBlockStateId", 100_000);
        unknownData.putString("Direction", "west");
        unknownData.put("StorageBlockList", legacyPositions.serialize());
        unknown.store("NeoForgeData", CompoundTag.CODEC, unknownData);
        var fallbackAltar = (TileEntityAltar) level.getBlockEntity(fallback);
        fallbackAltar.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), unknown.buildResult()));
        helper.assertTrue(fallbackAltar.getStorageState().equals(wool.state()), "An unknown material should use the matching template block");
        helper.succeed();
    }

    private static void blockRemoval(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos shrine = helper.absolutePos(new BlockPos(4, 2, 4));
        level.setBlockAndUpdate(shrine, InitBlocks.SHRINE.get().defaultBlockState());
        ((TileEntityShrine) level.getBlockEntity(shrine)).insertStorageItem(InitItems.FILM.get().getDefaultInstance());
        level.destroyBlock(shrine, true, null);
        helper.assertItemEntityPresent(InitItems.FILM.get());

        BlockPos kit = shrine.east(2);
        level.setBlockAndUpdate(kit, InitBlocks.GARAGE_KIT.get().defaultBlockState());
        ((TileEntityGarageKit) level.getBlockEntity(kit)).setData(Direction.NORTH, new CompoundTag());
        level.destroyBlock(kit, true, null);

        BlockPos switcher = kit.east(2);
        level.setBlockAndUpdate(switcher, InitBlocks.MODEL_SWITCHER.get().defaultBlockState());
        ((TileEntityModelSwitcher) level.getBlockEntity(switcher)).setIndex(3);
        level.destroyBlock(switcher, true, null);

        BlockPos beacon = switcher.east(2);
        var beaconState = InitBlocks.MAID_BEACON.get().defaultBlockState();
        level.setBlock(beacon, beaconState.setValue(BlockMaidBeacon.POSITION, BlockMaidBeacon.Position.DOWN), 0);
        level.setBlock(beacon.above(), beaconState.setValue(BlockMaidBeacon.POSITION, BlockMaidBeacon.Position.UP_N_S), 0);
        helper.assertTrue(level.getBlockEntity(beacon.above()) instanceof TileEntityMaidBeacon, "The upper beacon should own the data");
        level.destroyBlock(beacon.above(), true, null);

        var drops = helper.getEntities(EntityTypes.ITEM).stream().map(entity -> entity.getItem()).toList();
        helper.assertTrue(drops.stream().filter(stack -> stack.is(InitItems.GARAGE_KIT.get()) && stack.has(InitDataComponent.MAID_INFO)).count() == 1,
                "The garage kit should drop with its data");
        helper.assertTrue(drops.stream().filter(stack -> stack.is(InitItems.MODEL_SWITCHER.get())).count() == 1
                        && drops.stream().anyMatch(stack -> stack.is(InitItems.MODEL_SWITCHER.get()) && stack.has(InitDataComponent.STORAGE_DATA_TAG)),
                "The switcher should drop once, with its data");
        helper.assertTrue(drops.stream().filter(stack -> stack.is(InitItems.MAID_BEACON.get()) && stack.has(InitDataComponent.STORAGE_DATA_TAG)).count() == 1,
                "The beacon should drop with its data");
        helper.succeed();
    }

    private static void maidDefense(GameTestHelper helper) {
        var level = helper.getLevel();
        Player owner = helper.makeMockPlayer(GameType.DEFAULT_MODE);
        EntityMaid maid = helper.spawn(InitEntities.MAID.get(), new BlockPos(4, 2, 4));
        maid.tame(owner);
        float health = maid.getHealth();
        maid.hurtServer(level, level.damageSources().playerAttack(owner), 10);
        helper.assertTrue(maid.getHealth() == health - 2, "Damage from the owner should be capped at two");

        EntityMaid shieldMaid = helper.spawn(InitEntities.MAID.get(), new BlockPos(8, 2, 4));
        shieldMaid.setYHeadRot(0);
        shieldMaid.setItemInHand(InteractionHand.OFF_HAND, Items.SHIELD.getDefaultInstance());
        var arrow = helper.spawn(EntityTypes.ARROW, new BlockPos(8, 2, 6));
        var projectile = level.damageSources().arrow(arrow, null);
        shieldMaid.hurtServer(level, projectile, 4);
        helper.assertTrue(shieldMaid.isBlocking() && shieldMaid.getHealth() == shieldMaid.getMaxHealth(),
                "The offhand shield should block the first frontal projectile");

        EntityMaid nimbleMaid = helper.spawn(InitEntities.MAID.get(), new BlockPos(10, 2, 4));
        ItemStack fabric = InitItems.NIMBLE_FABRIC.get().getDefaultInstance();
        nimbleMaid.getMaidBauble().setStackInSlot(0, fabric);
        nimbleMaid.hurtServer(level, projectile, 4);
        helper.assertTrue(fabric.getDamageValue() == 1 && nimbleMaid.getHealth() == nimbleMaid.getMaxHealth(),
                "Nimble fabric should consume durability and cancel the hit");
        helper.succeed();
    }

    private static void useItemOn(GameTestHelper helper, Player player, ItemStack stack, BlockPos relativePos, Direction face) {
        BlockPos absolutePos = helper.absolutePos(relativePos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolutePos), face, absolutePos, false);
        UseOnContext context = new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit);
        stack.useOn(context);
    }
}
