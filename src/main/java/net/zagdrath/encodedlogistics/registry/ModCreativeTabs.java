/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.registry;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.part.PartType;
import net.zagdrath.encodedlogistics.rack.chassis.ChassisPart;
import net.zagdrath.encodedlogistics.signal.SirenBlock;
import net.zagdrath.encodedlogistics.storage.ResourceType;
import net.zagdrath.encodedlogistics.storage.StorageTier;
import net.zagdrath.encodedlogistics.storage.TapeGeneration;

// Four tabs, one after another: the network's blocks and machines, cables (every tier and colour, with anchors and
// facades), parts and tools (cable parts, modules, drives, cards, the Handheld Terminal), and materials (ores, raw
// metals, dusts, ingots and the components made from them). NeoForge orders mods' tabs by their ids where nothing else
// decides (paths first), so ours are numbered 0_ to 3_: they sort before other mods' and stay together, in order.
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,
            EncodedLogistics.MODID);

    public static final Supplier<CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("0_main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encodedlogistics"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> ModItems.NETWORK_CONTROLLER.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                for (var block : List.of(ModItems.NETWORK_CONTROLLER, ModItems.POWER_INLET, ModItems.CAPACITOR_BANK, ModItems.CREATIVE_CAPACITOR_BANK,
                        ModItems.SEGMENT_ISOLATOR,
                        ModItems.LITHOGRAPHY_PRESS, ModItems.DRIVE_BAY, ModItems.FABRICATOR, ModItems.GATEWAY, ModItems.SCHEDULER_CORE,
                        ModItems.JOB_BUFFER, ModItems.THREAD_UNIT, ModItems.RELAY_ANTENNA, ModItems.NETWORK_BRIDGE, ModItems.EXCHANGE_SWITCH, ModItems.DIRECTORY_SERVER,
                        ModItems.OPTICAL_MULTIPLEXER, ModItems.OPTICAL_AMPLIFIER, ModItems.ACCESS_POINT, ModItems.HD_ACCESS_POINT,
                        ModItems.WIRELESS_BRIDGE, ModItems.WIRELESS_INGRESS_PORT, ModItems.WIRELESS_EGRESS_PORT, ModItems.SMALL_WIRELESS_BRIDGE,
                        ModItems.DISPLAY_PANEL, ModItems.MIDRANGE_SYSTEM,
                        ModItems.EXPANSION_CABINET, ModItems.INTEGRATED_MIDRANGE, ModItems.KEYPUNCH, ModItems.CARD_READER, ModItems.LINE_PRINTER,
                        ModItems.DISK_DRIVE, ModItems.TAPE_DRIVE,
                        ModItems.SERVER_RACK,
                        ModItems.TERMINAL_DESK, ModItems.SWIVEL_CHAIR, ModItems.CONTROL_INTERFACE, ModItems.PLC)) {
                    output.accept(block.get());
                }
                // Signals: the Cage Lights in dye order, the Alarm Strobes, the Speaker.
                for (DyeColor color : DyeColor.values()) {
                    output.accept(ModItems.cageLight(color).get());
                }
                for (SirenBlock.Colour colour : SirenBlock.Colour.values()) {
                    output.accept(ModItems.siren(colour).get());
                }
                output.accept(ModItems.SPEAKER.get());
            })
            .build());

    public static final Supplier<CreativeModeTab> CABLES = CREATIVE_MODE_TABS.register("1_cables", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encodedlogistics.cables"))
            .withTabsBefore(key("0_main"))
            .icon(() -> ModItems.allCables().getFirst().get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                ModItems.allCables().forEach(cable -> output.accept(cable.get()));
                output.accept(ModItems.CABLE_ANCHOR.get());
                output.accept(ModItems.CABLE_FACADE.get());
            })
            .build());

    public static final Supplier<CreativeModeTab> PARTS = CREATIVE_MODE_TABS.register("2_parts", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encodedlogistics.parts"))
            .withTabsBefore(key("1_cables"))
            .icon(() -> ModItems.ACCESS_TERMINAL.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                for (PartType part : PartType.values()) {
                    output.accept(ModItems.part(part).get());
                }
                for (var item : List.of(ModItems.FILTER_MODULE, ModItems.THROUGHPUT_MODULE, ModItems.FUZZY_MATCH_MODULE,
                        ModItems.REDSTONE_CONTROL_MODULE, ModItems.PRESENCE_SENSOR, ModItems.INVENTORY_SENSOR,
                        ModItems.FLUID_SENSOR, ModItems.LIGHT_SENSOR, ModItems.TIMER_MODULE, ModItems.EEPROM_CARTRIDGE, ModItems.PUNCH_CARD, ModItems.DISKETTE_8IN, ModItems.DISKETTE_MAGAZINE,
                        ModItems.TAPE_REEL)) {
                    output.accept(item.get());
                }
                for (var device : List.of(ModItems.FIREWALL, ModItems.ROUTER, ModItems.UPS, ModItems.L2_SWITCH_24, ModItems.L2_SWITCH_48,
                        ModItems.L3_SWITCH, ModItems.COMPUTE_SERVER, ModItems.MEMORY_SERVER, ModItems.FABRICATION_SERVER, ModItems.MONITORING_SERVER, ModItems.DIRECTORY_SERVER_RACK,
                        ModItems.NAS, ModItems.SAN, ModItems.RACK_CONSOLE, ModItems.RACK_FABRICATION_CONSOLE,
                        ModItems.RACK_SCHEMATIC_CONSOLE, ModItems.WIRELESS_CONTROLLER, ModItems.TAPE_LIBRARY_4U,
                        ModItems.TAPE_LIBRARY_6U, ModItems.NETWORK_CONTROLLER_2U, ModItems.NETWORK_CONTROLLER_4U, ModItems.OPTICAL_MULTIPLEXER_RACK,
                        ModItems.OPTICAL_AMPLIFIER_RACK, ModItems.OPTICAL_TRANSPORT_SHELF, ModItems.CHASSIS_SWITCH, ModItems.BLADE_ENCLOSURE)) {
                    output.accept(device.get());
                }
                // The chassis's cards, blades, power supplies and modules.
                for (ChassisPart part : ChassisPart.values()) {
                    output.accept(ModItems.chassisPart(part).get());
                }
                output.accept(ModItems.LTO_TAPE_DRIVE.get());
                for (TapeGeneration generation : TapeGeneration.values()) {
                    output.accept(ModItems.tape(generation).get());
                }
                output.accept(ModItems.HANDHELD_TERMINAL.get());
                output.accept(ModItems.HANDHELD_FABRICATION_TERMINAL.get());
                output.accept(ModItems.LINK_CARD.get());
                output.accept(ModItems.CROSS_CONNECT.get());
                output.accept(ModItems.RACK_ELEVATION.get());
                output.accept(ModItems.SCHEMATIC_CARD.get());
                for (ResourceType type : ResourceType.values()) {
                    for (StorageTier tier : StorageTier.REGISTERED) {
                        output.accept(ModItems.storageDrive(type, tier).get());
                    }
                }
            })
            .build());

    public static final Supplier<CreativeModeTab> MATERIALS = CREATIVE_MODE_TABS.register("3_materials", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encodedlogistics.materials"))
            .withTabsBefore(key("2_parts"))
            .icon(() -> ModItems.SILICON_WAFER.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                // Ores, then each metal's raw, raw block, dust, ingot and block.
                for (var item : List.of(ModItems.NEODYMIUM_ORE, ModItems.DEEPSLATE_NEODYMIUM_ORE, ModItems.TANTALUM_ORE,
                        ModItems.DEEPSLATE_TANTALUM_ORE, ModItems.DEEPSLATE_GALLIUM_ORE, ModItems.RAW_NEODYMIUM, ModItems.RAW_NEODYMIUM_BLOCK,
                        ModItems.NEODYMIUM_DUST, ModItems.NEODYMIUM_INGOT, ModItems.NEODYMIUM_BLOCK, ModItems.RAW_TANTALUM, ModItems.RAW_TANTALUM_BLOCK,
                        ModItems.TANTALUM_DUST, ModItems.TANTALUM_INGOT, ModItems.TANTALUM_BLOCK, ModItems.RAW_GALLIUM, ModItems.RAW_GALLIUM_BLOCK,
                        ModItems.GALLIUM_DUST, ModItems.GALLIUM_INGOT, ModItems.GALLIUM_BLOCK)) {
                    output.accept(item.get());
                }
                for (var material : List.of(ModItems.SILICA, ModItems.SILICA_BLEND, ModItems.SILICON_BOULE, ModItems.SILICON_WAFER,
                        ModItems.DOPED_SILICON, ModItems.FERRITE, ModItems.FERRITE_BLOCK, ModItems.COPPER_FOIL, ModItems.FIBERGLASS, ModItems.SOLDER_PASTE,
                        ModItems.CIRCUIT_SUBSTRATE, ModItems.TANTALUM_CAPACITOR, ModItems.HEATSINK, ModItems.OPTICAL_TRANSCEIVER, ModItems.RADIO_MODULE,
                        ModItems.LOGIC_PHOTOMASK, ModItems.STORAGE_PHOTOMASK, ModItems.MEMORY_PHOTOMASK, ModItems.PROCESSOR_PHOTOMASK,
                        ModItems.LOGIC_DIE, ModItems.MEMORY_DIE, ModItems.PROCESSOR_DIE)) {
                    output.accept(material.get());
                }
                for (StorageTier tier : StorageTier.REGISTERED) {
                    output.accept(ModItems.storageDie(tier).get());
                }
            })
            .build());

    private ModCreativeTabs() {}

    private static ResourceKey<CreativeModeTab> key(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, EncodedLogistics.id(name));
    }
}
