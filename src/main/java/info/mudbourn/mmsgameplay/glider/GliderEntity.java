package info.mudbourn.mmsgameplay.glider;

import java.util.Optional;
import net.minecraft.advancements.triggers.DistanceTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class GliderEntity extends Entity {

    public static final DistanceTrigger FLY_WITH_GLIDER = new DistanceTrigger();

    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(
        GliderEntity.class,
        EntityDataSerializers.FLOAT
    );

    private static final EntityDataAccessor<ItemStack> MODEL_STACK = SynchedEntityData.defineId(
        GliderEntity.class,
        EntityDataSerializers.ITEM_STACK
    );

    private static final float ROLL_STEP = 0.008726646F;

    private ItemStack itemStack = ItemStack.EMPTY;

    private int damageTimer;

    private int lastAttack = -999;

    private int soundTimer;

    private int attacks;

    private boolean noDamage = false;

    private boolean hasLanded = false;

    private Vec3 startingPosition = Vec3.ZERO;

    public GliderEntity(EntityType<?> type, Level level) {
        super(
            type,
            level
        );

        this.setInvisible(true);

        this.setItemStack(GlideItems.HANG_GLIDER.getDefaultInstance());
    }

    // Creation //
        public static boolean create(ServerLevel level, LivingEntity rider, ItemStack stack, InteractionHand hand) {
            if (rider.isPassenger()) {
                return false;
            }

            boolean noDamage = rider instanceof Player player && player.isCreative();

            if (!noDamage) {
                stack.hurtAndBreak(
                    (int) Math.max(
                        0.0,
                        -rider.getDeltaMovement().y
                            * GlideConstants.INITIAL_VELOCITY_GLIDER_DAMAGE
                            * (90.0F - Math.abs(Math.clamp(rider.getXRot(), -30.0F, 80.0F)))
                            / 90.0
                    ),
                    rider,
                    hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND
                );
            }

            if (stack.isEmpty()) {
                return false;
            }

            GliderEntity entity = new GliderEntity(
                GlideEntities.GLIDER,
                level
            );

            EntityDimensions sitting = rider.getDimensions(Pose.SITTING);

            EntityDimensions current = rider.getDimensions(rider.getPose());

            entity.setItemStack(stack);

            entity.setPos(rider.position().add(
                0.0,
                current.height() - sitting.height(),
                0.0
            ));

            entity.startingPosition = entity.position();

            entity.setYRot(rider.getYRot());

            entity.setXRot(rider.getXRot());

            entity.setDeltaMovement(rider.getDeltaMovement().add(
                rider.getLookAngle()
                    .multiply(0.2, 0.02, 0.2)
                    .scale(rider.isShiftKeyDown() ? 2.0 : 1.0)
            ));

            entity.noDamage = noDamage;

            level.addFreshEntity(entity);

            entity.playSound(
                GlideSounds.HANG_GLIDER_OPENS.value(),
                0.8F,
                entity.random.nextFloat() * 0.2F + 1.2F
            );

            if (!rider.isShiftKeyDown()) {
                rider.startRiding(entity);
            }

            return true;
        }

        public static ItemStack createDispenser(BlockSource source, ItemStack stack) {
            Direction direction = source.state().getValue(DispenserBlock.FACING);

            ServerLevel level = source.level();

            Vec3 center = source.center();

            GliderEntity entity = new GliderEntity(
                GlideEntities.GLIDER,
                level
            );

            entity.setItemStack(stack.copyWithCount(1));

            entity.setPos(
                center.x,
                center.y - 0.5,
                center.z
            );

            entity.setYRot(direction.getAxis() == Direction.Axis.Y ? 0.0F : direction.toYRot());

            entity.setXRot(direction.getAxis() != Direction.Axis.Y ? 0.0F : (direction == Direction.UP ? -90 : 90));

            entity.setDeltaMovement(Vec3.atLowerCornerOf(direction.getUnitVec3i()).scale(0.6));

            level.addFreshEntity(entity);

            entity.playSound(
                GlideSounds.HANG_GLIDER_OPENS.value(),
                0.8F,
                entity.random.nextFloat() * 0.2F + 1.2F
            );

            stack.shrink(1);

            return stack;
        }
    // END Creation //

    // Stack //
        public void setItemStack(ItemStack stack) {
            this.itemStack = stack;

            if (stack.isEmpty()) {
                this.entityData.set(
                    MODEL_STACK,
                    ItemStack.EMPTY
                );

                return;
            }

            ItemStack model = stack.getItem().getDefaultInstance();

            model.set(
                DataComponents.DYED_COLOR,
                stack.get(DataComponents.DYED_COLOR)
            );

            model.set(
                DataComponents.BASE_COLOR,
                stack.get(DataComponents.BASE_COLOR)
            );

            model.set(
                DataComponents.ITEM_MODEL,
                stack.get(DataComponents.ITEM_MODEL)
            );

            model.set(
                DataComponents.CUSTOM_MODEL_DATA,
                stack.get(DataComponents.CUSTOM_MODEL_DATA)
            );

            this.entityData.set(
                MODEL_STACK,
                model
            );
        }

        public ItemStack getItemStack() {
            return this.itemStack;
        }

        public ItemStack getModelStack() {
            return this.entityData.get(MODEL_STACK);
        }

        public float getRoll() {
            return this.entityData.get(ROLL);
        }

        public boolean hasCurseOfBinding() {
            return EnchantmentHelper.has(
                this.itemStack,
                EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE
            );
        }

        public boolean hasLanded() {
            return this.hasLanded || this.isRemoved();
        }

        public void damageStack(int amount) {
            if (this.noDamage || !(this.level() instanceof ServerLevel level)) {
                return;
            }

            this.itemStack.hurtAndBreak(
                amount,
                level,
                null,
                item -> {
                    ItemStack old = this.itemStack;

                    old.grow(1);

                    this.setItemStack(ItemStack.EMPTY);

                    Entity passenger = this.getFirstPassenger();

                    if (passenger != null) {
                        passenger.stopRiding();
                    }

                    level.sendParticles(
                        new ItemParticleOption(
                            ParticleTypes.ITEM,
                            ItemStackTemplate.fromNonEmptyStack(old)
                        ),
                        this.getX(),
                        this.getY() + 0.5,
                        this.getZ(),
                        80,
                        1.0,
                        1.0,
                        1.0,
                        0.1
                    );

                    this.discard();
                }
            );
        }

        public void giveOrDrop(@Nullable Entity entity) {
            if (!(this.level() instanceof ServerLevel level) || this.isRemoved()) {
                return;
            }

            if (!(entity instanceof LivingEntity living && entity.isAlive())) {
                this.spawnAtLocation(
                    level,
                    this.itemStack
                );
            } else if (living.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
                living.setItemInHand(
                    InteractionHand.MAIN_HAND,
                    this.itemStack
                );
            } else if (living.getItemInHand(InteractionHand.OFF_HAND).isEmpty()) {
                living.setItemInHand(
                    InteractionHand.OFF_HAND,
                    this.itemStack
                );
            } else if (!(entity instanceof Player player && player.addItem(this.itemStack))) {
                this.spawnAtLocation(
                    level,
                    this.itemStack
                );
            }

            this.setItemStack(ItemStack.EMPTY);

            this.discard();
        }
    // END Stack //

    // Entity //
        @Override
        protected InterpolationHandler createInterpolationHandler() {
            return LinearInterpolationHandler.create(
                this,
                3
            );
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            builder.define(
                ROLL,
                0.0F
            );

            builder.define(
                MODEL_STACK,
                ItemStack.EMPTY
            );
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            if (source.is(DamageTypeTags.CAN_BREAK_ARMOR_STAND)) {
                if (this.tickCount - this.lastAttack > 30) {
                    this.attacks = 0;
                } else if (this.attacks == 2) {
                    this.giveOrDrop(this.getFirstPassenger());

                    this.discard();
                }

                this.attacks++;

                this.lastAttack = this.tickCount;

                float sign = Math.signum(this.getRoll());

                if (sign == 0.0F) {
                    sign = 1.0F;
                }

                this.entityData.set(
                    ROLL,
                    -sign * Math.min(Math.abs(this.getRoll() + 0.2F), 1.0F)
                );

                return true;
            }

            if (source.is(DamageTypeTags.ALWAYS_KILLS_ARMOR_STANDS)) {
                this.giveOrDrop(this.getFirstPassenger());

                this.discard();

                return true;
            }

            if (source.is(DamageTypeTags.IGNITES_ARMOR_STANDS)) {
                this.damageStack((int) (amount * 2.0F));

                return true;
            }

            return false;
        }

        @Override
        public boolean skipAttackInteraction(Entity attacker) {
            return false;
        }

        @Override
        protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
            return Vec3.ZERO;
        }

        @Override
        public boolean canBeHitByProjectile() {
            return false;
        }

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public InteractionResult interact(Player player, InteractionHand hand, Vec3 pos) {
            if (this.getFirstPassenger() != null) {
                return InteractionResult.FAIL;
            }

            player.startRiding(this);

            return InteractionResult.SUCCESS;
        }

        @Override
        protected void onBelowWorld() {
            if (GlideDimensionTags.isIn(this.level(), GlideDimensionTags.VOID_PICKUP)) {
                this.giveOrDrop(this.getFirstPassenger());

                return;
            }

            super.onBelowWorld();
        }

        @Override
        protected void readAdditionalSaveData(ValueInput input) {
            this.setItemStack(input.read("stack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));

            this.noDamage = input.getBooleanOr("no_damage", false);

            this.startingPosition = input.read("starting_position", Vec3.CODEC).orElse(this.position());
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {
            if (!this.itemStack.isEmpty()) {
                output.store(
                    "stack",
                    ItemStack.OPTIONAL_CODEC,
                    this.itemStack
                );
            }

            output.store(
                "starting_position",
                Vec3.CODEC,
                this.startingPosition
            );

            output.putBoolean(
                "no_damage",
                this.noDamage
            );
        }
    // END Entity //

    // Tick //
        @Override
        public void tick() {
            super.tick();

            if (!(this.level() instanceof ServerLevel level)) {
                return;
            }

            Entity passenger = this.getFirstPassenger();

            if (passenger != null && !passenger.isAlive()) {
                passenger.stopRiding();

                passenger = null;
            }

            if ((this.onGround() || passenger != null && passenger.onGround()) && this.tickCount > 10) {
                this.hasLanded = true;

                this.giveOrDrop(passenger);

                return;
            }

            this.updateRoll(passenger);

            int damageTimeout = level.dimension() == Level.NETHER ? 6 : 10;

            int damageFrequency = 2;

            int damage = 1;

            BlockPos.MutableBlockPos cursor = this.blockPosition().mutable();

            for (int i = 0; i < 32; i++) {
                BlockState state = level.getBlockState(cursor);

                if (state.is(Blocks.FIRE) || state.is(Blocks.CAMPFIRE) && i < 24) {
                    this.push(
                        0.0,
                        (32 - i) / 32.0F * GlideConstants.FIRE_BOOST,
                        0.0
                    );

                    damageFrequency = 1;
                } else if (state.is(Blocks.LAVA) && i < 6) {
                    this.push(
                        0.0,
                        (6 - i) / 6.0F * GlideConstants.LAVA_BOOST,
                        0.0
                    );

                    damageTimeout = 2;

                    damageFrequency = 1;

                    damage = 2;
                } else if (state.isFaceSturdy(level, cursor, Direction.UP)) {
                    break;
                }

                cursor.move(0, -1, 0);
            }

            double gravity = 0.068;

            if (level.isRainingAt(this.blockPosition())) {
                gravity = 0.09;
            } else if (GlideDimensionTags.isIn(level, GlideDimensionTags.HIGH_GRAVITY)) {
                gravity = 0.084;
            } else if (GlideDimensionTags.isIn(level, GlideDimensionTags.LOW_GRAVITY)) {
                gravity = 0.056;
            }

            this.checkFallDistanceAccumulation();

            if (passenger != null) {
                passenger.checkFallDistanceAccumulation();
            }

            Vec3 look = this.getLookAngle();

            float pitch = this.getXRot() * (float) (Math.PI / 180.0);

            double lookHorizontal = Math.sqrt(look.x * look.x + look.z * look.z);

            double horizontalVelocity = this.getDeltaMovement().horizontalDistance();

            double cosPitch = Math.cos(pitch);

            cosPitch = cosPitch * cosPitch * Math.min(1.0, look.length() / 0.4);

            Vec3 velocity = this.getDeltaMovement().add(
                0.0,
                gravity * (-1.0 + cosPitch * 0.75),
                0.0
            );

            if (velocity.y < 0.0 && lookHorizontal > 0.0) {
                double lift = velocity.y * -0.1 * cosPitch;

                velocity = velocity.add(
                    look.x * lift / lookHorizontal,
                    lift,
                    look.z * lift / lookHorizontal
                );
            }

            if (pitch < 0.0F && lookHorizontal > 0.0) {
                double climb = horizontalVelocity * -Mth.sin(pitch) * 0.04;

                velocity = velocity.add(
                    -look.x * climb / lookHorizontal,
                    climb * 3.2,
                    -look.z * climb / lookHorizontal
                );
            }

            if (lookHorizontal > 0.0) {
                velocity = velocity.add(
                    (look.x / lookHorizontal * horizontalVelocity - velocity.x) * 0.1,
                    0.0,
                    (look.z / lookHorizontal * horizontalVelocity - velocity.z) * 0.1
                );
            }

            if (this.isInLiquid()) {
                this.setDeltaMovement(velocity.multiply(0.8F, 0.8F, 0.8F));

                if (this.getDeltaMovement().horizontalDistance() < 0.04) {
                    if (passenger != null) {
                        passenger.stopRiding();
                    }

                    this.giveOrDrop(passenger);

                    return;
                }
            } else {
                this.setDeltaMovement(velocity.multiply(0.985F, 0.96F, 0.985F));
            }

            if (passenger instanceof ServerPlayer player) {
                this.playWind(player);

                FLY_WITH_GLIDER.trigger(
                    player,
                    this.startingPosition
                );
            }

            if (this.itemStack.getItem() instanceof HangGliderItem item) {
                item.tickGlider(
                    level,
                    this,
                    passenger,
                    this.itemStack
                );
            }

            this.move(
                MoverType.SELF,
                this.getDeltaMovement()
            );

            if (this.horizontalCollision && passenger != null) {
                double slowed = this.getDeltaMovement().horizontalDistance();

                float impact = (float) ((horizontalVelocity - slowed) * 10.0 - 3.0);

                if (impact > 0.0F) {
                    passenger.hurtServer(
                        level,
                        this.damageSources().flyIntoWall(),
                        impact
                    );
                }
            }

            int timer = ++this.damageTimer;

            if (timer % damageTimeout == 0 && timer / damageFrequency % damageTimeout == 0 || this.isOnFire()) {
                this.damageStack(damage);

                this.gameEvent(GameEvent.ELYTRA_GLIDE);
            }
        }

        private void updateRoll(@Nullable Entity passenger) {
            if (passenger != null) {
                this.setYRot(Mth.rotLerp(0.175F, this.getYRot(), passenger.getYRot()));

                this.setXRot(Mth.rotLerp(0.175F, this.getXRot(), Math.clamp(passenger.getXRot(), -30.0F, 80.0F)));

                float roll = Math.clamp(
                    -Mth.degreesDifference(passenger.getYRot(), this.getYRot()) * (float) (Math.PI / 180.0) * 0.5F,
                    -1.0F,
                    1.0F
                );

                if (Math.abs(roll - this.getRoll()) > ROLL_STEP) {
                    this.entityData.set(
                        ROLL,
                        roll
                    );
                }

                return;
            }

            float roll = this.getRoll() * 0.98F;

            if (Math.abs(roll - this.getRoll()) > ROLL_STEP || Math.abs(roll) > ROLL_STEP) {
                this.entityData.set(
                    ROLL,
                    roll
                );
            }
        }

        private void playWind(ServerPlayer player) {
            if (this.tickCount <= 100 || this.soundTimer++ % 20 * 4 != 0) {
                return;
            }

            double speed = this.getDeltaMovement().length();

            if (speed <= 0.05) {
                return;
            }

            player.connection.send(new ClientboundSoundEntityPacket(
                GlideSounds.WIND,
                SoundSource.AMBIENT,
                player,
                (float) Math.clamp(speed, 0.05, 0.8),
                this.random.nextFloat() * 0.2F + 0.9F,
                this.random.nextLong()
            ));
        }
    // END Tick //
}
