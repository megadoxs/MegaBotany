package io.github.megadoxs.megabotany.common.block.block_entity;

import com.google.common.base.Predicates;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import io.github.megadoxs.megabotany.api.PurityHolder;
import io.github.megadoxs.megabotany.api.RunicUpgradable;
import io.github.megadoxs.megabotany.common.MegaBotanyTags;
import io.github.megadoxs.megabotany.common.block.MegaBotanyBlockEntities;
import io.github.megadoxs.megabotany.common.block.MegaBotanyBlocks;
import io.github.megadoxs.megabotany.common.helper.ItemHelper;
import io.github.megadoxs.megabotany.common.helper.ParticleHelper;
import io.github.megadoxs.megabotany.common.item.MegaBotanyItems;
import io.github.megadoxs.megabotany.common.sound.MegaBotanySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.internal.VanillaPacketDispatcher;
import vazkii.botania.api.mana.ManaPool;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.api.mana.spark.ManaSpark;
import vazkii.botania.api.mana.spark.SparkAttachable;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.block.block_entity.ExposedSimpleInventoryBlockEntity;
import vazkii.botania.common.item.BotaniaItems;
import vazkii.botania.common.lib.BotaniaTags;
import vazkii.patchouli.api.IMultiblock;
import vazkii.patchouli.api.PatchouliAPI;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

public class ManaRefinerBlockEntity extends ExposedSimpleInventoryBlockEntity implements ManaReceiver, SparkAttachable, PurityHolder, RunicUpgradable {

    private static final String[][] PATTERN = new String[][]{
            {
                    "___P___",
                    "_______",
                    "_______",
                    "P__T__P",
                    "_______",
                    "_______",
                    "___P___",
            },
            {
                    "___F___",
                    "_______",
                    "_______",
                    "F__0__F",
                    "_______",
                    "_______",
                    "___F___",
            }
    };

    public static final Supplier<IMultiblock> MULTIBLOCK = Suppliers.memoize(() -> PatchouliAPI.get().makeMultiblock(
            PATTERN,
            'P', BotaniaBlocks.gaiaPylon,
            'T', BotaniaBlocks.prism,
            '0', PatchouliAPI.get().predicateMatcher(BotaniaBlocks.manaPool, state -> state.is(MegaBotanyTags.Blocks.TWILIGHT_PRISM_RECIPIENTS)),
            'F', PatchouliAPI.get().tagMatcher(BotaniaTags.Blocks.ENCHANTER_FLOWERS)
    ));

    private static final Supplier<IMultiblock> FORMED_MULTIBLOCK = Suppliers.memoize(() -> PatchouliAPI.get().makeMultiblock(
            PATTERN,
            'P', BotaniaBlocks.gaiaPylon,
            'T', MegaBotanyBlocks.TWILIGHT_PRISM.get(),
            '0', PatchouliAPI.get().tagMatcher(MegaBotanyTags.Blocks.TWILIGHT_PRISM_RECIPIENTS),
            'F', PatchouliAPI.get().tagMatcher(BotaniaTags.Blocks.ENCHANTER_FLOWERS)
    ));

    private static final List<BlockPos> PYLON_LOCATIONS = ImmutableList.of(
            new BlockPos(3, 0, 0),
            new BlockPos(-3, 0, 0),
            new BlockPos(0, 0, 3),
            new BlockPos(0, 0, -3)
    );

    //Tags
    private static final String TAG_MANA = "mana";
    private static final String TAG_BURN_TIME = "burn_time";
    private static final String TAG_ACTIVE = "active";
    private static final String TAG_MODE = "mode";
    private static final String TAG_RAGE = "rage";
    private static final String TAG_GREED = "greed";

