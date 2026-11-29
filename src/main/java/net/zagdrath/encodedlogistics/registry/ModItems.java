/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.zagdrath.encodedlogistics.item.CrossConnectItem;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.block.cable.NetworkCableBlock;
import net.zagdrath.encodedlogistics.crafting.Schematic;
import net.zagdrath.encodedlogistics.item.CableFacadeItem;
import net.zagdrath.encodedlogistics.item.HandheldFabricationTerminalItem;
import net.zagdrath.encodedlogistics.item.HandheldTerminalItem;
import net.zagdrath.encodedlogistics.item.LinkCardItem;
import net.zagdrath.encodedlogistics.item.RackElevationItem;
import net.zagdrath.encodedlogistics.item.LtoTapeItem;
import net.zagdrath.encodedlogistics.item.PartItem;
import net.zagdrath.encodedlogistics.item.ResourceEntryItem;
import net.zagdrath.encodedlogistics.item.PrintoutItem;
import net.zagdrath.encodedlogistics.item.SchematicItem;
import net.zagdrath.encodedlogistics.item.SmallWirelessBridgeItem;
import net.zagdrath.encodedlogistics.item.StorageDriveItem;
import net.zagdrath.encodedlogistics.item.StorageTierItem;
import net.zagdrath.encodedlogistics.item.TapeReelItem;
import net.zagdrath.encodedlogistics.midrange.DisketteMagazineItem;
import net.zagdrath.encodedlogistics.part.PartType;
import net.zagdrath.encodedlogistics.plc.PlcModule;
import net.zagdrath.encodedlogistics.plc.PlcModuleItem;
import net.zagdrath.encodedlogistics.rack.RackDeviceItem;
import net.zagdrath.encodedlogistics.rack.chassis.ChassisPart;
import net.zagdrath.encodedlogistics.rack.chassis.ChassisPartItem;
import net.zagdrath.encodedlogistics.rack.RackDeviceType;
import net.zagdrath.encodedlogistics.signal.SirenBlock;
import net.zagdrath.encodedlogistics.storage.ResourceType;
import net.zagdrath.encodedlogistics.storage.StorageTier;
import net.zagdrath.encodedlogistics.storage.TapeGeneration;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncodedLogistics.MODID);

    public static final DeferredItem<BlockItem> NETWORK_CONTROLLER = ITEMS.registerSimpleBlockItem(ModBlocks.NETWORK_CONTROLLER);
    public static final DeferredItem<BlockItem> POWER_INLET = ITEMS.registerSimpleBlockItem(ModBlocks.POWER_INLET);
    public static final DeferredItem<BlockItem> CAPACITOR_BANK = ITEMS.registerSimpleBlockItem(ModBlocks.CAPACITOR_BANK);
    public static final DeferredItem<BlockItem> CREATIVE_CAPACITOR_BANK = ITEMS.registerSimpleBlockItem(ModBlocks.CREATIVE_CAPACITOR_BANK,
            p -> p.rarity(Rarity.EPIC));
    public static final DeferredItem<BlockItem> SEGMENT_ISOLATOR = ITEMS.registerSimpleBlockItem(ModBlocks.SEGMENT_ISOLATOR);

    // Cable attachments: mounted on a cable's side (see NetworkCableBlock).
    public static final DeferredItem<Item> CABLE_ANCHOR = ITEMS.registerSimpleItem("cable_anchor");
    public static final DeferredItem<CableFacadeItem> CABLE_FACADE = ITEMS.registerItem("cable_facade", CableFacadeItem::new);

    // Phase 1: materials, components, drives and their machines. TODO: the recipes are a first pass.
    public static final DeferredItem<BlockItem> LITHOGRAPHY_PRESS = ITEMS.registerSimpleBlockItem(ModBlocks.LITHOGRAPHY_PRESS);
    public static final DeferredItem<BlockItem> DRIVE_BAY = ITEMS.registerSimpleBlockItem(ModBlocks.DRIVE_BAY);

    public static final DeferredItem<Item> SILICA = ITEMS.registerSimpleItem("silica");
    public static final DeferredItem<Item> SILICA_BLEND = ITEMS.registerSimpleItem("silica_blend");
    public static final DeferredItem<Item> SILICON_BOULE = ITEMS.registerSimpleItem("silicon_boule");
    public static final DeferredItem<Item> SILICON_WAFER = ITEMS.registerSimpleItem("silicon_wafer");
    public static final DeferredItem<Item> FERRITE = ITEMS.registerSimpleItem("ferrite");
    public static final DeferredItem<Item> COPPER_FOIL = ITEMS.registerSimpleItem("copper_foil");
    public static final DeferredItem<Item> FIBERGLASS = ITEMS.registerSimpleItem("fiberglass");
    public static final DeferredItem<Item> SOLDER_PASTE = ITEMS.registerSimpleItem("solder_paste");
    public static final DeferredItem<Item> CIRCUIT_SUBSTRATE = ITEMS.registerSimpleItem("circuit_substrate");
    public static final DeferredItem<Item> LOGIC_DIE = ITEMS.registerSimpleItem("logic_die");
    // Photomasks are reusable: the press never uses them up.
    public static final DeferredItem<Item> LOGIC_PHOTOMASK = ITEMS.registerSimpleItem("logic_photomask", p -> p.stacksTo(1));
    public static final DeferredItem<Item> STORAGE_PHOTOMASK = ITEMS.registerSimpleItem("storage_photomask", p -> p.stacksTo(1));

    // Phase 2: ores and metals, second-tier components, port modules.
    public static final DeferredItem<BlockItem> NEODYMIUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.NEODYMIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_NEODYMIUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_NEODYMIUM_ORE);
    public static final DeferredItem<BlockItem> TANTALUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.TANTALUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TANTALUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_TANTALUM_ORE);
    public static final DeferredItem<Item> RAW_NEODYMIUM = ITEMS.registerSimpleItem("raw_neodymium");
    public static final DeferredItem<Item> RAW_TANTALUM = ITEMS.registerSimpleItem("raw_tantalum");
    public static final DeferredItem<Item> NEODYMIUM_INGOT = ITEMS.registerSimpleItem("neodymium_ingot");
    public static final DeferredItem<Item> TANTALUM_INGOT = ITEMS.registerSimpleItem("tantalum_ingot");
    // Dusts (#c:dusts/<metal>): smelt into ingots; Arcforge's Arc Crusher makes them from ore, raw metal and ingots.
    public static final DeferredItem<Item> NEODYMIUM_DUST = ITEMS.registerSimpleItem("neodymium_dust");
    public static final DeferredItem<Item> TANTALUM_DUST = ITEMS.registerSimpleItem("tantalum_dust");
    public static final DeferredItem<Item> DOPED_SILICON = ITEMS.registerSimpleItem("doped_silicon");
    public static final DeferredItem<Item> MEMORY_DIE = ITEMS.registerSimpleItem("memory_die");
    public static final DeferredItem<Item> MEMORY_PHOTOMASK = ITEMS.registerSimpleItem("memory_photomask", p -> p.stacksTo(1));
    public static final DeferredItem<Item> TANTALUM_CAPACITOR = ITEMS.registerSimpleItem("tantalum_capacitor");
    // Port modules (#encodedlogistics:port_modules; Filter and Fuzzy Match also #encodedlogistics:plane_modules).
    public static final DeferredItem<Item> FILTER_MODULE = ITEMS.registerSimpleItem("filter_module");
    public static final DeferredItem<Item> THROUGHPUT_MODULE = ITEMS.registerSimpleItem("throughput_module");
    public static final DeferredItem<Item> FUZZY_MATCH_MODULE = ITEMS.registerSimpleItem("fuzzy_match_module");
    public static final DeferredItem<Item> REDSTONE_CONTROL_MODULE = ITEMS.registerSimpleItem("redstone_control_module");

    // Phase 3: gallium, the Processor Die, schematics, autocrafting blocks.
    public static final DeferredItem<BlockItem> DEEPSLATE_GALLIUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_GALLIUM_ORE);
    public static final DeferredItem<Item> RAW_GALLIUM = ITEMS.registerSimpleItem("raw_gallium");
    public static final DeferredItem<Item> GALLIUM_INGOT = ITEMS.registerSimpleItem("gallium_ingot");
    public static final DeferredItem<Item> GALLIUM_DUST = ITEMS.registerSimpleItem("gallium_dust");
    public static final DeferredItem<BlockItem> NEODYMIUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.NEODYMIUM_BLOCK);
    public static final DeferredItem<BlockItem> TANTALUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.TANTALUM_BLOCK);
    public static final DeferredItem<BlockItem> GALLIUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.GALLIUM_BLOCK);
    public static final DeferredItem<BlockItem> FERRITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.FERRITE_BLOCK);
    public static final DeferredItem<BlockItem> RAW_NEODYMIUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.RAW_NEODYMIUM_BLOCK);
    public static final DeferredItem<BlockItem> RAW_TANTALUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.RAW_TANTALUM_BLOCK);
    public static final DeferredItem<BlockItem> RAW_GALLIUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.RAW_GALLIUM_BLOCK);
    public static final DeferredItem<Item> PROCESSOR_DIE = ITEMS.registerSimpleItem("processor_die");
    public static final DeferredItem<Item> PROCESSOR_PHOTOMASK = ITEMS.registerSimpleItem("processor_photomask", p -> p.stacksTo(1));
    public static final DeferredItem<Item> HEATSINK = ITEMS.registerSimpleItem("heatsink");
    public static final DeferredItem<Item> SCHEMATIC_CARD = ITEMS.registerSimpleItem("schematic_card");
    public static final DeferredItem<SchematicItem> ENCODED_SCHEMATIC_CRAFTING = ITEMS.registerItem("encoded_schematic_crafting",
            p -> new SchematicItem(p, Schematic.Kind.CRAFTING), p -> p.stacksTo(1));
    public static final DeferredItem<SchematicItem> ENCODED_SCHEMATIC_PROCESSING = ITEMS.registerItem("encoded_schematic_processing",
            p -> new SchematicItem(p, Schematic.Kind.PROCESSING), p -> p.stacksTo(1));
    public static final DeferredItem<BlockItem> FABRICATOR = ITEMS.registerSimpleBlockItem(ModBlocks.FABRICATOR);
    public static final DeferredItem<BlockItem> GATEWAY = ITEMS.registerSimpleBlockItem(ModBlocks.GATEWAY);
    public static final DeferredItem<BlockItem> SCHEDULER_CORE = ITEMS.registerSimpleBlockItem(ModBlocks.SCHEDULER_CORE);
    public static final DeferredItem<BlockItem> JOB_BUFFER = ITEMS.registerSimpleBlockItem(ModBlocks.JOB_BUFFER);
    public static final DeferredItem<BlockItem> THREAD_UNIT = ITEMS.registerSimpleBlockItem(ModBlocks.THREAD_UNIT);

    // Phase 4: wireless access, long-range links.
    public static final DeferredItem<Item> OPTICAL_TRANSCEIVER = ITEMS.registerSimpleItem("optical_transceiver");
    public static final DeferredItem<LinkCardItem> LINK_CARD = ITEMS.registerItem("link_card", LinkCardItem::new);
    public static final DeferredItem<CrossConnectItem> CROSS_CONNECT = ITEMS.registerItem("cross_connect", CrossConnectItem::new);
    // A plan of a Server Rack: blank ones stack to 16, written ones to 1 (RackTemplate#write).
    public static final DeferredItem<RackElevationItem> RACK_ELEVATION = ITEMS.registerItem("rack_elevation", RackElevationItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<HandheldTerminalItem> HANDHELD_TERMINAL = ITEMS.registerItem("handheld_terminal", HandheldTerminalItem::new,
            p -> p.stacksTo(1));
    public static final DeferredItem<HandheldFabricationTerminalItem> HANDHELD_FABRICATION_TERMINAL = ITEMS.registerItem(
            "handheld_fabrication_terminal", HandheldFabricationTerminalItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<BlockItem> RELAY_ANTENNA = ITEMS.registerSimpleBlockItem(ModBlocks.RELAY_ANTENNA);
    public static final DeferredItem<BlockItem> EXCHANGE_SWITCH = ITEMS.registerSimpleBlockItem(ModBlocks.EXCHANGE_SWITCH);
    public static final DeferredItem<BlockItem> DIRECTORY_SERVER = ITEMS.registerSimpleBlockItem(ModBlocks.DIRECTORY_SERVER);
    public static final DeferredItem<BlockItem> NETWORK_BRIDGE = ITEMS.registerSimpleBlockItem(ModBlocks.NETWORK_BRIDGE);
    public static final DeferredItem<Item> RADIO_MODULE = ITEMS.registerSimpleItem("radio_module");
    public static final DeferredItem<BlockItem> MIDRANGE_SYSTEM = ITEMS.registerSimpleBlockItem(ModBlocks.MIDRANGE_SYSTEM);
    public static final DeferredItem<BlockItem> EXPANSION_CABINET = ITEMS.registerSimpleBlockItem(ModBlocks.EXPANSION_CABINET);
    public static final DeferredItem<BlockItem> INTEGRATED_MIDRANGE = ITEMS.registerSimpleBlockItem(ModBlocks.INTEGRATED_MIDRANGE);
    public static final DeferredItem<BlockItem> KEYPUNCH = ITEMS.registerSimpleBlockItem(ModBlocks.KEYPUNCH);
    public static final DeferredItem<BlockItem> CARD_READER = ITEMS.registerSimpleBlockItem(ModBlocks.CARD_READER);
    public static final DeferredItem<BlockItem> LINE_PRINTER = ITEMS.registerSimpleBlockItem(ModBlocks.LINE_PRINTER);
    public static final DeferredItem<BlockItem> DISK_DRIVE = ITEMS.registerSimpleBlockItem(ModBlocks.DISK_DRIVE);
    public static final DeferredItem<BlockItem> TAPE_DRIVE = ITEMS.registerSimpleBlockItem(ModBlocks.TAPE_DRIVE);
    public static final DeferredItem<PrintoutItem> PRINTOUT = ITEMS.registerItem("printout", PrintoutItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<TapeReelItem> TAPE_REEL = ITEMS.registerItem("tape_reel", TapeReelItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<Item> PUNCH_CARD = ITEMS.registerSimpleItem("punch_card");
    public static final DeferredItem<Item> DISKETTE_8IN = ITEMS.registerSimpleItem("diskette_8in", p -> p.stacksTo(16));
    public static final DeferredItem<DisketteMagazineItem> DISKETTE_MAGAZINE = ITEMS.registerItem("diskette_magazine", DisketteMagazineItem::new,
            p -> p.stacksTo(1));
    public static final DeferredItem<BlockItem> ACCESS_POINT = ITEMS.registerSimpleBlockItem(ModBlocks.ACCESS_POINT);
    public static final DeferredItem<BlockItem> HD_ACCESS_POINT = ITEMS.registerSimpleBlockItem(ModBlocks.HD_ACCESS_POINT);
    public static final DeferredItem<BlockItem> WIRELESS_BRIDGE = ITEMS.registerSimpleBlockItem(ModBlocks.WIRELESS_BRIDGE);
    public static final DeferredItem<BlockItem> WIRELESS_INGRESS_PORT = ITEMS.registerSimpleBlockItem(ModBlocks.WIRELESS_INGRESS_PORT);
    public static final DeferredItem<BlockItem> WIRELESS_EGRESS_PORT = ITEMS.registerSimpleBlockItem(ModBlocks.WIRELESS_EGRESS_PORT);
    public static final DeferredItem<BlockItem> DISPLAY_PANEL = ITEMS.registerSimpleBlockItem(ModBlocks.DISPLAY_PANEL);
    // Goes on an Arcforge machine (MachineBridges keeps it), not placed as a block: the block is only its model.
    public static final DeferredItem<SmallWirelessBridgeItem> SMALL_WIRELESS_BRIDGE = ITEMS.registerItem("small_wireless_bridge", SmallWirelessBridgeItem::new);

    // The Server Rack and its devices (RackDeviceType).
    public static final DeferredItem<BlockItem> SERVER_RACK = ITEMS.registerSimpleBlockItem(ModBlocks.SERVER_RACK);
    public static final DeferredItem<BlockItem> TERMINAL_DESK = ITEMS.registerSimpleBlockItem(ModBlocks.TERMINAL_DESK);
    public static final DeferredItem<BlockItem> CONTROL_INTERFACE = ITEMS.registerSimpleBlockItem(ModBlocks.CONTROL_INTERFACE);
    // Signals (docs/signals): the Cage Lights, Alarm Strobes and the Speaker (their device names go with the item).
    private static final Map<DyeColor, DeferredItem<BlockItem>> CAGE_LIGHTS = new EnumMap<>(DyeColor.class);
    private static final Map<SirenBlock.Colour, DeferredItem<BlockItem>> SIRENS = new EnumMap<>(SirenBlock.Colour.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            CAGE_LIGHTS.put(color, ITEMS.registerSimpleBlockItem(ModBlocks.cageLight(color)));
        }
        for (SirenBlock.Colour colour : SirenBlock.Colour.values()) {
            SIRENS.put(colour, ITEMS.registerSimpleBlockItem(ModBlocks.siren(colour)));
        }
    }

    public static final DeferredItem<BlockItem> SPEAKER = ITEMS.registerSimpleBlockItem(ModBlocks.SPEAKER);

    public static DeferredItem<BlockItem> cageLight(DyeColor color) {
        return CAGE_LIGHTS.get(color);
    }

    public static DeferredItem<BlockItem> siren(SirenBlock.Colour colour) {
        return SIRENS.get(colour);
    }

    // The PLC (docs/plc), its sensor modules and the EEPROM Cartridge its program goes on.
    public static final DeferredItem<BlockItem> PLC = ITEMS.registerSimpleBlockItem(ModBlocks.PLC);
    public static final DeferredItem<PlcModuleItem> PRESENCE_SENSOR = ITEMS.registerItem("presence_sensor",
            p -> new PlcModuleItem(PlcModule.PRESENCE_SENSOR, p));
    public static final DeferredItem<PlcModuleItem> INVENTORY_SENSOR = ITEMS.registerItem("inventory_sensor",
            p -> new PlcModuleItem(PlcModule.INVENTORY_SENSOR, p));
    public static final DeferredItem<PlcModuleItem> FLUID_SENSOR = ITEMS.registerItem("fluid_sensor", p -> new PlcModuleItem(PlcModule.FLUID_SENSOR, p));
    public static final DeferredItem<PlcModuleItem> LIGHT_SENSOR = ITEMS.registerItem("light_sensor", p -> new PlcModuleItem(PlcModule.LIGHT_SENSOR, p));
    public static final DeferredItem<PlcModuleItem> TIMER_MODULE = ITEMS.registerItem("timer_module", p -> new PlcModuleItem(PlcModule.TIMER_MODULE, p));
    public static final DeferredItem<Item> EEPROM_CARTRIDGE = ITEMS.registerSimpleItem("eeprom_cartridge", p -> p.stacksTo(16));
    public static final DeferredItem<BlockItem> SWIVEL_CHAIR = ITEMS.registerSimpleBlockItem(ModBlocks.SWIVEL_CHAIR);
    public static final DeferredItem<RackDeviceItem> FIREWALL = ITEMS.registerItem("firewall", p -> new RackDeviceItem(p, RackDeviceType.FIREWALL),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> ROUTER = ITEMS.registerItem("router", p -> new RackDeviceItem(p, RackDeviceType.ROUTER),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> UPS = ITEMS.registerItem("ups", p -> new RackDeviceItem(p, RackDeviceType.UPS),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> NETWORK_CONTROLLER_2U = ITEMS.registerItem("network_controller_2u",
            p -> new RackDeviceItem(p, RackDeviceType.NETWORK_CONTROLLER_2U), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> NETWORK_CONTROLLER_4U = ITEMS.registerItem("network_controller_4u",
            p -> new RackDeviceItem(p, RackDeviceType.NETWORK_CONTROLLER_4U), p -> p.stacksTo(1));

    public static final DeferredItem<RackDeviceItem> L2_SWITCH_24 = ITEMS.registerItem("l2_switch_24", p -> new RackDeviceItem(p, RackDeviceType.L2_SWITCH_24),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> L2_SWITCH_48 = ITEMS.registerItem("l2_switch_48", p -> new RackDeviceItem(p, RackDeviceType.L2_SWITCH_48),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> L3_SWITCH = ITEMS.registerItem("l3_switch", p -> new RackDeviceItem(p, RackDeviceType.L3_SWITCH),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> COMPUTE_SERVER = ITEMS.registerItem("compute_server", p -> new RackDeviceItem(p, RackDeviceType.COMPUTE_SERVER),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> MEMORY_SERVER = ITEMS.registerItem("memory_server", p -> new RackDeviceItem(p, RackDeviceType.MEMORY_SERVER),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> FABRICATION_SERVER = ITEMS.registerItem("fabrication_server", p -> new RackDeviceItem(p, RackDeviceType.FABRICATION_SERVER),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> DIRECTORY_SERVER_RACK = ITEMS.registerItem("directory_server_rack",
            p -> new RackDeviceItem(p, RackDeviceType.DIRECTORY_SERVER), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> MONITORING_SERVER = ITEMS.registerItem("monitoring_server", p -> new RackDeviceItem(p, RackDeviceType.MONITORING_SERVER),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> NAS = ITEMS.registerItem("nas", p -> new RackDeviceItem(p, RackDeviceType.NAS),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> SAN = ITEMS.registerItem("san", p -> new RackDeviceItem(p, RackDeviceType.SAN),
            p -> p.stacksTo(1));

    public static final DeferredItem<RackDeviceItem> RACK_CONSOLE = ITEMS.registerItem("rack_console", p -> new RackDeviceItem(p, RackDeviceType.RACK_CONSOLE),
            p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> RACK_FABRICATION_CONSOLE = ITEMS.registerItem("rack_fabrication_console",
            p -> new RackDeviceItem(p, RackDeviceType.RACK_FABRICATION_CONSOLE), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> RACK_SCHEMATIC_CONSOLE = ITEMS.registerItem("rack_schematic_console",
            p -> new RackDeviceItem(p, RackDeviceType.RACK_SCHEMATIC_CONSOLE), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> WIRELESS_CONTROLLER = ITEMS.registerItem("wireless_controller",
            p -> new RackDeviceItem(p, RackDeviceType.WIRELESS_CONTROLLER), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> TAPE_LIBRARY_4U = ITEMS.registerItem("tape_library_4u",
            p -> new RackDeviceItem(p, RackDeviceType.TAPE_LIBRARY_4U), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> TAPE_LIBRARY_6U = ITEMS.registerItem("tape_library_6u",
            p -> new RackDeviceItem(p, RackDeviceType.TAPE_LIBRARY_6U), p -> p.stacksTo(1));
    public static final DeferredItem<Item> LTO_TAPE_DRIVE = ITEMS.registerSimpleItem("lto_tape_drive", p -> p.stacksTo(16));

    // Optical gear and the modular chassis (docs/optical): the blocks, their 1U rack forms, the chassis and their parts.
    public static final DeferredItem<BlockItem> OPTICAL_MULTIPLEXER = ITEMS.registerSimpleBlockItem(ModBlocks.OPTICAL_MULTIPLEXER);
    public static final DeferredItem<BlockItem> OPTICAL_AMPLIFIER = ITEMS.registerSimpleBlockItem(ModBlocks.OPTICAL_AMPLIFIER);
    public static final DeferredItem<RackDeviceItem> OPTICAL_MULTIPLEXER_RACK = ITEMS.registerItem("optical_multiplexer_rack",
            p -> new RackDeviceItem(p, RackDeviceType.OPTICAL_MULTIPLEXER), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> OPTICAL_AMPLIFIER_RACK = ITEMS.registerItem("optical_amplifier_rack",
            p -> new RackDeviceItem(p, RackDeviceType.OPTICAL_AMPLIFIER), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> OPTICAL_TRANSPORT_SHELF = ITEMS.registerItem("optical_transport_shelf",
            p -> new RackDeviceItem(p, RackDeviceType.OPTICAL_TRANSPORT_SHELF), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> CHASSIS_SWITCH = ITEMS.registerItem("chassis_switch",
            p -> new RackDeviceItem(p, RackDeviceType.CHASSIS_SWITCH), p -> p.stacksTo(1));
    public static final DeferredItem<RackDeviceItem> BLADE_ENCLOSURE = ITEMS.registerItem("blade_enclosure",
            p -> new RackDeviceItem(p, RackDeviceType.BLADE_ENCLOSURE), p -> p.stacksTo(1));
    private static final Map<ChassisPart, DeferredItem<ChassisPartItem>> CHASSIS_PARTS = new EnumMap<>(ChassisPart.class);

    static {
        for (ChassisPart part : ChassisPart.values()) {
            CHASSIS_PARTS.put(part, ITEMS.registerItem(part.id(), p -> new ChassisPartItem(p, part), p -> p.stacksTo(16)));
        }
    }

    public static DeferredItem<ChassisPartItem> chassisPart(ChassisPart part) {
        return CHASSIS_PARTS.get(part);
    }

    // LTO tapes, one per generation (TapeGeneration). New ones stack to 64, as Storage Drives do; one with an id stacks
    // to 1 (LtoTapeItem).
    private static final Map<TapeGeneration, DeferredItem<LtoTapeItem>> TAPES = new EnumMap<>(TapeGeneration.class);

    static {
        for (TapeGeneration generation : TapeGeneration.values()) {
            TAPES.put(generation, ITEMS.registerItem(generation.id(), p -> new LtoTapeItem(p, generation)));
        }
    }

    // Cable parts: terminals, ports, the tap and the sensor (PartType).
    private static final Map<PartType, DeferredItem<PartItem>> PARTS = new EnumMap<>(PartType.class);

    static {
        for (PartType type : PartType.values()) {
            PARTS.put(type, ITEMS.registerItem(type.getSerializedName(), p -> new PartItem(p, type)));
        }
    }

    public static final DeferredItem<PartItem> ACCESS_TERMINAL = PARTS.get(PartType.ACCESS_TERMINAL);

    // Storage Dies and Drives of the registered tiers (StorageTier.REGISTERED): item Storage Drives, and Fluid,
    // Pressurized and Energy Storage Drives built on the same dies.
    private static final Map<StorageTier, DeferredItem<StorageTierItem>> DIES = new EnumMap<>(StorageTier.class);
    private static final Map<ResourceType, Map<StorageTier, DeferredItem<StorageDriveItem>>> DRIVES = new EnumMap<>(ResourceType.class);

    static {
        for (StorageTier tier : StorageTier.REGISTERED) {
            DIES.put(tier, ITEMS.registerItem("storage_die_" + tier.id(), p -> new StorageTierItem(p, tier)));
        }
        for (ResourceType type : ResourceType.values()) {
            Map<StorageTier, DeferredItem<StorageDriveItem>> drives = new EnumMap<>(StorageTier.class);
            String prefix = type == ResourceType.ITEM ? "" : type.getSerializedName() + "_";
            for (StorageTier tier : StorageTier.REGISTERED) {
                drives.put(tier, ITEMS.registerItem(prefix + "storage_drive_" + tier.id(), p -> new StorageDriveItem(p, tier, type)));
            }
            DRIVES.put(type, drives);
        }
    }

    // A fluid or gas standing in an item's place (ghost slots, schematics); not obtainable.
    public static final DeferredItem<ResourceEntryItem> RESOURCE_ENTRY = ITEMS.registerItem("resource_entry", ResourceEntryItem::new, p -> p.stacksTo(1));

    // In the same order as ModBlocks.allCables().
    private static final List<DeferredItem<BlockItem>> CABLES = new ArrayList<>();

    static {
        for (DeferredBlock<NetworkCableBlock> block : ModBlocks.allCables()) {
            CABLES.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    private ModItems() {}

    public static List<DeferredItem<BlockItem>> allCables() {
        return CABLES;
    }

    public static DeferredItem<PartItem> part(PartType type) {
        return PARTS.get(type);
    }

    public static DeferredItem<StorageTierItem> storageDie(StorageTier tier) {
        return DIES.get(tier);
    }

    public static DeferredItem<StorageDriveItem> storageDrive(StorageTier tier) {
        return storageDrive(ResourceType.ITEM, tier);
    }

    public static DeferredItem<StorageDriveItem> storageDrive(ResourceType type, StorageTier tier) {
        return DRIVES.get(type).get(tier);
    }

    public static DeferredItem<LtoTapeItem> tape(TapeGeneration generation) {
        return TAPES.get(generation);
    }
}
