package com.github.tartaricacid.touhoulittlemaid.gametest;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.compat.curios.CuriosCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.inventory.transfer.ItemStackHandler;
import com.github.tartaricacid.touhoulittlemaid.util.MaidFluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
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
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, MOD_ID);

    static {
        FUNCTIONS.register(MAID_SPAWN.getPath(), () -> TLMGameTests::tlmMaidSpawn);
        FUNCTIONS.register(BACKPACK_TRANSFER.getPath(), () -> TLMGameTests::backpackTransfer);
        FUNCTIONS.register(CURIOS_TOMBSTONE.getPath(), () -> TLMGameTests::curiosTombstone);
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
        if (CuriosCompat.isLoaded()) {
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

    private static void useItemOn(GameTestHelper helper, Player player, ItemStack stack, BlockPos relativePos, Direction face) {
        BlockPos absolutePos = helper.absolutePos(relativePos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolutePos), face, absolutePos, false);
        UseOnContext context = new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit);
        stack.useOn(context);
    }
}