    //Constants
    private static final int MAX_MANA = 10000;
    private static final int DEFAULT_MANA = 8350; //default mana production per tic divided by purity
    private static final int FUEL_USAGE = 782000; //15,625 mana per fuel at 50% or 1/64 of 1M (manapool max)
    private static final int MAX_RAGE = 6000; //5min
    private static final int DEFAULT_ABSORPTION = 340; //at level 1 takes 340 - 40 = 300 or 15 seconds
    private static final int ABSORPTION_PER_LEVEL = 40;

    //Saved data
    private int mana;
    private float purity;
    private int burnTime;
    private int rage;
    private int greed;

    //Animation
    public boolean active;
    public Mode mode = Mode.NONE;
    private float spin, prevSpin;
    private float activation, prevActivation;

    private LazyOptional<SparkAttachable> sparkCap = LazyOptional.of(() -> this);

    private final SimpleContainer upgrades = new SimpleContainer(6) {
        @Override
        public boolean canPlaceItem(int pIndex, ItemStack pStack) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 8;
        }
    };

    public ManaRefinerBlockEntity(BlockPos pos, BlockState state) {
        super(MegaBotanyBlockEntities.TWILIGHT_PRISM.get(), pos, state);
        upgrades.addListener(i -> setChanged());
    }

    public boolean addItem(Player player, ItemStack stack) {
        if (stack.is(MegaBotanyItems.SPIRIT_FUEL.get()) || stack.is(MegaBotanyItems.NIGHTMARE_FUEL.get())) {
            ItemStack current = getItemHandler().getItem(0);
            if (!current.isEmpty() && !ItemStack.isSameItem(current, stack)) {
                return false;
            }

            int max = Math.min(getMaxStackSize(), stack.getMaxStackSize());
            int count = Math.min(stack.getCount(), max - current.getCount());
            if (count <= 0) {
                return false;
            }

            getItemHandler().setItem(0, stack.copyWithCount(current.getCount() + count));

            if (player == null || !player.getAbilities().instabuild) {
                stack.shrink(count);
            }
        } else if (canAddUpgrade(stack)) {
            addUpgrade(stack, player);
            setChanged();
        } else
            return false;

        level.gameEvent(null, GameEvent.BLOCK_CHANGE, getBlockPos());
        VanillaPacketDispatcher.dispatchTEToNearbyPlayers(this);
        return true;
    }

    public static void commonTick(Level level, BlockPos worldPosition, BlockState state, ManaRefinerBlockEntity self) {
        if (level.isClientSide) {
            self.prevActivation = self.activation;
            self.prevSpin = self.spin;
            self.activation = Mth.clamp(self.activation + (self.active ? 0.05F : -0.05F), 0F, 1F);
            self.spin += 3F * self.activation;
            if (self.spin >= 720F) {
                self.spin -= 720F;
                self.prevSpin -= 720F;
            }
            if (self.active) {
                int color = self.mode == Mode.PURIFY ? 0xFFFFFF : 0x2A0A3D;

                float r = FastColor.ARGB32.red(color) / 255F;
                float g = FastColor.ARGB32.green(color) / 255F;
                float b = FastColor.ARGB32.blue(color) / 255F;

                ParticleHelper.spirals(level, level.getGameTime(), worldPosition, PYLON_LOCATIONS, r, g, b);
                WispParticleData data = WispParticleData.wisp(0.2f, r, g, b, 2F);
                level.addParticle(data, worldPosition.getX() + Math.random(), worldPosition.getY(), worldPosition.getZ() + Math.random(), 0, (float) -Math.random() / 10, 0);
            }
            return;
        }

        boolean active = false;
        Mode oldMode = self.mode;

        if (FORMED_MULTIBLOCK.get().validate(level, worldPosition.below(), Rotation.NONE)) {
            ItemStack fuel = self.getItemHandler().getItem(0);
            int lust = self.getUpgrade(BotaniaItems.runeLust);
            if (lust > 0 && level.getGameTime() % (DEFAULT_ABSORPTION - (ABSORPTION_PER_LEVEL * lust)) == 0) { //at 8 its every second
                for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(worldPosition.above()), ItemEntity::isAlive)) {
                    if (self.getItemHandler().canPlaceItem(0, item.getItem()) && self.addItem(null, item.getItem()))
                        item.setItem(item.getItem().copy());
                }
            }

            PurityHolder target = null;

            if (self.getCurrentMana() > 0) {
                BlockEntity blockEntity = level.getBlockEntity(worldPosition.below(1));

                if (blockEntity instanceof ManaPool pool && !pool.isFull() && blockEntity instanceof PurityHolder purityHolder)
                    target = purityHolder;
                else if (blockEntity instanceof PedestalBlockEntity pedestal && pedestal.getRenderStack().getItem() instanceof PurityHolder purityHolder)
                    target = purityHolder;
            }

            if (target != null) {
                if (self.mode == Mode.NONE || self.burnTime <= 0 || self.getPurity() == self.mode.purity) {
                    if (!fuel.isEmpty()) {
                        self.mode = Mode.fromFuel(fuel);
                        if (self.getPurity() != self.mode.purity && self.burnTime <= 0) {
                            self.burnTime += FUEL_USAGE;
                            self.greed += 32 - self.getUpgrade(BotaniaItems.runeGreed);//at 8 its 25%
                            if (self.greed >= 32) {
                                self.greed -= 32;
                                fuel.shrink(1);
                            }
                        }
                    } else if (self.getPurity() != self.mode.purity) {
                        self.mode = Mode.NONE;
                        self.rage = 0;
                    }
                }

                if (self.mode != Mode.NONE) {
                    float difference = Math.abs(self.mode.purity - self.getPurity()) * (1 - self.getUpgrade(BotaniaItems.runePride) * 0.03125F); //at 8 its 25%
                    int generate = (int) (DEFAULT_MANA / difference);

                    generate = (int) (generate * (1 + (((double) self.rage / MAX_RAGE) * self.getUpgrade(BotaniaItems.runeWrath) * 0.125))); //at 8 its 100%
                    generate = (int) (generate * (1 + self.getUpgrade(BotaniaItems.runeGluttony) * 0.0625)); //at 8 its 50%
                    generate = (int) (generate / (1 + self.getUpgrade(BotaniaItems.runeSloth) * 0.0625)); //at 8 its 50%

                    int mana = Math.min(self.getCurrentMana(), generate);
                    int consume = (int) (mana * difference);

                    consume = (int) (consume * (1 + self.getUpgrade(BotaniaItems.runeGluttony) * 0.0625)); //at 8 its 50%
                    consume = (int) (consume / (1 + self.getUpgrade(BotaniaItems.runeSloth) * 0.0625)); //at 8 its 50%

                    self.burnTime -= consume;
                    target.receiveManaWithPurity(mana, self.mode.purity);
                    self.receiveMana(-mana);
                    self.rage = Math.min(self.rage + 1, MAX_RAGE);
                    active = true;
                }
            }
        } else {
            if (self.active)
                self.rage = 0;

            level.setBlockAndUpdate(worldPosition, BotaniaBlocks.prism.defaultBlockState());
            level.playSound(null, worldPosition, MegaBotanySounds.MANA_REFINER_FADES.get(), SoundSource.BLOCKS, 1F, 1F);
            //maybe add particle, if so also add them in WandOfTheForestItemMixin for formation
        }

        if (active != self.active || self.mode != oldMode) {
            self.active = active;
            self.setChanged();
            VanillaPacketDispatcher.dispatchTEToNearbyPlayers(self);
        }
    }

    public static boolean canManaRefinerExist(Level level, BlockPos pos) {
        return MULTIBLOCK.get().validate(level, pos.below(), Rotation.NONE);
    }

    public float getSpin(float partialTicks) {
        return Mth.lerp(partialTicks, prevSpin, spin);
    }

    public float getActivation(float partialTicks) {
        float t = Mth.lerp(partialTicks, prevActivation, activation);
        return t * t * (3F - 2F * t);
    }

    @Override
    public Level getManaReceiverLevel() {
        return getLevel();
    }

    @Override
    public BlockPos getManaReceiverPos() {
        return getBlockPos();
    }

    @Override
    public int getCurrentMana() {
        return mana;
    }

    public int getMaxMana() {
        return (int) (MAX_MANA + MAX_MANA * getUpgrade(BotaniaItems.runeEnvy) * 1.125); //at 8 its 100K mana
    }

    @Override
    public boolean isFull() {
        return getCurrentMana() >= getMaxMana();
    }

    @Override
    public void receiveMana(int mana) {
        this.mana = Math.min(this.mana + mana, getMaxMana());
        setChanged();
    }

    @Override
    public boolean canReceiveManaFromBursts() {
        return true;
    }

    @Override
    public float getPurity() {
        return purity;
    }

    @Override
    public void updatePurity(int mana, float purity) {
        this.purity = (this.purity * getCurrentMana() + purity * mana) / (getCurrentMana() + mana);
        setChanged();
    }

    @Override
    public void receiveManaWithPurity(int mana, float purity) {
        updatePurity(mana, purity);
        receiveMana(mana);
    }

    @Override
    public void readPacketNBT(CompoundTag cmp) {
        super.readPacketNBT(cmp);

        ItemHelper.loadToInv(cmp, getItemHandler());
        loadUpgrades(cmp);

        mana = cmp.getInt(TAG_MANA);
        purity = cmp.getFloat(TAG_PURITY);
        burnTime = cmp.getInt(TAG_BURN_TIME);
        rage = cmp.getInt(TAG_RAGE);
        greed = cmp.getInt(TAG_GREED);

        active = cmp.getBoolean(TAG_ACTIVE);
        mode = Mode.valueOf(cmp.getString(TAG_MODE));
    }

    @Override
    public void writePacketNBT(CompoundTag cmp) {
        super.writePacketNBT(cmp);

        saveUpgrades(cmp);
        ItemHelper.saveFromInv(cmp, getItemHandler());

        cmp.putInt(TAG_MANA, mana);
        cmp.putFloat(TAG_PURITY, purity);
        cmp.putInt(TAG_BURN_TIME, burnTime);
        cmp.putInt(TAG_RAGE, rage);
        cmp.putInt(TAG_GREED, greed);

        cmp.putBoolean(TAG_ACTIVE, active);
        cmp.putString(TAG_MODE, mode.name());
    }

    @Override
    protected SimpleContainer createItemHandler() {
        return new SimpleContainer(1) {
            @Override
            public boolean canPlaceItem(int index, ItemStack stack) {
                return false;
            }
        };
    }

    @Override
    public SimpleContainer getUpgrades() {
        return upgrades;
    }

    @Override
    public boolean canAttachSpark(ItemStack stack) {
        return true;
    }

    @Override
    public int getAvailableSpaceForMana() {
        return Math.max(0, getMaxMana() - getCurrentMana());
    }

    @Override
    public ManaSpark getAttachedSpark() {
        List<Entity> sparks = level.getEntitiesOfClass(Entity.class, new AABB(worldPosition.above(), worldPosition.above().offset(1, 1, 1)), Predicates.instanceOf(ManaSpark.class));
        if (sparks.size() == 1) {
            Entity e = sparks.get(0);
            return (ManaSpark) e;
        }

        return null;
    }

    @Override
    public boolean areIncomingTranfersDone() {
        return false;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == BotaniaForgeCapabilities.SPARK_ATTACHABLE)
            return sparkCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        sparkCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        sparkCap = LazyOptional.of(() -> this);
    }

    public enum Mode {
        NONE(0),
        PURIFY(100),
        CORRUPT(0);

        public final float purity;

        Mode(float purity) {
            this.purity = purity;
        }

        static Mode fromFuel(ItemStack fuel) {
            return fuel.is(MegaBotanyItems.SPIRIT_FUEL.get()) ? Mode.PURIFY : Mode.CORRUPT;
        }
    }
}
