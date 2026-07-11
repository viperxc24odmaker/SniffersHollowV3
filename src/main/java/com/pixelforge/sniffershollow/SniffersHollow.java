package com.pixelforge.sniffershollow;

import com.pixelforge.sniffershollow.config.HollowConfig;
import com.pixelforge.sniffershollow.entity.HollowSnifferEntity;
import com.pixelforge.sniffershollow.item.SniffersCallItem;
import com.pixelforge.sniffershollow.spawn.HollowSpawner;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class SniffersHollow implements ModInitializer {
    public static final String MOD_ID = "sniffers_hollow";

    public static final RegistryKey<EntityType<?>> HOLLOW_SNIFFER_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "hollow_sniffer"));

    public static final EntityType<HollowSnifferEntity> HOLLOW_SNIFFER =
            Registry.register(Registries.ENTITY_TYPE, HOLLOW_SNIFFER_KEY,
                    EntityType.Builder.create(HollowSnifferEntity::new, SpawnGroup.CREATURE)
                            .dimensions(1.9f, 1.75f)
                            .build(HOLLOW_SNIFFER_KEY));

    public static final Item SNIFFERS_CALL = registerCall();

    private static Item registerCall() {
        Identifier id = Identifier.of(MOD_ID, "sniffers_call");
        return Registry.register(Registries.ITEM, id,
                new SniffersCallItem(new Item.Settings()
                        .maxCount(16)
                        .registryKey(RegistryKey.of(RegistryKeys.ITEM, id))));
    }

    @Override
    public void onInitialize() {
        HollowConfig.load();
        FabricDefaultAttributeRegistry.register(HOLLOW_SNIFFER, HollowSnifferEntity.createHollowAttributes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
                .register(entries -> entries.add(SNIFFERS_CALL));
        ServerTickEvents.END_WORLD_TICK.register(HollowSpawner::tick);
    }
}
