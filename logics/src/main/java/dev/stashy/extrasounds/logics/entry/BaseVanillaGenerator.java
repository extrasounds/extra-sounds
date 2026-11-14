package dev.stashy.extrasounds.logics.entry;

import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.logics.SoundManager;
import dev.stashy.extrasounds.logics.runtime.VersionedBlockStateWrapper;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundEventWrapper;
import dev.stashy.extrasounds.mapping.SoundDefinition;
import dev.stashy.extrasounds.mapping.SoundGenerator;
import me.lonefelidae16.groominglib.api.McVersionInterchange;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.util.Identifier;

import java.util.Objects;

import static dev.stashy.extrasounds.sounds.Categories.*;
import static dev.stashy.extrasounds.sounds.Sounds.*;

public abstract class BaseVanillaGenerator {
    private static final SoundDefinition DEFAULT_SOUND = SoundDefinition.of(aliased(SoundManager.FALLBACK_SOUND_EVENT));
    public static final SoundGenerator GENERATOR;

    static {
        BaseVanillaGenerator instance = null;
        try {
            Class<BaseVanillaGenerator> clazz = McVersionInterchange.getCompatibleClass(ExtraSounds.BASE_PACKAGE, "entry.VanillaGenerator");
            instance = clazz.getConstructor().newInstance();
        } catch (Exception ex) {
            ExtraSounds.LOGGER.error("Cannot initialize 'VanillaGenerator'", ex);
        }
        GENERATOR = Objects.requireNonNull(instance).generate();
    }

    protected abstract SoundGenerator generate();

    protected static String getItemIdPath(Item item) {
        return ExtraSounds.MAIN.getItemId(item).getPath();
    }

    private static boolean isBrickItem(Item item) {
        final String idPath = getItemIdPath(item);
        return item == Items.BRICK || idPath.endsWith("pottery_sherd") || idPath.startsWith("pottery_shard");
    }

    private static boolean isGearGoldenItem(Item item) {
        return item instanceof CompassItem || item instanceof ShearsItem;
    }

    private static boolean isGearLeatherItem(Item item) {
        return item instanceof LeadItem || getItemIdPath(item).equals("elytra") ||
                getItemIdPath(item).equals("saddle") ||
                getItemIdPath(item).endsWith("_harness");
    }

    private static boolean isGearGenericItem(Item item) {
        return item instanceof BowItem || item instanceof CrossbowItem || item instanceof FishingRodItem ||
                item instanceof CarrotOnAStickItem;
    }

    private static boolean isPaperItem(Item item) {
        return getItemIdPath(item).endsWith("banner_pattern") || item instanceof WritableBookItem ||
                item instanceof WrittenBookItem || item instanceof EmptyMapItem ||
                item instanceof FilledMapItem || item instanceof NameTagItem || item instanceof KnowledgeBookItem ||
                item == Items.BOOK || item == Items.ENCHANTED_BOOK;
    }

    private static boolean isStewItem(Item item) {
        return item == Items.SUSPICIOUS_STEW || item == Items.RABBIT_STEW ||
                item == Items.BEETROOT_SOUP || item == Items.MUSHROOM_STEW;
    }

    protected static SoundDefinition generateFromBlock(Block block) {
        final BlockState blockState = block.getDefaultState();
        final Identifier blockSoundId = Objects.requireNonNull(VersionedSoundEventWrapper.fromBlockState(VersionedBlockStateWrapper.newInstance(blockState))).getId();

        if (block instanceof AbstractRailBlock) {
            return SoundDefinition.of(aliased(RAIL));
        } else if (block instanceof BannerBlock) {
            return SoundDefinition.of(aliased(BANNER));
        } else if (block instanceof SeaPickleBlock) {
            return SoundDefinition.of(event(blockSoundId, 0.7f));
        } else if (block instanceof LeavesBlock || block instanceof PlantBlock || block instanceof SugarCaneBlock) {
            if (blockSoundId.getPath().equals("block.grass.place")) {
                return SoundDefinition.of(aliased(LEAVES));
            } else {
                return SoundDefinition.of(event(blockSoundId, 1.3f));
            }
        }

        return SoundDefinition.of(event(blockSoundId, 1.3f));
    }

    protected static SoundDefinition generalSounds(Item item) {
        if (item instanceof BoatItem) {
            return SoundDefinition.of(aliased(BOAT));
        } else if (item instanceof MinecartItem) {
            return SoundDefinition.of(aliased(MINECART));
        } else if (item instanceof ItemFrameItem) {
            return SoundDefinition.of(aliased(FRAME));
        } else if (item instanceof ArrowItem) {
            return SoundDefinition.of(aliased(ARROW));
        } else if (item instanceof DyeItem) {
            return SoundDefinition.of(aliased(DUST));
        } else if (item instanceof SpawnEggItem) {
            return SoundDefinition.of(aliased(WET_SLIPPERY));
        } else if (getItemIdPath(item).startsWith("music_disc_")) {
            return SoundDefinition.of(aliased(MUSIC_DISC));
        } else if (isBrickItem(item)) {
            return SoundDefinition.of(aliased(BRICK));
        } else if (isGearGoldenItem(item)) {
            return SoundDefinition.of(aliased(Gear.GOLDEN));
        } else if (isGearLeatherItem(item)) {
            return SoundDefinition.of(aliased(Gear.LEATHER));
        } else if (isGearGenericItem(item)) {
            return SoundDefinition.of(aliased(Gear.GENERIC));
        } else if (isPaperItem(item)) {
            return SoundDefinition.of(aliased(PAPER));
        } else if (isStewItem(item)) {
            return SoundDefinition.of(aliased(BOWL));
        } else if (item instanceof EggItem) {
            return SoundDefinition.of(aliased(EGG));
        }

        return DEFAULT_SOUND;
    }
}
