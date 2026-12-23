package com.baisylia.modestmining.entity.custom;

import com.baisylia.modestmining.ModestMining;
import com.baisylia.modestmining.entity.ai.LeadGolemFleeGoal;
import com.baisylia.modestmining.entity.ai.LeadGolemFollowOwnerGoal;
import com.baisylia.modestmining.item.ModItems;
import com.baisylia.modestmining.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class LeadGolemEntity extends AbstractGolem {
    public static final ResourceKey<LootTable> BASTION_HOARD = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "chests/lead_golem_bastion"));

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(LeadGolemEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    public static final int STORAGE_SIZE = 9;
    private static final float LEAD_INGOT_HEAL_AMOUNT = 50.0F;
    private static final float NATURAL_HEALTH = 8.0F;
    private static final double PIGLIN_ANGER_RANGE = 32.0;
    private static final TargetingConditions PIGLIN_ANGER_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();

    private final SimpleContainer storage = new SimpleContainer(STORAGE_SIZE) {
        @Override
        public boolean stillValid(Player player) {
            return LeadGolemEntity.this.isAlive() && player.canInteractWithEntity(LeadGolemEntity.this, 4.0);
        }
    };

    private boolean natural;
    @Nullable
    private ResourceKey<LootTable> lootTable;
    private long lootTableSeed;
    @Nullable
    private Vec3 fleeFrom;

    public LeadGolemEntity(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LeadGolemFleeGoal(this, 1.6));
        this.goalSelector.addGoal(2, new LeadGolemFollowOwnerGoal(this, 1.2));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER, Optional.empty());
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID owner) {
        this.entityData.set(DATA_OWNER, Optional.ofNullable(owner));
    }

    public boolean isOwnedBy(Player player) {
        return player.getUUID().equals(this.getOwnerUUID());
    }

    @Nullable
    public Player getOwner() {
        UUID owner = this.getOwnerUUID();
        return owner == null ? null : this.level().getPlayerByUUID(owner);
    }

    public void makeNatural(long lootSeed) {
        this.natural = true;
        this.setOwnerUUID(null);
        this.lootTable = BASTION_HOARD;
        this.lootTableSeed = lootSeed;
        this.setHealth(NATURAL_HEALTH);
        this.setPersistenceRequired();
    }

    public boolean isNatural() {
        return this.natural;
    }

    public SimpleContainer getStorage() {
        return this.storage;
    }

    private void unpackLootTable() {
        if (this.lootTable != null && this.level() instanceof ServerLevel serverLevel) {
            LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(this.lootTable);
            this.lootTable = null;
            table.fill(this.storage, new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.ORIGIN, this.position())
                    .create(LootContextParamSets.CHEST), this.lootTableSeed);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.unpackLootTable();
        Containers.dropContents(level, this, this.storage);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.LEAD_INGOT.get()) && !this.natural && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                this.heal(LEAD_INGOT_HEAL_AMOUNT);
                float pitch = 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
                this.playSound(ModSounds.LEAD_GOLEM_REPAIR.get(), 1.0F, pitch);
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (!this.level().isClientSide) {
            this.unpackLootTable();
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new DispenserMenu(id, inventory, this.storage), this.getDisplayName()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Crackiness.Level before = this.getCrackiness();
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) {
            if (this.getCrackiness() != before) {
                this.playSound(ModSounds.LEAD_GOLEM_DAMAGE.get(), 1.0F, 1.0F);
            }
            Vec3 from = source.getSourcePosition();
            this.fleeFrom = from != null ? from : this.position();
            if (source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof AbstractPiglin)) {
                this.angerNearbyPiglins(attacker);
            }
        }
        return hurt;
    }

    private void angerNearbyPiglins(LivingEntity attacker) {
        boolean universalAnger = this.level().getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER);
        for (AbstractPiglin piglin : this.level().getEntitiesOfClass(AbstractPiglin.class,
                this.getBoundingBox().inflate(PIGLIN_ANGER_RANGE))) {
            if (piglin.isBaby() || !PIGLIN_ANGER_TARGETING.test(piglin, attacker)) {
                continue;
            }
            Brain<?> brain = piglin.getBrain();
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            brain.setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, attacker.getUUID(), 600L);
            if (universalAnger && attacker instanceof Player) {
                brain.setMemoryWithExpiry(MemoryModuleType.UNIVERSAL_ANGER, true, 600L);
            }
            if (piglin.distanceToSqr(attacker) > 16.0 * 16.0) {
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(attacker, 1.0F, 8));
            }
        }
    }

    @Nullable
    public Vec3 getFleeFrom() {
        return this.fleeFrom;
    }

    public void clearFleeFrom() {
        this.fleeFrom = null;
    }

    public Crackiness.Level getCrackiness() {
        return Crackiness.GOLEM.byFraction(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LEAD_GOLEM_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LEAD_GOLEM_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LEAD_GOLEM_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.LEAD_GOLEM_STEP.get(), 0.6F, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = this.getOwnerUUID();
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putBoolean("Natural", this.natural);
        ContainerHelper.saveAllItems(tag, this.storage.getItems(), this.registryAccess());
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.location().toString());
            tag.putLong("LootTableSeed", this.lootTableSeed);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.natural = tag.getBoolean("Natural");
        ContainerHelper.loadAllItems(tag, this.storage.getItems(), this.registryAccess());
        if (tag.contains("LootTable", 8)) {
            this.lootTable = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(tag.getString("LootTable")));
            this.lootTableSeed = tag.getLong("LootTableSeed");
        }
    }
}
