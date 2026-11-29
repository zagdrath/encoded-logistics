/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.gametest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.zagdrath.encodedlogistics.Config;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.block.ControllerState;
import net.zagdrath.encodedlogistics.block.NetworkControllerBlock;
import net.zagdrath.encodedlogistics.blockentity.NetworkControllerBlockEntity;
import net.zagdrath.encodedlogistics.machine.MachineBridges;
import net.zagdrath.encodedlogistics.multiblock.ControllerFrame;
import net.zagdrath.encodedlogistics.multiblock.ControllerStructures;
import net.zagdrath.encodedlogistics.network.NetworkSnapshot;
import net.zagdrath.encodedlogistics.network.NetworkStatus;
import net.zagdrath.encodedlogistics.registry.ModBlocks;

// In-game tests of the Network Controller, cables and infrastructure, run with `gradlew runGameTestServer` or `/test runall` in a dev client.
public final class EncodedLogisticsGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION,
            EncodedLogistics.MODID);
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    private static final Map<String, Consumer<GameTestHelper>> ALONE_TESTS = new LinkedHashMap<>();
    // Run only while the Arcforge integration is on (Arcforge in the run: -Parcforge_jar=...), with longer to finish.
    private static final Map<String, Consumer<GameTestHelper>> ARCFORGE_TESTS = new LinkedHashMap<>();
    // Dynamic routing: Routers take a few seconds to find each other and converge, so these get longer.
    private static final Map<String, Consumer<GameTestHelper>> ROUTING_TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("frame_forms", EncodedLogisticsGameTests::frameForms);
        TESTS.put("filled_face_is_invalid", EncodedLogisticsGameTests::filledFaceIsInvalid);
        TESTS.put("long_line_is_too_large", EncodedLogisticsGameTests::longLineIsTooLarge);
        TESTS.put("breaking_splits_structures", EncodedLogisticsGameTests::breakingSplitsStructures);
        TESTS.put("power_cycle", EncodedLogisticsGameTests::powerCycle);
        TESTS.put("energy_pools_across_structure", EncodedLogisticsGameTests::energyPoolsAcrossStructure);
        TESTS.put("cable_colours_connect", CableGameTests::coloursConnect);
        TESTS.put("cable_joins_controller", CableGameTests::cableJoinsController);
        TESTS.put("cable_dyeing_recolours", CableGameTests::dyeingRecolours);
        TESTS.put("cable_on_part_host", CableGameTests::cableOnPartHost);
        TESTS.put("cable_shapes", CableGameTests::shapes);
        TESTS.put("fiber_cable", InfrastructureGameTests::fiberCable);
        TESTS.put("anchor_blocks_side", InfrastructureGameTests::anchorBlocksSide);
        TESTS.put("facades", InfrastructureGameTests::facades);
        TESTS.put("facade_dressing", InfrastructureGameTests::facadeDressing);
        TESTS.put("inlet_fills_controller_then_bank", InfrastructureGameTests::inletFillsControllerThenBank);
        TESTS.put("creative_capacitor_bank", InfrastructureGameTests::creativeBank);
        TESTS.put("isolator_splits_network", InfrastructureGameTests::isolatorSplitsNetwork);
        TESTS.put("lithography_press_etches", Phase1GameTests::lithographyPressEtches);
        TESTS.put("drive_storage", Phase1GameTests::driveStorage);
        TESTS.put("new_drives_stack", DriveCopyGameTests::newDrivesStack);
        TESTS.put("copied_drive_in_bay", DriveCopyGameTests::copiedDriveInBay);
        TESTS.put("creative_drive_copy", DriveCopyGameTests::creativeCopy);
        TESTS.put("empty_drive_goes_blank", DriveCopyGameTests::emptyDriveGoesBlank);
        TESTS.put("access_terminals", Phase1GameTests::terminals);
        TESTS.put("typed_drives", TypedStorageGameTests::typedDrives);
        TESTS.put("storage_key_codecs", TypedStorageGameTests::keyCodecs);
        TESTS.put("energy_drives", TypedStorageGameTests::energyDrives);
        TESTS.put("fluid_ingress", TypedDeviceGameTests::fluidIngress);
        TESTS.put("fluid_egress", TypedDeviceGameTests::fluidEgress);
        TESTS.put("tap_tank", TypedDeviceGameTests::tapTank);
        TESTS.put("energy_ports", TypedDeviceGameTests::energyPorts);
        TESTS.put("sensor_fluid", TypedDeviceGameTests::sensorFluid);
        TESTS.put("planes_fluid", TypedDeviceGameTests::planesFluid);
        TESTS.put("terminal_fluids", TypedDeviceGameTests::terminalFluids);
        TESTS.put("fluid_processing", TypedCraftingGameTests::fluidProcessing);
        TESTS.put("encoder_fluid_entries", Phase3GameTests::encoderFluidEntries);
        TESTS.put("elcl_typed_commands", ElclVmGameTests::typedCommands);
        TESTS.put("ingress_port", Phase2GameTests::ingressPort);
        TESTS.put("egress_port", Phase2GameTests::egressPort);
        TESTS.put("inventory_tap", Phase2GameTests::inventoryTap);
        TESTS.put("threshold_sensor", Phase2GameTests::thresholdSensor);
        TESTS.put("metal_dusts", MaterialGameTests::dusts);
        TESTS.put("storage_blocks", MaterialGameTests::storageBlocks);
        TESTS.put("every_item_craftable", RecipeGameTests::everyItemCraftable);
        TESTS.put("scheduler_forms", Phase3GameTests::schedulerForms);
        TESTS.put("encoder_encodes", Phase3GameTests::encoderEncodes);
        TESTS.put("ghost_drag", Phase3GameTests::ghostDrag);
        TESTS.put("fabricator_crafts", Phase3GameTests::fabricatorCrafts);
        TESTS.put("gateway_processes", Phase3GameTests::gatewayProcesses);
        TESTS.put("gateways_share_jobs", Phase3GameTests::gatewaysShareJobs);
        TESTS.put("bridge_joins_networks", Phase4GameTests::bridgeJoinsNetworks);
        TESTS.put("bridge_cross_dimension", Phase4GameTests::bridgeCrossDimension);
        TESTS.put("relay_range", Phase4GameTests::relayRange);
        TESTS.put("point_to_point", Phase4GameTests::pointToPoint);
        TESTS.put("point_to_point_lanes", Phase4GameTests::pointToPointLanes);
        TESTS.put("planes", Phase4GameTests::planes);
        TESTS.put("fuzzy_filter", Phase4GameTests::fuzzyFilter);
        TESTS.put("redstone_control", Phase4GameTests::redstoneControl);
        TESTS.put("mounts_on_clicked_face", PlacementGameTests::mountsOnClickedFace);
        TESTS.put("mounts_from_block_face", PlacementGameTests::mountsFromBlockFace);
        TESTS.put("mounts_through_game_mode", PlacementGameTests::mountsThroughGameMode);
        TESTS.put("result_stacks_on_cursor", TerminalGameTests::resultStacksOnCursor);
        TESTS.put("terminal_grid_actions", TerminalGameTests::gridActions);
        TESTS.put("copied_drives_count_once", PlacementGameTests::copiedDrivesCountOnce);
        TESTS.put("rack_places_and_breaks", RackGameTests::placesAndBreaks);
        TESTS.put("rack_unit_rules", RackGameTests::unitRules);
        TESTS.put("rack_console_spacing", RackGameTests::consoleSpacing);
        TESTS.put("rack_console_migration", SchematicTerminalGameTests::consoleMigration);
        TESTS.put("schematic_terminal_holders", SchematicTerminalGameTests::holders);
        TESTS.put("schematic_terminal_jobs", SchematicTerminalGameTests::jobs);
        TESTS.put("job_stall_reasons", SchematicTerminalGameTests::stallReasons);
        TESTS.put("rack_geometry", RackGameTests::geometry);
        TESTS.put("rack_targeting", RackGameTests::targeting);
        TESTS.put("rack_on_network", RackGameTests::onNetwork);
        TESTS.put("rack_elevation_record_apply", RackElevationGameTests::recordAndApply);
        TESTS.put("rack_elevation_blade_enclosure", RackElevationGameTests::bladeEnclosureContents);
        TESTS.put("rack_elevation_skip_missing", RackElevationGameTests::skipsAndReportsMissing);
        TESTS.put("rack_elevation_creative", RackElevationGameTests::creativeNeedsNoItems);
        TESTS.put("rack_elevation_shulker_same", RackElevationGameTests::shulkerBoxAndSameDevice);
        TESTS.put("rack_elevation_edit_rules", RackElevationGameTests::editRules);
        TESTS.put("rack_elevation_recipes", RackElevationGameTests::recipes);
        TESTS.put("rack_firewall", RackGameTests::firewall);
        TESTS.put("rack_access", RackSecurityGameTests::rackAccess);
        TESTS.put("rack_break_confirm", RackSecurityGameTests::rackBreakConfirm);
        TESTS.put("rack_access_open_and_offline", RackSecurityGameTests::openAndOffline);
        TESTS.put("link_card_permissions", RackSecurityGameTests::linkCards);
        TESTS.put("display_merging", DisplayGameTests::merging);
        TESTS.put("display_regions_scale", DisplayGameTests::regionsScale);
        TESTS.put("display_on_network", DisplayGameTests::onNetwork);
        TESTS.put("display_commands", DisplayGameTests::commands);
        TESTS.put("display_configuration", DisplayGameTests::configuration);
        TESTS.put("rack_ups", RackGameTests::upsCoversAndRecharges);
        TESTS.put("rack_ups_full_buffers", RackGameTests::upsOnFullBuffers);
        TESTS.put("rack_ups_on_battery", RackGameTests::upsOnBatteryIndication);
        TESTS.put("rack_ups_energy_drive", RackGameTests::upsWithEnergyDrive);
        TESTS.put("rack_router", RackGameTests::routerMovesItems);
        TESTS.put("rack_lane_pool", Rack2GameTests::lanePool);
        TESTS.put("rack_storage_devices", Rack2GameTests::storageDevices);
        TESTS.put("rack_scheduler", Rack2GameTests::rackScheduler);
        TESTS.put("rack_scheduler_pool", Rack2GameTests::rackSchedulerPool);
        TESTS.put("rack_blade_fabrication", Rack2GameTests::bladeFabrication);
        TESTS.put("job_threads", Rack2GameTests::jobThreads);
        TESTS.put("job_threads_craft_side_by_side", Rack2GameTests::jobThreadsCraftSideBySide);
        TESTS.put("rack_segments", Rack2GameTests::segments);
        TESTS.put("rack_router_wan", Rack2GameTests::routerWan);
        TESTS.put("rack_route_filters", Rack2GameTests::routeFilters);
        TESTS.put("rack_tape_archives", Rack3GameTests::tapeArchives);
        TESTS.put("rack_tape_recalls", Rack3GameTests::tapeRecalls);
        TESTS.put("rack_plan_with_tape", Rack3GameTests::planWithTape);
        TESTS.put("plan_alternate_recipes", Rack3GameTests::planAlternates);
        TESTS.put("rack_wireless_controller", Rack3GameTests::wirelessController);
        TESTS.put("wireless_port_capacity_fault", WirelessGameTests::portCapacityAndFault);
        TESTS.put("wireless_bridge_segment", WirelessGameTests::bridgeSegment);
        TESTS.put("wireless_survives_reload", WirelessGameTests::survivesReload);
        TESTS.put("wireless_port_matches_wired", WirelessGameTests::portMatchesWired);
        TESTS.put("wireless_hd_ap_thirty_two_clients", WirelessGameTests::hdApThirtyTwoClients);
        TESTS.put("wireless_hd_ap_client_33_refused", WirelessGameTests::hdApClient33Refused);
        TESTS.put("midrange_footprints", MidrangeGameTests::footprints);
        TESTS.put("midrange_expansion_cabinet", MidrangeGameTests::expansionCabinet);
        TESTS.put("midrange_integrated_zones", MidrangeGameTests::integratedZones);
        TESTS.put("midrange_peripherals", MidrangeGameTests::peripherals);
        TESTS.put("midrange_printer_pages", MidrangeGameTests::printerPages);
        TESTS.put("midrange_printer_no_system", MidrangeGameTests::printerWithoutMidrange);
        TESTS.put("midrange_system_crafts", MidrangeGameTests::systemCrafts);
        TESTS.put("midrange_tiers", MidrangeGameTests::tiers);
        TESTS.put("midrange_screens", MidrangeGameTests::screens);
        TESTS.put("midrange_controller", MidrangeGameTests::controller);
        TESTS.put("midrange_storage_drives", MidrangeGameTests::storageDrives);
        TESTS.put("rack_console", Rack3GameTests::rackConsole);
        TESTS.put("rack_six_units_and_upgrades", Rack3GameTests::sixUnitsAndUpgrades);
        TESTS.put("desk_screen", DeskGameTests::deskScreen);
        TESTS.put("desk_withdraws", DeskGameTests::deskWithdraws);
        TESTS.put("desk_commands", DeskGameTests::deskCommands);
        TESTS.put("control_interface", ControlInterfaceGameTests::controlInterface);
        TESTS.put("signal_standalone", SignalGameTests::standalone);
        TESTS.put("signal_networked", SignalGameTests::networked);
        TESTS.put("signal_midi", SignalGameTests::midi);
        TESTS.put("plc_standalone", PlcGameTests::standalone);
        TESTS.put("plc_networked", PlcGameTests::networked);
        TESTS.put("elcl_os_commands", ElclGameTests::osCommands);
        TESTS.put("elcl_persistence", ElclStoreGameTests::persistence);
        TESTS.put("elcl_storage_full", ElclStoreGameTests::storageFull);
        TESTS.put("elcl_retention", ElclStoreGameTests::retention);
        TESTS.put("elcl_library_authority", ElclStoreGameTests::libraryAuthority);
        TESTS.put("device_names_migration", DeviceNameGameTests::migration);
        TESTS.put("device_names_stable", DeviceNameGameTests::addRemoveRename);
        TESTS.put("device_names_moved", DeviceNameGameTests::moved);
        TESTS.put("device_locate_box", ElclStoreGameTests::locateBox);
        TESTS.put("elcl_mod_commands", ElclVmGameTests::modCommands);
        TESTS.put("elcl_interactive_call", ElclVmGameTests::interactiveCall);
        TESTS.put("elcl_examples", ElclVmGameTests::examples);
        TESTS.put("batch_compute_server", BatchJobGameTests::computeServer);
        TESTS.put("batch_queue_and_hosts", BatchJobGameTests::queueAndHosts);
        TESTS.put("batch_restart", BatchJobGameTests::restart);
        TESTS.put("batch_budget", BatchJobGameTests::budget);
        TESTS.put("batch_logs", BatchJobGameTests::logs);
        TESTS.put("schedule_entries", SchedulingGameTests::schedules);
        TESTS.put("trigger_items", SchedulingGameTests::itemTrigger);
        TESTS.put("trigger_events", SchedulingGameTests::eventTriggers);
        TESTS.put("trigger_power", SchedulingGameTests::powerTriggers);
        TESTS.put("trigger_storage", SchedulingGameTests::storageTrigger);
        TESTS.put("security_authority", SecurityGameTests::authority);
        TESTS.put("security_signon", SecurityGameTests::signOn);
        TESTS.put("diskette_save_restore", InterfaceGameTests::saveRestore);
        TESTS.put("printer_print", InterfaceGameTests::printing);
        TESTS.put("recipe_library", InterfaceGameTests::recipeLibrary);
        TESTS.put("folder_sync", FolderSyncGameTests::roundTrip);
        TESTS.put("swivel_chair", DeskGameTests::swivelChair);
        TESTS.put("rack_monitoring", Rack2GameTests::monitoring);
        TESTS.put("rack_copied_drives", Rack2GameTests::copiedDrives);
        TESTS.put("rack_controller_standalone", RackControllerGameTests::standalone);
        TESTS.put("rack_controller_conflict_block", RackControllerGameTests::conflictWithBlock);
        TESTS.put("rack_controller_conflict_sizes", RackControllerGameTests::conflictBetweenSizes);
        TESTS.put("rack_controller_pair_failover", RackControllerGameTests::pairFailover);
        TESTS.put("rack_bottom_entry", RackControllerGameTests::bottomEntry);
        TESTS.put("rack_power_port", RackCablingGameTests::powerPort);
        TESTS.put("rack_bonding_and_shedding", RackCablingGameTests::bondingAndShedding);
        TESTS.put("rack_mismatch", RackCablingGameTests::mismatch);
        TESTS.put("device_topology", RackCablingGameTests::deviceTopology);
        TESTS.put("device_topology_pair", RackCablingGameTests::deviceTopologyPair);
        TESTS.put("job_returned_through_port", CraftingCompletionGameTests::returnedThroughPort);
        TESTS.put("job_returned_through_gateway", CraftingCompletionGameTests::returnedThroughGateway);
        TESTS.put("job_cut_by_stonecutter", CraftingCompletionGameTests::cutByStonecutter);
        TESTS.put("job_cancel_while_waiting", CraftingCompletionGameTests::cancelWhileWaiting);
        TESTS.put("job_survives_reload", CraftingCompletionGameTests::survivesReload);
        TESTS.put("job_toast_to_requester", CraftingCompletionGameTests::toastToRequester);
        TESTS.put("job_toast_cancelled_failed", CraftingCompletionGameTests::toastCancelledAndFailed);
        TESTS.put("job_offline_requester_queued", CraftingCompletionGameTests::offlineRequesterQueued);
        TESTS.put("history_completed_port", CraftHistoryGameTests::completedThroughPort);
        TESTS.put("history_completed_gateway", CraftHistoryGameTests::completedThroughGateway);
        TESTS.put("history_cancelled_failed", CraftHistoryGameTests::cancelledAndFailed);
        TESTS.put("history_requested_by_script", CraftHistoryGameTests::requestedByScript);
        TESTS.put("history_retention_persistence", CraftHistoryGameTests::retentionAndPersistence);
        TESTS.put("history_commands", CraftHistoryGameTests::commands);
        TESTS.put("share_read", SharingGameTests::shareRead);
        TESTS.put("share_read_write", SharingGameTests::shareReadWrite);
        TESTS.put("share_crafting", SharingGameTests::shareCrafting);
        TESTS.put("share_bidirectional", SharingGameTests::shareBidirectional);
        TESTS.put("share_not_transitive", SharingGameTests::shareNotTransitive);
        TESTS.put("share_stops_with_switch", SharingGameTests::shareStopsWithSwitch);
        TESTS.put("share_old_routes_move", SharingGameTests::oldRoutesMove);
        TESTS.put("share_ingress_overflow", SharingGameTests::ingressOverflow);
        TESTS.put("share_ingress_no_room", SharingGameTests::ingressNoRoom);
        TESTS.put("share_ingress_partial", SharingGameTests::ingressPartial);
        TESTS.put("share_ingress_fluid_overflow", SharingGameTests::ingressFluidOverflow);
        TESTS.put("share_wireless_ingress_overflow", SharingGameTests::wirelessIngressOverflow);
        TESTS.put("db_files", DatabaseGameTests::files);
        TESTS.put("db_programs", DatabaseGameTests::programs);
        TESTS.put("db_query", DatabaseGameTests::query);
        TESTS.put("db_system_files", DatabaseGameTests::systemFiles);
        TESTS.put("db_copies", DatabaseGameTests::copies);
        TESTS.put("db_persistence", DatabaseGameTests::persistence);
        TESTS.put("db_limits", DatabaseGameTests::limits);
        TESTS.put("db_authority", DatabaseGameTests::authority);
        TESTS.put("db_example", DatabaseGameTests::example);
        TESTS.put("db_screens", DatabaseGameTests::screens);
        TESTS.put("db_save_restore", DatabaseGameTests::saveRestore);
        TESTS.put("db_display_table", DatabaseGameTests::displayTable);
        ARCFORGE_TESTS.put("arcforge_attach_adopt_break", ArcforgeGameTests::attachAdoptAndBreak);
        ARCFORGE_TESTS.put("arcforge_take_off", ArcforgeGameTests::takeOff);
        ARCFORGE_TESTS.put("arcforge_survives_reload", ArcforgeGameTests::survivesReload);
        ARCFORGE_TESTS.put("arcforge_gateway_job", ArcforgeGameTests::gatewayJob);
        ARCFORGE_TESTS.put("arcforge_power_from_network", ArcforgeGameTests::powerFromNetwork);
        ARCFORGE_TESTS.put("arcforge_commands", ArcforgeGameTests::commands);
        ARCFORGE_TESTS.put("arcforge_triggers", ArcforgeGameTests::triggers);
        ROUTING_TESTS.put("routing_multi_hop", RoutingGameTests::multiHop);
        ROUTING_TESTS.put("routing_acl_on_route", RoutingGameTests::aclOnRoute);
        ROUTING_TESTS.put("routing_exchange_peering", RoutingGameTests::exchangePeering);
        ROUTING_TESTS.put("routing_vlan_trunking", RoutingGameTests::vlanTrunking);
        ROUTING_TESTS.put("routing_directory_control", RoutingGameTests::directoryControl);
        TESTS.put("optical_span_loss", OpticalGameTests::spanLoss);
        ROUTING_TESTS.put("optical_multiplexer_channel", OpticalGameTests::multiplexerChannel);
        ROUTING_TESTS.put("optical_chassis_switch", OpticalGameTests::chassisSwitch);
        ROUTING_TESTS.put("optical_blade_enclosure", OpticalGameTests::bladeEnclosure);
        ROUTING_TESTS.put("optical_shelf_protection", OpticalGameTests::shelfProtection);
        TESTS.put("solve_link_ends", SolveGameTests::linkEnds);
        // Each in a batch of its own: the hall is far bigger than a test's usual space, and the interval test changes a
        // config value the others run with.
        ALONE_TESTS.put("solve_stress", SolveGameTests::stressHall);
        ALONE_TESTS.put("solve_interval", SolveGameTests::interval);
        ALONE_TESTS.forEach((name, test) -> FUNCTIONS.register(name, () -> test));
        TESTS.forEach((name, test) -> FUNCTIONS.register(name, () -> test));
        ROUTING_TESTS.forEach((name, test) -> FUNCTIONS.register(name, () -> test));
        ARCFORGE_TESTS.forEach((name, test) -> FUNCTIONS.register(name, () -> test));
    }

    private EncodedLogisticsGameTests() {}

    public static void register(IEventBus modEventBus) {
        FUNCTIONS.register(modEventBus);
        modEventBus.addListener(EncodedLogisticsGameTests::registerTests);
        // The game test server works a network out on the tick after every change: the tests place blocks a tick or two
        // apart and look straight away. SolveGameTests checks the interval itself.
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            if (event.getServer() instanceof GameTestServer) {
                Config.RESOLVE_INTERVAL.set(0);
            }
        });
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(EncodedLogistics.id("default"));
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, Level.OVERWORLD, Identifier.withDefaultNamespace("empty"),
                200, 0, true, Rotation.NONE, false, 1, 1, false, 10);
        TESTS.keySet().forEach(name -> event.registerTest(EncodedLogistics.id(name), new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, EncodedLogistics.id(name)), data)));
        TestData<Holder<TestEnvironmentDefinition<?>>> routing = new TestData<>(environment, Level.OVERWORLD, Identifier.withDefaultNamespace("empty"),
                600, 0, true, Rotation.NONE, false, 1, 1, false, 10);
        ROUTING_TESTS.keySet().forEach(name -> event.registerTest(EncodedLogistics.id(name), new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, EncodedLogistics.id(name)), routing)));
        ALONE_TESTS.keySet().forEach(name -> {
            TestData<Holder<TestEnvironmentDefinition<?>>> alone = new TestData<>(event.registerEnvironment(EncodedLogistics.id(name)), Level.OVERWORLD,
                    Identifier.withDefaultNamespace("empty"), 600, 0, true, Rotation.NONE, false, 1, 1, false, 10);
            event.registerTest(EncodedLogistics.id(name), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, EncodedLogistics.id(name)), alone));
        });
        if (MachineBridges.enabled()) {
            TestData<Holder<TestEnvironmentDefinition<?>>> longer = new TestData<>(environment, Level.OVERWORLD, Identifier.withDefaultNamespace("empty"),
                    1_200, 0, true, Rotation.NONE, false, 1, 1, false, 10);
            // The reload test replaces the level's bridges wholesale: in a batch of its own, so the others' aren't swapped under them.
            Holder<TestEnvironmentDefinition<?>> alone = event.registerEnvironment(EncodedLogistics.id("arcforge_reload"));
            TestData<Holder<TestEnvironmentDefinition<?>>> reload = new TestData<>(alone, Level.OVERWORLD, Identifier.withDefaultNamespace("empty"),
                    1_200, 0, true, Rotation.NONE, false, 1, 1, false, 10);
            ARCFORGE_TESTS.keySet().forEach(name -> event.registerTest(EncodedLogistics.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, EncodedLogistics.id(name)), name.equals("arcforge_survives_reload") ? reload : longer)));
        }
    }

    // --- Helpers ---

    private static void controller(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, ModBlocks.NETWORK_CONTROLLER.get());
    }

    // The edge blocks of a box with its low corner at (0, 1, 0).
    private static void frame(GameTestHelper helper, int sizeX, int sizeY, int sizeZ) {
        BlockPos min = new BlockPos(0, 1, 0);
        BlockPos max = min.offset(sizeX - 1, sizeY - 1, sizeZ - 1);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (ControllerFrame.isEdge(pos, min, max)) {
                controller(helper, pos.immutable());
            }
        }
    }

    private static BlockState state(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos);
    }

    private static void assertShown(GameTestHelper helper, BlockPos pos, boolean formed, ControllerState shown) {
        BlockState state = state(helper, pos);
        helper.assertTrue(state.getValue(NetworkControllerBlock.FORMED) == formed, "formed at " + pos + " is " + state.getValue(NetworkControllerBlock.FORMED));
        helper.assertTrue(state.getValue(NetworkControllerBlock.STATE) == shown, "state at " + pos + " is " + state.getValue(NetworkControllerBlock.STATE));
    }

    private static NetworkSnapshot snapshot(GameTestHelper helper, BlockPos pos) {
        long id = helper.getBlockEntity(pos, NetworkControllerBlockEntity.class).getStructureId();
        return ControllerStructures.get(helper.getLevel()).snapshot(id);
    }

    private static long structureId(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, NetworkControllerBlockEntity.class).getStructureId();
    }

    private static int insert(GameTestHelper helper, BlockPos pos, int amount) {
        EnergyHandler handler = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(handler != null, "No energy handler at " + pos);
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(amount, transaction);
            transaction.commit();
            return inserted;
        }
    }

    // --- Tests ---

    // A 3x3x3 frame forms one 20-block structure; without power it shows offline.
    private static void frameForms(GameTestHelper helper) {
        frame(helper, 3, 3, 3);
        helper.startSequence()
                .thenIdle(2)
                .thenExecute(() -> {
                    long id = structureId(helper, new BlockPos(0, 1, 0));
                    for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(2, 3, 2))) {
                        if (state(helper, pos).getBlock() instanceof NetworkControllerBlock) {
                            assertShown(helper, pos, true, ControllerState.OFFLINE);
                            helper.assertTrue(structureId(helper, pos) == id, "Two structures in one frame");
                        }
                    }
                    NetworkSnapshot snapshot = snapshot(helper, new BlockPos(0, 1, 0));
                    helper.assertTrue(snapshot.blocks() == 20, "Frame has " + snapshot.blocks() + " blocks");
                    helper.assertTrue(snapshot.sizeX() == 3 && snapshot.sizeY() == 3 && snapshot.sizeZ() == 3, "Frame is not 3x3x3");
                    helper.assertTrue(snapshot.capacity() == 20 * 25_000L, "Buffer is " + snapshot.capacity());
                    helper.assertTrue(snapshot.status() == NetworkStatus.NO_POWER, "Status is " + snapshot.status());
                })
                .thenSucceed();
    }

    // Filling a face centre turns the whole group red; removing it forms the frame again.
    private static void filledFaceIsInvalid(GameTestHelper helper) {
        frame(helper, 3, 3, 3);
        BlockPos centre = new BlockPos(1, 2, 0);
        helper.startSequence()
                .thenIdle(2)
                .thenExecute(() -> controller(helper, centre))
                .thenIdle(2)
                .thenExecute(() -> {
                    assertShown(helper, new BlockPos(0, 1, 0), false, ControllerState.ERROR);
                    assertShown(helper, centre, false, ControllerState.ERROR);
                    helper.assertTrue(snapshot(helper, centre).status() == NetworkStatus.INVALID_SHAPE, "Not invalid_shape");
                })
                .thenExecute(() -> helper.setBlock(centre, Blocks.AIR))
                .thenIdle(2)
                .thenExecute(() -> assertShown(helper, new BlockPos(2, 3, 2), true, ControllerState.OFFLINE))
                .thenSucceed();
    }

    // A line of 8 is too large; one of 7 forms.
    private static void longLineIsTooLarge(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            controller(helper, new BlockPos(x, 1, 0));
        }
        helper.startSequence()
                .thenIdle(2)
                .thenExecute(() -> {
                    assertShown(helper, new BlockPos(3, 1, 0), false, ControllerState.ERROR);
                    helper.assertTrue(snapshot(helper, new BlockPos(0, 1, 0)).status() == NetworkStatus.TOO_LARGE, "Not too_large");
                })
                .thenExecute(() -> helper.setBlock(new BlockPos(7, 1, 0), Blocks.AIR))
                .thenIdle(2)
                .thenExecute(() -> assertShown(helper, new BlockPos(0, 1, 0), true, ControllerState.OFFLINE))
                .thenSucceed();
    }

    // Breaking the middle of a line leaves two separate single blocks.
    private static void breakingSplitsStructures(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) {
            controller(helper, new BlockPos(x, 1, 0));
        }
        helper.startSequence()
                .thenIdle(2)
                .thenExecute(() -> helper.assertTrue(structureId(helper, new BlockPos(0, 1, 0)) == structureId(helper, new BlockPos(2, 1, 0)),
                        "Line is not one structure"))
                .thenExecute(() -> helper.setBlock(new BlockPos(1, 1, 0), Blocks.AIR))
                .thenIdle(2)
                .thenExecute(() -> {
                    helper.assertTrue(structureId(helper, new BlockPos(0, 1, 0)) != structureId(helper, new BlockPos(2, 1, 0)),
                            "Halves still share a structure");
                    assertShown(helper, new BlockPos(0, 1, 0), false, ControllerState.OFFLINE);
                    helper.assertTrue(snapshot(helper, new BlockPos(2, 1, 0)).single(), "Half is not a single block");
                })
                .thenSucceed();
    }

    // FE brings a controller online (and lit); draining the buffer takes it to no_power; more FE brings it back.
    private static void powerCycle(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        controller(helper, pos);
        helper.startSequence()
                .thenIdle(2)
                .thenExecute(() -> helper.assertTrue(insert(helper, pos, 10) == 10, "Didn't take 10 FE"))
                .thenIdle(1)
                .thenExecute(() -> {
                    assertShown(helper, pos, false, ControllerState.ONLINE);
                    helper.assertTrue(state(helper, pos).getLightEmission() == 4, "Not lit while online");
                    NetworkSnapshot snapshot = snapshot(helper, pos);
                    helper.assertTrue(snapshot.status() == NetworkStatus.ONLINE, "Status is " + snapshot.status());
                    helper.assertTrue(snapshot.usage() == 2.0, "Usage is " + snapshot.usage());
                })
                // 2 FE/t drains 10 FE in 5 ticks.
                .thenIdle(6)
                .thenExecute(() -> {
                    assertShown(helper, pos, false, ControllerState.OFFLINE);
                    helper.assertTrue(snapshot(helper, pos).status() == NetworkStatus.NO_POWER, "Not no_power once drained");
                    helper.assertTrue(state(helper, pos).getLightEmission() == 0, "Lit while offline");
                })
                .thenExecute(() -> insert(helper, pos, 1_000))
                .thenIdle(1)
                .thenExecute(() -> assertShown(helper, pos, false, ControllerState.ONLINE))
                .thenSucceed();
    }

    // FE fed into one face fills the whole structure, not just that block, and every face reports the structure's
    // buffer (what Jade shows).
    private static void energyPoolsAcrossStructure(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) {
            controller(helper, new BlockPos(x, 1, 0));
        }
        BlockPos end = new BlockPos(0, 1, 0);
        int[] taken = new int[1];
        helper.startSequence()
                .thenIdle(2)
                // Up to 4,096 FE/t per block: 12,288 a tick for three blocks.
                .thenExecute(() -> taken[0] = insert(helper, end, 60_000))
                .thenExecute(() -> helper.assertTrue(taken[0] == 3 * 4_096, "Took " + taken[0] + " in one tick"))
                .thenExecute(() -> {
                    for (int tick = 0; tick < 10; tick++) {
                        helper.getBlockEntity(new BlockPos(tick % 3, 1, 0), NetworkControllerBlockEntity.class).takeReceived();
                        insert(helper, end, 60_000);
                    }
                })
                .thenIdle(1)
                .thenExecute(() -> {
                    EnergyHandler far = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(new BlockPos(2, 1, 0)), Direction.UP);
                    helper.assertTrue(far != null && far.getCapacityAsLong() == 75_000, "Far face reports " + (far == null ? null : far.getCapacityAsLong()));
                    helper.assertTrue(far.getAmountAsLong() > 25_000, "Only " + far.getAmountAsLong() + " FE stored: not pooled");
                    NetworkSnapshot snapshot = snapshot(helper, end);
                    helper.assertTrue(snapshot.capacity() == 75_000 && snapshot.stored() > 25_000, "Screen shows " + snapshot.stored() + " / "
                            + snapshot.capacity());
                })
                .thenSucceed();
    }
}
