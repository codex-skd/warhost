package com.skd.warhost.automation.config;

/** 1.12 AWAutomationStatics, values kept as static defaults (config wiring is A5b). */
public final class AWAutomationStatics {
    public static int fishFarmRescanTicks = 200;
    public static int animalFarmRescanTicks = 200;

    public static int mailboxTimePerBlock = 10;
    public static int mailboxTimeForDimension = 100;

    public static int energyMinNetworkUpdateFrequency = 5;
    public static boolean enable_energy_network_updates = true;
    public static boolean enable_energy_client_updates = true;
    public static boolean renderWorkBounds = true;

    public static double low_efficiency_factor = 0.99990d;
    public static double med_efficiency_factor = 0.99995d;
    public static double high_efficiency_factor = 0.99999d;

    public static double low_transfer_max = 32.d;
    public static double med_transfer_max = 192.d;
    public static double high_transfer_max = 1024.d;

    public static double low_conduit_energy_max = 32.d;
    public static double med_conduit_energy_max = 192.d;
    public static double high_conduit_energy_max = 1024.d;

    public static double low_storage_energy_max = 9600.d;
    public static double med_storage_energy_max = 14400.d;
    public static double high_storage_energy_max = 24000.d;

    public static double stirling_generator_output = 1.d;
    public static double waterwheel_generator_output = 1.d;
    public static double hand_cranked_generator_output = 1.d;
    public static double windmill_per_size_output = 1.d;

    public static final float rpmToRpt = (float) (360.d / 60.d / 20.d);
    public static final float low_quality_rpm = 100;
    public static final float low_rpt = low_quality_rpm * rpmToRpt;

    public static double rfToTorque = 1.d / 10.d;
    public static final double mjToTorque = 1.d;
    public static double torqueToRf = 10.d;
    public static final double torqueToMj = 1.d;

    public static String[] animal_farm_pickups = new String[] {"minecraft:leather", "minecraft:beef", "minecraft:cooked_beef",
            "minecraft:chicken", "minecraft:cooked_chicken", "minecraft:feather", "minecraft:egg", "minecraft:white_wool",
            "minecraft:cooked_porkchop", "minecraft:porkchop"};

    private AWAutomationStatics() {
    }
}
