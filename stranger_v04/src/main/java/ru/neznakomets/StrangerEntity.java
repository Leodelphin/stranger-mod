package ru.neznakomets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Незнакомец: ищет двери и окна, а у окна задерживается и наблюдает за игроком. */
public class StrangerEntity extends PathfinderMob {
    private BlockPos watchedDoor;
    private int doorOpenTicks;
    private int doorSearchCooldown;
    private int doorVisitCooldown;
    private BlockPos watchedWindow;
    private int windowPeekTicks;
    private int windowSearchCooldown;
    private int windowVisitCooldown;
    public StrangerEntity(EntityType<? extends StrangerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        if (doorOpenTicks > 0) {
            doorOpenTicks--;
            if (doorOpenTicks == 0 && watchedDoor != null) {
                closeDoor(watchedDoor);
                watchedDoor = null;
                doorVisitCooldown = 160;
            }
            return;
        }
        if (doorVisitCooldown > 0) doorVisitCooldown--;
        if (doorSearchCooldown > 0) doorSearchCooldown--;
        if (windowVisitCooldown > 0) windowVisitCooldown--;
        if (windowSearchCooldown > 0) windowSearchCooldown--;

        // Незнакомец задерживается у стекла и смотрит на ближайшего игрока.
        if (windowPeekTicks > 0) {
            windowPeekTicks--;
            Player player = nearestPlayer();
            if (player != null) getLookControl().setLookAt(player, 30.0F, 30.0F);
            else if (watchedWindow != null) getLookControl().setLookAt(
                    watchedWindow.getX() + 0.5, watchedWindow.getY() + 0.5,
                    watchedWindow.getZ() + 0.5, 20.0F, 20.0F);
            getNavigation().stop();
            if (windowPeekTicks == 0) {
                watchedWindow = null;
                windowVisitCooldown = 240;
            }
            return;
        }

        if (watchedWindow != null) {
            if (!isWindow(level().getBlockState(watchedWindow))) {
                watchedWindow = null;
            } else if (distanceToSqr(watchedWindow.getX() + 0.5, watchedWindow.getY() + 0.5,
                    watchedWindow.getZ() + 0.5) < 4.0) {
                windowPeekTicks = 100;
                getNavigation().stop();
                return;
            } else {
                return;
            }
        }

        if (windowSearchCooldown == 0 && windowVisitCooldown == 0) {
            windowSearchCooldown = 40;
            BlockPos window = findNearbyWindow();
            if (window != null) {
                watchedWindow = window;
                BlockPos approach = window;
                double best = Double.MAX_VALUE;
                for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                    BlockPos candidate = window.offset(d[0], 0, d[1]);
                    if (!level().getBlockState(candidate).getCollisionShape(level(), candidate).isEmpty()) continue;
                    double distance = distanceToSqr(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                    if (distance < best) { best = distance; approach = candidate; }
                }
                getNavigation().moveTo(approach.getX() + 0.5, approach.getY(), approach.getZ() + 0.5, 0.8);
                return;
            }
        }

        if (watchedDoor != null) {
            BlockState state = level().getBlockState(watchedDoor);
            if (!state.hasProperty(DoorBlock.OPEN)) {
                watchedDoor = null;
                return;
            }
            if (distanceToSqr(watchedDoor.getX() + 0.5, watchedDoor.getY(), watchedDoor.getZ() + 0.5) < 3.2) {
                level().setBlock(watchedDoor, state.setValue(DoorBlock.OPEN, true), 3);
                doorOpenTicks = 35;
                getNavigation().stop();
                return;
            }
            return;
        }

        if (doorSearchCooldown == 0 && doorVisitCooldown == 0) {
            doorSearchCooldown = 30;
            BlockPos found = findNearbyDoor();
            if (found != null) {
                watchedDoor = found;
                getNavigation().moveTo(found.getX() + 0.5, found.getY(), found.getZ() + 0.5, 0.85);
            }
        }
    }

    private Player nearestPlayer() {
        return level().getNearestPlayer(this, 16.0);
    }

    private boolean isWindow(BlockState state) {
        return state.getBlock() instanceof AbstractGlassBlock || state.is(Blocks.GLASS_PANE);
    }

    private BlockPos findNearbyWindow() {
        BlockPos origin = blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -1, -8), origin.offset(8, 3, 8))) {
            BlockState state = level().getBlockState(pos);
            if (!isWindow(state)) continue;
            double distance = distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (distance < bestDistance) { bestDistance = distance; best = pos.immutable(); }
        }
        return best;
    }

    private BlockPos findNearbyDoor() {
        BlockPos origin = blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -2, -8), origin.offset(8, 2, 8))) {
            BlockState state = level().getBlockState(pos);
            if (!state.hasProperty(DoorBlock.OPEN) || state.getValue(DoorBlock.OPEN)) continue;
            double distance = distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    private void closeDoor(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        if (state.hasProperty(DoorBlock.OPEN) && state.getValue(DoorBlock.OPEN)) {
            level().setBlock(pos, state.setValue(DoorBlock.OPEN, false), 3);
        }
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 12.0f));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }
}
