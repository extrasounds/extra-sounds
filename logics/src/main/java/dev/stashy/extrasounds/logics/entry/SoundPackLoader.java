package dev.stashy.extrasounds.logics.entry;

import com.google.gson.*;
import dev.stashy.extrasounds.logics.ExtraSounds;
import dev.stashy.extrasounds.logics.SoundManager;
import dev.stashy.extrasounds.logics.debug.DebugUtils;
import dev.stashy.extrasounds.logics.json.VersionedSoundEntrySerializer;
import dev.stashy.extrasounds.logics.json.VersionedSoundSerializer;
import dev.stashy.extrasounds.logics.runtime.VersionedClientResource;
import dev.stashy.extrasounds.logics.runtime.VersionedPositionedSoundInstanceWrapper;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundEventWrapper;
import dev.stashy.extrasounds.logics.runtime.VersionedSoundWrapper;
import dev.stashy.extrasounds.mapping.SoundDefinition;
import dev.stashy.extrasounds.mapping.SoundGenerator;
import dev.stashy.extrasounds.sounds.SoundType;
import dev.stashy.extrasounds.sounds.Sounds;
import me.lonefelidae16.groominglib.api.PrefixableMessageFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class SoundPackLoader {
    private static final Identifier SOUNDS_JSON_ID = ExtraSounds.generateIdentifier("sounds.json");
    private static final String CACHE_FNAME = ExtraSounds.MODID + ".cache";
    private static final Path CACHE_PATH = Path.of(System.getProperty("java.io.tmpdir"), ".minecraft_fabric", CACHE_FNAME);

    private static final Map<Identifier, VersionedSoundEventWrapper> AUTO_GEN_SOUND_EVENT = new ConcurrentHashMap<>();
    private static final Map<Identifier, VersionedSoundEventWrapper> EXTERNAL_SOUND_EVENT = new ConcurrentHashMap<>();
    private static final Map<Identifier, VersionedSoundEventWrapper> CUSTOM_SOUND_EVENT = new ConcurrentHashMap<>();

    public static final VersionedClientResource EXTRA_SOUNDS_RESOURCE = Objects.requireNonNull(
            VersionedClientResource.newInstance(ExtraSounds.MODID, "%s Runtime Resources".formatted(ExtraSounds.class.getSimpleName()))
    );
    public static final Logger LOGGER = LogManager.getLogger(
            SoundPackLoader.class,
            new PrefixableMessageFactory("%s/%s".formatted(
                    ExtraSounds.class.getSimpleName(),
                    SoundPackLoader.class.getSimpleName()
            ))
    );

    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(SoundEventRegistration.class, Objects.requireNonNull(VersionedSoundEntrySerializer.newInstance()))
            .registerTypeHierarchyAdapter(VersionedSoundWrapper.class, Objects.requireNonNull(VersionedSoundSerializer.newInstance()))
            .create();

    /**
     * Initialization of customized sound events.<br>
     * If the regeneration time is over 1000 milliseconds, it may be needed to refactor.
     */
    public static CompletableFuture<Void> init() {
        return CompletableFuture.runAsync(() -> {
            final long start = System.currentTimeMillis();
            final Map<String, SoundGenerator> soundGenMappers = new HashMap<>();

            // Collect entry points from mods.
            final var containers = FabricLoader.getInstance().getEntrypointContainers(ExtraSounds.MODID, SoundGenerator.class);
            containers.forEach(container -> {
                final SoundGenerator generator = container.getEntrypoint();
                if (generator == null || generator.itemSoundGenerator == null) {
                    return;
                }

                final String namespace;
                try {
                    namespace = container.getProvider().getMetadata().getId();
                    if (namespace == null || namespace.isBlank()) {
                        throw new Exception("Namespace is invalid: null or blank");
                    }
                } catch (Exception ex) {
                    LOGGER.error("Failed to read mod metadata, ignoring.", ex);
                    return;
                }
                if (DebugUtils.DEBUG) {
                    LOGGER.info("Registering generator with namespace '{}'", namespace);
                }
                soundGenMappers.put(namespace, generator);
            });

            // Register the vanilla generator.
            soundGenMappers.put(Identifier.DEFAULT_NAMESPACE, BaseVanillaGenerator.GENERATOR);

            LOGGER.info("Generating sound events...");
            final Map<String, SoundEventRegistration> resourceMapper = new HashMap<>();
            processSounds(soundGenMappers, resourceMapper);
            GenSoundAsset.create(resourceMapper);

            if (DebugUtils.DEBUG) {
                DebugUtils.exportSoundsJson(GenSoundAsset.read().asJsonBytes());
                DebugUtils.exportGenerators(soundGenMappers);
            }

            EXTRA_SOUNDS_RESOURCE.addResourceAsync(SOUNDS_JSON_ID, identifier -> GenSoundAsset.read().asJsonBytes());
            final long tookMillis = System.currentTimeMillis() - start;
            if (tookMillis >= 1000) {
                LOGGER.warn("init took too long; {}ms.", tookMillis);
            } else if (DebugUtils.DEBUG) {
                LOGGER.info("init finished; took {}ms.", tookMillis);
            }
            LOGGER.info("Generated sound pack was successfully loaded; {} entries.", AUTO_GEN_SOUND_EVENT.size());
        });
    }

    /**
     * Processes for the all items.<br>
     * This method is "Memory Sensitive" as creates 3x {@link SoundEventRegistration}s per item,
     * and avoid using Stream APIs in non-debug mode as much as possible.
     *
     * @param soundGenerator The information of generator including namespace and {@link SoundGenerator}.
     * @param resource       The {@link Map} of resource that the SoundEntry will be stored.
     */
    private static void processSounds(Map<String, SoundGenerator> soundGenerator, Map<String, SoundEventRegistration> resource) {
        final SoundEventRegistration fallbackSoundEntry = Sounds.aliased(SoundManager.FALLBACK_SOUND_EVENT);
        final Set<String> inSoundsJsonIds = new HashSet<>();
        final String fallbackSoundJson = GSON.toJson(fallbackSoundEntry);
        boolean bUnregisteredFound = false;
        if (DebugUtils.SEARCH_UNDEF_SOUND) {
            try (InputStream stream = SoundPackLoader.class.getClassLoader().getResourceAsStream("assets/%s/%s".formatted(ExtraSounds.MODID, SOUNDS_JSON_ID.getPath()))) {
                final BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(stream)));
                final JsonObject jsonObject = JsonParser.parseString(reader.lines().collect(Collectors.joining())).getAsJsonObject();
                inSoundsJsonIds.addAll(jsonObject.keySet());
            } catch (Exception ex) {
                LOGGER.warn("Cannot open ExtraSounds' {}.", SOUNDS_JSON_ID.getPath(), ex);
            }
        }

        // process for registered item.
        for (Item item : ExtraSounds.MAIN.getItemRegistry()) {
            final Identifier itemId = ExtraSounds.MAIN.getItemId(item);
            final SoundDefinition definition;
            if (soundGenerator.containsKey(itemId.getNamespace())) {
                definition = soundGenerator.get(itemId.getNamespace()).itemSoundGenerator.apply(item);
            } else if (item instanceof BlockItem blockItem) {
                SoundDefinition blockSoundDef = SoundDefinition.of(fallbackSoundEntry);
                try {
                    final BlockState blockState = blockItem.getBlock().defaultBlockState();
                    final VersionedSoundEventWrapper blockSound = VersionedSoundEventWrapper.fromBlockState(blockState);
                    blockSoundDef = SoundDefinition.of(Sounds.aliased(blockSound));
                } catch (Exception ignored) {
                }
                definition = blockSoundDef;
            } else {
                definition = SoundDefinition.of(fallbackSoundEntry);
            }

            final Identifier grabId = ExtraSounds.getClickId(itemId, SoundType.GRAB);
            final SoundDefinition filled = definition.fill(Sounds.aliased(ExtraSounds.createEvent(grabId)));
            generateSoundEntry(grabId, filled.pickup, resource);
            generateSoundEntry(ExtraSounds.getClickId(itemId, SoundType.PLACE), filled.place, resource);
            generateSoundEntry(ExtraSounds.getClickId(itemId, SoundType.HOTBAR), filled.hotbar, resource);

            if (DebugUtils.SEARCH_UNDEF_SOUND) {
                final boolean isFallbackSoundEntry = Objects.equals(GSON.toJson(definition.pickup), fallbackSoundJson);
                final boolean notIncludeSoundsJson = !inSoundsJsonIds.contains(grabId.getPath());
                if (isFallbackSoundEntry && notIncludeSoundsJson) {
                    LOGGER.warn("Unregistered sound was found: '{}'", itemId);
                    bUnregisteredFound = true;
                }
            }
        }
        if (DebugUtils.DEBUG && !bUnregisteredFound) {
            LOGGER.info("Unregistered sounds were not found.");
        }
    }

    /**
     * Generates a resource.
     *
     * @param clickId  Target id.
     * @param entry    Target {@link SoundEventRegistration}.
     * @param resource {@link Map} of resource that the SoundEntry will be stored.
     */
    private static void generateSoundEntry(Identifier clickId, SoundEventRegistration entry, Map<String, SoundEventRegistration> resource) {
        resource.put(clickId.getPath(), entry);
        putSoundEvent(clickId);
    }

    /**
     * Creates and Registers the SoundEvent from specified {@link Identifier}.
     *
     * @param clickId Target id.
     */
    private static void putSoundEvent(Identifier clickId) {
        AUTO_GEN_SOUND_EVENT.put(clickId, ExtraSounds.createEvent(clickId));
    }

    private static void putExternalSoundEvent(Identifier identifier) {
        EXTERNAL_SOUND_EVENT.put(identifier, ExtraSounds.createEvent(identifier));
    }

    public static Optional<VersionedSoundEventWrapper> getSoundEventById(Identifier... ids) {
        if (ids == null) {
            return Optional.empty();
        }

        for (Identifier target : ids) {
            if (CUSTOM_SOUND_EVENT.containsKey(target)) {
                return Optional.of(CUSTOM_SOUND_EVENT.get(target));
            }
        }
        return Optional.empty();
    }

    public static void reloadExternalSoundEvent() {
        EXTERNAL_SOUND_EVENT.clear();
        CUSTOM_SOUND_EVENT.clear();

        for (var pack : Minecraft.getInstance().getResourceManager().getResourceStack(SOUNDS_JSON_ID)) {
            if (pack.sourcePackId().equals(ExtraSounds.MODID)) {
                // Avoid auto-gen resource via SoundPackLoader.
                continue;
            }
            try (InputStream stream = pack.open()) {
                final BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(stream)));
                final JsonObject jsonObject = JsonParser.parseString(reader.lines().collect(Collectors.joining())).getAsJsonObject();
                for (String idStr : jsonObject.keySet()) {
                    putExternalSoundEvent(ExtraSounds.generateIdentifier(ExtraSounds.MODID, idStr));
                }
            } catch (Exception ignored) {
            }
        }

        CUSTOM_SOUND_EVENT.putAll(AUTO_GEN_SOUND_EVENT);
        if (!EXTERNAL_SOUND_EVENT.isEmpty()) {
            LOGGER.info("External sound packs were found; {} entries.", EXTERNAL_SOUND_EVENT.size());
            CUSTOM_SOUND_EVENT.putAll(EXTERNAL_SOUND_EVENT);
        } else if (DebugUtils.DEBUG) {
            LOGGER.info("External sound packs were not found.");
        }
    }

    public static void checkSoundPlayable() {
        if (DebugUtils.SEARCH_UNPLAYABLE_SOUND) {
            boolean bFound = false;
            for (Identifier id : CUSTOM_SOUND_EVENT.keySet()) {
                VersionedPositionedSoundInstanceWrapper instance = VersionedPositionedSoundInstanceWrapper.createDummy(id);
                boolean bResolved = instance.resolveSoundsImpl(Minecraft.getInstance().getSoundManager());
                if (!bResolved) {
                    LOGGER.warn("Unplayable sound was found: {}", id);
                    bFound = true;
                }
            }
            if (DebugUtils.DEBUG && !bFound) {
                LOGGER.info("Unplayable sounds were not found.");
            }
        }
    }

    /**
     * Shows the generated asset data.
     */
    static final class GenSoundAsset {
        /**
         * The generated asset data.
         */
        private final CharSequence json;

        private GenSoundAsset(CharSequence json) {
            this.json = json;
        }

        /**
         * Reads the generated asset data.
         *
         * @return The instance of {@link GenSoundAsset}.
         */
        static GenSoundAsset read() {
            try (BufferedReader reader = Files.newBufferedReader(CACHE_PATH)) {
                final StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                return new GenSoundAsset(builder);
            } catch (Exception ex) {
                LOGGER.error("Failed to load ExtraSounds’ generated asset.", ex);
            }
            return new GenSoundAsset("{}");
        }

        /**
         * Writes to the file.
         *
         * @param map  The generated asset data that will be converted to JSON.
         */
        static void create(Map<String, SoundEventRegistration> map) {
            try (BufferedWriter writer = Files.newBufferedWriter(CACHE_PATH)) {
                GSON.toJson(map, writer);
                writer.flush();
                if (DebugUtils.DEBUG) {
                    LOGGER.info("Asset saved at {}", CACHE_PATH.toAbsolutePath());
                }
            } catch (Exception ex) {
                LOGGER.error("Failed to save the asset.", ex);
            }
        }

        public byte[] asJsonBytes() {
            return this.json.toString().getBytes();
        }
    }
}
