package com.eclipseware.hexriot;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.class_1761;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_2378;
import net.minecraft.class_7923;

/** A separate Crystal PvP tab; vanilla creative tabs remain untouched. */
public final class CrystalPvPCreativeTab {
    private static final String MOD_ID = "hexriot";

    private CrystalPvPCreativeTab() {
    }

    public static void initialize() {
        class_1761 group = FabricItemGroup.builder()
                .method_47321(class_2561.method_43470("Crystal PvP"))
                .method_47320(() -> stack("end_crystal", 1))
                .method_47317((context, entries) -> {
                    add(entries, "netherite_helmet", 1);
                    add(entries, "netherite_chestplate", 1);
                    add(entries, "netherite_leggings", 1);
                    add(entries, "netherite_boots", 1);
                    add(entries, "netherite_sword", 1);
                    add(entries, "netherite_pickaxe", 1);
                    add(entries, "obsidian", 64);
                    add(entries, "end_crystal", 64);
                    add(entries, "totem_of_undying", 64);
                    add(entries, "enchanted_golden_apple", 64);
                    add(entries, "golden_apple", 64);
                    add(entries, "ender_pearl", 16);
                    add(entries, "experience_bottle", 64);
                    add(entries, "respawn_anchor", 64);
                    add(entries, "glowstone", 64);
                    add(entries, "ender_chest", 1);
                    add(entries, "shulker_box", 1);
                    add(entries, "anvil", 1);
                })
                .method_47324();

        class_2378.method_10230(
                class_7923.field_44687,
                class_2960.method_60655(MOD_ID, "crystal_pvp"),
                group
        );
    }

    private static void add(class_1761.class_7704 entries, String itemId, int count) {
        class_1792 item = findItem(itemId);
        if (item != null) {
            // Creative-tab entries must be single-item stacks in 1.21.11.
            // Players can take a full stack from the creative inventory normally.
            entries.method_45420(new class_1799(item, 1));
        }
    }

    private static class_1799 stack(String itemId, int count) {
        class_1792 item = findItem(itemId);
        return new class_1799(item, 1);
    }

    private static class_1792 findItem(String itemId) {
        return (class_1792) class_7923.field_41178.method_63535(
                class_2960.method_60655("minecraft", itemId)
        );
    }
}
