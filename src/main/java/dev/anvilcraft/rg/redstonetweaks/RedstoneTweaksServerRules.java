package dev.anvilcraft.rg.redstonetweaks;

import dev.anvilcraft.rg.RollingGateCategories;
import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.server.RGServerRules;

@RGServerRules(value = RedstoneTweaks.MOD_ID, languages = {"zh_cn", "en_us"})
public class RedstoneTweaksServerRules {
    // --- Piston & Movement (10 rules) ---
    @Rule(allowed = {"12", "16", "32", "64", "1024"}, min = "0", max = "1024", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static int pushLimit = 12;

    @Rule(allowed = {"9", "16", "32", "64", "128"}, min = "1", max = "128", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static int railPowerLimit = 9;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean quasiConnectivity = true;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE, RollingGateCategories.EXPERIMENTAL})
    public static boolean movableBlockEntities = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean movableAmethyst = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean chainStone = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean rotatorBlock = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean pistonRedirectsRedstone = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean doubleRetraction = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean customMovableBlock = false;

    // --- Redstone Components (8 rules) ---
    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean variableWoodDelays = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean repeaterHalfDelay = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.BUGFIX})
    public static boolean repeaterPriorityFix = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean comparatorReadsClock = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean comparatorBetterItemFrames = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean observerNoDetection = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static boolean redstoneDustRandomUpdateOrder = false;

    @Rule(allowed = {"8", "16", "32"}, min = "1", max = "64", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.FEATURE})
    public static int sculkSensorRange = 8;

    // --- Block Updates & Suppression (7 rules) ---
    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean fillUpdates = true;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean interactionUpdates = true;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean totallyNoBlockUpdate = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.BUGFIX})
    public static boolean yeetUpdateSuppressionCrash = false;

    @Rule(allowed = {"1000000", "2000000", "10000000"}, min = "1", max = "10000000", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static int maxChainUpdateDepth = 1000000;

    @Rule(allowed = {"48", "64", "128", "512"}, min = "1", max = "512", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static int structureBlockLimit = 48;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean liquidDamageDisabled = false;

    // --- TNT & Explosions (8 rules) ---
    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT})
    public static boolean tntDoNotUpdate = false;

    @Rule(allowed = {"-1.0", "0.0", "0.5", "1.0"}, min = "-1.0", max = "1.0", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT})
    public static double tntRandomRange = -1.0;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT})
    public static boolean tntPrimerMomentumRemoved = false;

    @Rule(allowed = {"0", "20", "40", "80", "160"}, min = "0", max = "32767", categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT})
    public static int tntFuseDuration = 80;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT, RollingGateCategories.OPTIMIZATION})
    public static boolean optimizedTNT = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT, RollingGateCategories.OPTIMIZATION})
    public static boolean mergeTNT = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT, RollingGateCategories.SURVIVAL})
    public static boolean tooledTNT = false;

    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.TNT})
    public static boolean explosionNoBlockDamage = false;

    // --- MicroTiming (1 rule) ---
    @Rule(categories = {RedstoneTweaks.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean microTiming = false;
}
