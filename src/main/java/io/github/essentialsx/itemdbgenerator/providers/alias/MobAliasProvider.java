package io.github.essentialsx.itemdbgenerator.providers.alias;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ObjectArrays;
import io.github.essentialsx.itemdbgenerator.providers.item.ItemProvider;
import io.github.essentialsx.itemdbgenerator.providers.item.SpawnerProvider;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class MobAliasProvider extends CompoundAliasProvider {

    private static final Set<String> SKIPPED_ALIASES = ImmutableSet.<String>builder().add("turtleegg").build();

    public MobAliasProvider() {
        super(SKIPPED_ALIASES);
    }

    public static boolean isSpawnable(final EntityType type) {
        try {
            MobType.valueOf(type.name());
            return type.isSpawnable();
        } catch (Exception ignored) {
            return false;
        }
    }

    @Override
    public Stream<String> get(ItemProvider.Item item) {
        MobType mobType = null;
        MobItemType itemType = MobItemType.of(item.getMaterial());

        if (item instanceof SpawnerProvider.SpawnerItem) {
            try {
                mobType = MobType.valueOf(((SpawnerProvider.SpawnerItem) item).getEntity().name());
            } catch (IllegalArgumentException ignored) {
            }
        }

        if (mobType == null) {
            mobType = MobType.of(item.getMaterial());
        }

        if (mobType == null || itemType == null) return null;

        return getAliases(mobType, itemType);
    }

    /**
     * Represents mobs that can be spawned in the game.
     */
    @SuppressWarnings("unused")
    private enum MobType implements CompoundModifier {
        CAVE_SPIDER("cspider", "cspid"),
        ELDER_GUARDIAN("eguardian"),
        WITHER_SKELETON("wskeleton", "withersk", "wsk", "withers"),
        TRADER_LLAMA("tllama"),
        ZOMBIFIED_PIGLIN("zombiepigman", "zpigman", "zombiepman", "zpman", "zombiepigm", "zpigm", "zombiepm",
                "zombiepigmen", "zpigmen", "zombiepiglin", "zpiglin", "zombifiedpiglin"),
        PIGLIN_BRUTE("pigbrute", "pigbr", "meaniepiglin", "piglinbr"),
        PIGLIN("pigman", "pigmen", "pman", "pigm", "piglin"),
        STRAY,
        CAMEL_HUSK("deadcamel", "dcamel", "camelhusk", "chusk"),
        HUSK,
        ZOMBIE_VILLAGER("zvillager", "deadvillager", "dvillager", "zvill", "dvill"),
        SKELETON_HORSE("skhorse", "shorse", "bonehorse"),
        ZOMBIE_HORSE("zhorse", "deadhorse", "dhorse"),
        DONKEY,
        MULE,
        EVOKER,
        VEX,
        VINDICATOR("vind"),
        ILLUSIONER,
        CREEPER("cr"),
        SKELETON("sk"),
        SPIDER("spid"),
        GIANT,
        PIG_ZOMBIE(ZOMBIFIED_PIGLIN),
        ZOMBIE_PIGMAN(ZOMBIFIED_PIGLIN),
        ZOMBIE("z", "zomb"),
        SLIME,
        HAPPY_GHAST("happyghast", "ghastling", "hghast", "happyg"),
        GHAST,
        ENDERMAN,
        SILVERFISH("sfish"),
        BLAZE,
        MAGMA_CUBE("lavaslime", "lavacube", "magmaslime"),
        ENDER_DRAGON("dragon", "edragon"),
        WITHER,
        BAT,
        WITCH,
        ENDERMITE("emite"),
        GUARDIAN("guard"),
        SHULKER("shulk"),
        PIG,
        SHEEP,
        MOOSHROOM("mushroomcow", "mushroom_cow", "mushroom"),
        COW,
        CHICKEN,
        GLOW_SQUID("glowsquid", "glowsq", "glsquid", "glsq"),
        SQUID,
        WOLF("dog"),
        SNOW_GOLEM("snowman", "snowgolem", "sgolem"),
        OCELOT("wildcat"),
        IRON_GOLEM("igolem"),
        HORSE,
        RABBIT,
        POLAR_BEAR("polar"),
        LLAMA,
        PARROT,
        VILLAGER("vill"),
        TURTLE,
        PHANTOM,
        COD,
        SALMON,
        PUFFERFISH("puffer", "pfish"),
        TROPICAL_FISH("tfish"),
        DROWNED,
        DOLPHIN("ecco"),
        CAT,
        PANDA,
        PILLAGER,
        RAVAGER,
        WANDERING_TRADER("trader"),
        FOX,
        BEE,
        HOGLIN("angrypig"),
        STRIDER("swimmypig"),
        ZOGLIN("rottypig", "zombiepig", "zpig", "zombiep"),
        AXOLOTL("walkingfish"),
        GOAT("thegoat"),
        ALLAY,
        FROG,
        TADPOLE,
        WARDEN,
        CAMEL,
        SNIFFER,
        BOGGED,
        BREEZE,
        CREAKING("creak"),
        COPPER_GOLEM("coppergolem", "cgolem", "sorter"),
        NAUTILUS("nautilus", "naut"),
        ZOMBIE_NAUTILUS("zombienautilus", "zombnautilus", "znautilus", "znaut", "zombnaut"),
        PARCHED("parched", "parch"),
        SULFUR_CUBE("sulfurcube", "sulfur", "sulfurc"),
        FROSTBITE("frost", "fbite"),
        PLAYER("steve"),
        ;

        private final String[] names;

        MobType(String... names) {
            this.names = ObjectArrays.concat(name().toLowerCase(), names);
        }

        MobType(MobType otherType) {
            this.names = otherType.names;
        }

        public static MobType of(Material material) {
            String matName = material.name();
            for (MobType type : values()) {
                if (matName.contains(type.name())) {
                    return type;
                }
            }

            return null;
        }

        @Override
        public String[] getNames() {
            return names;
        }
    }

    /**
     * Represents the types of items that can have multiple different wood types.
     */
    @SuppressWarnings("unused")
    private enum MobItemType implements CompoundType {
        SPAWNER(null, "%smobspawner", "%smobcage", "%smonsterspawner", "%smonstercage", "%smspawner", "%smcage", "%sspawner", "%scage"),
        SPAWN_EGG(null, "%ssegg", "segg%s", "%segg", "egg%s", "%sspawnegg", "spawnegg%s", "%sspawn", "spawn%s"),
        SKULL(null, "%shead", "%sskull", "head%s", "%smask", "%sheadmask"),
        BUCKET(null, "%sbucket", "%sbukkit", "bucketo%s", "%spail"),
        ;

        private final Pattern regex;
        private final String[] formats;

        MobItemType(String regex, String... formats) {
            this.regex = CompoundType.generatePattern(name(), regex);
            this.formats = CompoundType.generateFormats(name(), formats);
        }

        public static MobItemType of(Material material) {
            String matName = material.name();

            for (MobItemType type : values()) {
                if (type.regex.matcher(matName).matches()) {
                    return type;
                }
            }

            return null;
        }

        @Override
        public String[] getFormats() {
            return formats;
        }
    }
}
