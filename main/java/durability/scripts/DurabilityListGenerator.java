package durability.scripts;

import necesse.engine.GlobalData;
import necesse.engine.registries.ItemRegistry;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import necesse.inventory.recipe.Recipes;

import java.io.*;
import java.util.Arrays;
import java.util.Iterator;

public class DurabilityListGenerator {

    //define save directory
    static File modDirectory = new File(GlobalData.appDataPath() + "cfg/mods/durability");
    static File matFile = new File(getModSavesPath().getPath() + "/material_list.cfg");
    static File recipeFile = new File(getModSavesPath().getPath() + "/recipe_list.cfg");
    static File chanceFile = new File(getModSavesPath().getPath() + "/chance_list.cfg");
    static File itemFile = new File(getModSavesPath().getPath() + "/item_list.cfg");

    //set up mod save directory
    public static File getModSavesPath() {
        if (!modDirectory.exists()) {
            modDirectory.mkdir();
        }
        return modDirectory;
    }

    //set up material file
    public static File getMaterialFile() {
        if (!matFile.exists()) {
            generateNewMatFile();
        }
        return matFile;
    }

    //set up recipe overrides
    public static File getRecipeFile() {
        if (!recipeFile.exists()) {
            generateNewRecipeFile();
        }
        return recipeFile;
    }

    //set up chance overrides
    public static File getChanceFile() {
        if (!chanceFile.exists()) {
            generateNewChanceFile();
        }
        return chanceFile;
    }

    //set up item overrides
    public static File getItemFile() {
        if (!itemFile.exists()) {
            generateNewItemFile();
        }
        return itemFile;
    }

    //generates file if missing
    private static void generateNewMatFile() {
        File listFile = new File(getModSavesPath().getPath() + "/material_list.cfg");
        try {
            FileWriter generateData = new FileWriter(listFile);
            generateData.write("anylog = 80,\n");
            generateData.append("wool = 50,\n");
            generateData.append("copperbar = 120,\n");
            generateData.append("cavespidergland = 110,\n");
            generateData.append("torch = 120,\n");
            generateData.append("ironbar = 150,\n");
            generateData.append("goldbar = 170,\n");
            generateData.append("glass = 150,\n");
            generateData.append("batwing = 140,\n");
            generateData.append("leather = 140,\n");
            generateData.append("frostshard = 180,\n");
            generateData.append("runestone = 180,\n");
            generateData.append("demonicbar = 200,\n");
            generateData.append("ivybar = 220,\n");
            generateData.append("amethyst = 270,\n");
            generateData.append("sapphire = 270,\n");
            generateData.append("emerald = 270,\n");
            generateData.append("ruby = 270,\n");
            generateData.append("voidshard = 250,\n");
            generateData.append("quartz = 270,\n");
            generateData.append("tungstenbar = 300,\n");
            generateData.append("lifequartz = 310,\n");
            generateData.append("ectoplasm = 310,\n");
            generateData.append("glacialbar = 320,\n");
            generateData.append("amber = 335,\n");
            generateData.append("myceliumbar = 350,\n");
            generateData.append("wormcarapace = 340,\n");
            generateData.append("ancientfossilbar = 380,\n");
            generateData.append("shadowessence = 440,\n");
            generateData.append("cryoessence = 440,\n");
            generateData.append("bioessence = 440,\n");
            generateData.append("primordialessence = 440,\n");
            generateData.append("bloodessence = 470,\n");
            generateData.append("spideressence = 470,\n");
            generateData.append("slimeessence = 470,\n");
            generateData.append("spideritebar = 470,\n");
            generateData.append("nightsteelbar = 470,\n");
            generateData.append("pearlescentdiamond = 470,\n");
            generateData.append("slimeum = 470,\n");
            generateData.append("repairKit = 150,\n");

            //Summoner Expansion
            generateData.append("purehorror = 278,\n");

            //Aphorea
            generateData.append("unstablegel = 157,\n");
            generateData.append("gelball = 134,\n");
            generateData.append("stardust = 211,\n");
            generateData.append("rockygel = 180,\n");

            //Soul Chasm
            generateData.append("soulmetalbar = 460,\n");

            //Vulpes Nova
            generateData.append("culbaltbarvn = 400,\n");
            generateData.append("cloudsvn = 260,\n");
            generateData.append("awakeninatorvn = 480,\n");
            generateData.append("shapeshardsvn = 400,\n");

            generateData.close();
        } catch (IOException e) {
            System.out.println("Error generating material file.");
            e.printStackTrace();
        }
    }

    private static void generateNewRecipeFile() {
        File listFile = new File(getModSavesPath().getPath() + "/recipe_list.cfg");
        try {
            FileWriter generateData = new FileWriter(listFile);
            generateData.append("ironfishingrod = ironbar,\n");
            generateData.append("goldfishingrod = goldbar,\n");
            generateData.append("overgrownfishingrod = ivybar,\n");

            generateData.write("carapacedagger = 1,\n");
            generateData.append("reinforcedkatana = 1,\n");
            generateData.append("gemstonelongsword = 1,\n");
            generateData.append("causticexecutioner = 1,\n");
            generateData.append("nightrazorboomerang = 1,\n");
            generateData.append("sandknife = 1,\n");
            generateData.append("voidboomerang = 1,\n");
            generateData.append("voidspear = 1,\n");
            generateData.append("slimeglaive = 2,\n");
            generateData.append("slimegreatsword = 2,\n");
            generateData.append("barkblade = amber,\n");
            generateData.append("thesoulstorm = amber,\n");

            generateData.append("shardcannon = 1,\n");
            generateData.append("arachnidwebbow = 1,\n");
            generateData.append("nightpiercer = 1,\n");
            generateData.append("slimegreatbow = 2,\n");
            generateData.append("voidgreatbow = 1,\n");

            generateData.append("sapphirestaff = 2,\n");
            generateData.append("amethyststaff = 2,\n");
            generateData.append("rubystaff = 2,\n");
            generateData.append("emeraldstaff = 3,\n");
            generateData.append("bloodbolt = 1,\n");
            generateData.append("bloodvolley = 1,\n");
            generateData.append("refractor = 1,\n");
            generateData.append("webweaver = 1,\n");
            generateData.append("bloodgrimoire = nightsteelbar,\n");

            generateData.append("phantompopper = 1,\n");
            generateData.append("ancientdredgingstaff = 1,\n");
            generateData.append("slimestaff = 2,\n");
            generateData.append("crystallizedskull = 1,\n");
            generateData.append("empresscommand = 1,\n");
            generateData.append("phantomcaller = 1,\n");
            generateData.append("orbofslimes = 2,\n");

            generateData.append("slimehelmet = 1,\n");
            generateData.append("slimehat = 1,\n");
            generateData.append("slimechestplate = 1,\n");
            generateData.append("slimeboots = 1,\n");
            generateData.append("widowhelmet = 1,\n");
            generateData.append("widowchestplate = 1,\n");
            generateData.append("widowboots = 1,\n");
            generateData.append("voidhat = 1,\n");
            generateData.append("voidmask = 1,\n");
            generateData.append("voidrobe = 1,\n");
            generateData.append("voidboots = 1,\n");

            generateData.append("chefsspecial = repairkit,\n");
            generateData.append("antiquesword = ancientfossilbar,\n");
            generateData.append("bloodclaw = nightsteelbar,\n");
            generateData.append("anchorandchain = myceliumbar,\n");
            generateData.append("brutesbattleaxe = runestone,\n");
            generateData.append("cutlass = ironbar,\n");
            generateData.append("heavyhammer = ironbar,\n");
            generateData.append("katana = goldbar,\n");
            generateData.append("lightninghammer = voidshard,\n");
            generateData.append("nunchucks = anylog,\n");
            generateData.append("razorbladeboomerang = ivybar,\n");
            generateData.append("spiderclaw = ironbar,\n");
            generateData.append("vulturestalon = quartz,\n");
            generateData.append("copperpitchfork = copperbar,\n");

            generateData.append("machinegun = demonicbar,\n");
            generateData.append("webbedgun = silk,\n");
            generateData.append("seedgun = anylog,\n");
            generateData.append("snowlauncher = snowball,\n");
            generateData.append("shotgun = demonicbar,\n");
            generateData.append("handgun = ironbar,\n");
            generateData.append("handcannon = tungstenbar,\n");
            generateData.append("captorsshortbow = runestone,\n");
            generateData.append("vulturesburst = quartz,\n");
            generateData.append("antiquebow = ancientfossilbar,\n");
            generateData.append("sniperrifle = quartz,\n");
            generateData.append("thecrimsonsky = nightsteelbar,\n");
            generateData.append("flintlock = goldbar,\n");
            generateData.append("necroticbow = lifequartz,\n");

            generateData.append("voidstaff = voidshard,\n");
            generateData.append("voidmissile = voidshard,\n");
            generateData.append("swamptome = ivybar,\n");
            generateData.append("genielamp = goldbar,\n");
            generateData.append("runeboundscepter = runestone,\n");
            generateData.append("dredgingstaff = ivybar,\n");

            generateData.append("brainonastick = anylog,\n");
            generateData.append("frostpiercer = frostshard,\n");
            generateData.append("magicbranch = anylog,\n");
            generateData.append("sentientsword = runestone,\n");
            generateData.append("slimecanister = ivybar,\n");
            generateData.append("stabbybush = blueberry,\n");
            generateData.append("vulturestaff = quartz,\n");

            //Kamikaze's Arsenal
            generateData.append("boomstick = dynamitestick,\n");

            //Ranged Arsenal
            generateData.append("Light_Machinegun = tungstenbar,\n");
            generateData.append("Normal_Revolver = tungstenbar,\n");
            generateData.append("SeedGunMega = 1,\n");
            generateData.append("SeedGunShotgun = 1,\n");
            generateData.append("Flamethrower = 1,\n");

            //Summoner Expansion
            generateData.append("bloodplatemask = 1,\n");
            generateData.append("royalhive = 2,\n");
            generateData.append("wormbucket = 1,\n");
            generateData.append("goblinsword = ironbar,\n");
            generateData.append("fishianspear = myceliumbar,\n");
            generateData.append("bearhead = 1,\n");
            generateData.append("polarhead = 1,\n");
            generateData.append("enchantedbrainonastick = 2,\n");
            generateData.append("explosivesnowball = dynamitestick,\n");
            generateData.append("sunflowerstaff = 1,\n");
            generateData.append("iceblossomstaff = 1,\n");
            generateData.append("firemonestaff = 1,\n");
            generateData.append("runebonestaff = 1,\n");
            generateData.append("caveglowstaff = tungstenbar,\n");
            generateData.append("magictools = anylog,\n");
            generateData.append("shadowhorrorhood = 2,\n");
            generateData.append("shadowhorrormantle = 2,\n");
            generateData.append("shadowhorrorboots = 2,\n");
            generateData.append("spiderbridehelmet = 1,\n");
            generateData.append("spiderbridechest = 1,\n");
            generateData.append("spiderbrideboots = 1,\n");
            generateData.append("summonplaguemask = 2,\n");
            generateData.append("summonplaguerobe = 2,\n");
            generateData.append("summonplagueboots = 2,\n");

            //Aphorea
            generateData.append("unstablegelsword = 1,\n");
            generateData.append("unstablegelsaber = unstablegel,\n");
            generateData.append("voidhammer = 2,\n");
            generateData.append("woodenrod = 1,\n");
            generateData.append("copperdagger = copperbar,\n");
            generateData.append("irondagger = ironbar,\n");
            generateData.append("golddagger = goldbar,\n");
            generateData.append("broom = voidshard,\n");
            generateData.append("magicalbroom = 2,\n");
            generateData.append("swampmask = 1,\n");
            generateData.append("swamphood = 1,\n");
            generateData.append("swampchestplate = 2,\n");
            generateData.append("swampboots = 1,\n");
            generateData.append("magicalsuit = 1,\n");
            generateData.append("magicalboots = 1,\n");
            generateData.append("pinkwitchhat = stardust,\n");
            generateData.append("unstablegelgreatbow = 1,\n");
            generateData.append("unstablegelveline = 1,\n");
            generateData.append("adeptsbook = stardust,\n");
            generateData.append("frozensling = 1,\n");
            generateData.append("firesling = 1,\n");
            generateData.append("goldenwand = 1,\n");
            generateData.append("healingstaff = 1,\n");
            generateData.append("magicalvial = 1,\n");

            //Soul Chasm
            generateData.append("soulmetalsword = 1,\n");
            generateData.append("soulmetalbow = 1,\n");
            generateData.append("soulmetalspear = 1,\n");
            generateData.append("soulmetalrevolver = 2,\n");
            generateData.append("bookofsouls = 2,\n");
            generateData.append("soulstatue = 1,\n");
            generateData.append("soulscythe = soulmetalbar,\n");

            //Vulpes Nova
            generateData.append("ironsoulglaivevn = 1,\n");
            generateData.append("theblowingwindvn = 1,\n");
            generateData.append("galevn = 1,\n");
            generateData.append("hurricanevn = cloudsvn,\n");
            generateData.append("stormbringervn = 2,\n");
            generateData.append("lmgvn = 1,\n");
            generateData.append("arainydayvn = 3,\n");
            generateData.append("codblastervn = 1,\n");
            generateData.append("necromancersrequiemvn = 3,\n");
            generateData.append("queenspiderstaffvn = 1,\n");
            generateData.append("doomedbowvn = 2,\n");
            generateData.append("saplingswordvn = anylog,\n");
            generateData.append("bigbrainonastickvn = anylog,\n");
            generateData.append("woodenhelmetvn = anylog,\n");
            generateData.append("woodenchestplatevn = anylog,\n");
            generateData.append("woodenbootsvn = anylog,\n");
            generateData.append("ancientjunglehelmetvn = 2,\n");
            generateData.append("ancientjunglechestplatevn = 2,\n");
            generateData.append("ancientjunglebootsvn = 2,\n");
            generateData.append("windhatvn = 1,\n");
            generateData.append("windchestplatevn = 1,\n");
            generateData.append("windbootsvn = 1,\n");
            generateData.append("meathatvn = leather,\n");
            generateData.append("meatrobevn = leather,\n");
            generateData.append("meatbootsvn = leather,\n");
            generateData.append("stonehelmetvn = ironbar,\n");
            generateData.append("stonechestplatevn = ironbar,\n");
            generateData.append("stonebootsvn = ironbar,\n");
            generateData.append("chilledbloodplatehoodvn = frostshard,\n");
            generateData.append("chilledbloodplatehelmetvn = frostshard,\n");
            generateData.append("chilledbloodplatehatvn = frostshard,\n");
            generateData.append("chilledbloodplatechestplatevn = frostshard,\n");
            generateData.append("chilledbloodplatebootsvn = frostshard,\n");



            generateData.close();
        } catch (IOException e) {
            System.out.println("Error generating recipe file.");
            e.printStackTrace();
        }
    }

    private static void generateNewChanceFile() {
        File listFile = new File(getModSavesPath().getPath() + "/chance_list.cfg");
        try {
            FileWriter generateData = new FileWriter(listFile);
            generateData.append("spiderclaw = 0.75,\n");

            generateData.write("deathripper = 0.55,\n");
            generateData.append("shardcannon = 0.45,\n");
            generateData.append("snowlauncher = 0.55,\n");

            generateData.append("venomshower = 0.25,\n");
            generateData.append("sparkler = 0.35,\n");
            generateData.append("genielamp = 0.23,\n");
            generateData.append("emeraldwand = 0.55,\n");

            //Ranged Arsenal
            generateData.append("Flamethrower = 0.85,\n");
            generateData.append("Light_Machinegun = 0.48,\n");
            generateData.append("Normal_Revolver = 0.55,\n");

            //Kamikaze's Arsenal
            generateData.append("flamer = 0.75,\n");

            //Vulpes Nova
            generateData.append("stormbringervn = 0.55,\n");
            generateData.append("hurricanevn = 0.35,\n");
            generateData.append("lmgvn = 0.45,\n");
            generateData.append("arainydayvn = 0.7,\n");

            generateData.close();
        } catch (IOException e) {
            System.out.println("Error generating chance file.");
            e.printStackTrace();
        }
    }

    private static void generateNewItemFile() {
        File listFile = new File(getModSavesPath().getPath() + "/item_list.cfg");
        try {
            FileWriter generateData = new FileWriter(listFile);
            generateData.write("ravenlordsheaddress = 550,\n");
            generateData.append("ravenlordschestplate = 550,\n");
            generateData.append("ravenlordsboots = 550,\n");
            generateData.append("dawnhelmet = 500,\n");
            generateData.append("dawnchestplate = 500,\n");
            generateData.append("dawnboots = 500,\n");
            generateData.append("duskhelmet = 500,\n");
            generateData.append("duskchestplate = 500,\n");
            generateData.append("duskboots = 500,\n");
            generateData.append("arcanichelmet = 500,\n");
            generateData.append("arcanicchestplate = 500,\n");
            generateData.append("arcanicboots = 500,\n");
            generateData.append("ninjahood = 350,\n");
            generateData.append("ninjarobe = 350,\n");
            generateData.append("ninjashoes = 350,\n");
            generateData.append("witchhat = 250,\n");
            generateData.append("witchrobe = 250,\n");
            generateData.append("witchshoes = 250,\n");
            generateData.append("cheattool = 9999,\n");
            generateData.append("multitool = 400,\n");

            generateData.append("chefsspecial = 444,\n");
            generateData.append("anchorandchain = 400,\n");
            generateData.append("boxingglovegun = 220,\n");
            generateData.append("brutesbattleaxe = 200,\n");
            generateData.append("butcherscleaver = 300,\n");
            generateData.append("cutlass = 250,\n");
            generateData.append("heavyhammer = 230,\n");
            generateData.append("katana = 250,\n");
            generateData.append("lightninghammer = 250,\n");
            generateData.append("necroticgreatsword = 386,\n");
            generateData.append("nunchucks = 200,\n");
            generateData.append("ravenbeakspear = 500,\n");
            generateData.append("ravenwinggreatsword = 500,\n");
            generateData.append("razorbladeboomerang = 280,\n");
            generateData.append("rollingpin = 300,\n");
            generateData.append("spiderclaw = 267,\n");
            generateData.append("vulturestalon = 283,\n");
            generateData.append("mlg1 = 9999,\n");
            generateData.append("mlg2 = 9999,\n");
            generateData.append("hook = 240,\n");
            generateData.append("copperpitchfork = 180,\n");

            generateData.append("machinegun = 200,\n");
            generateData.append("webbedgun = 230,\n");
            generateData.append("seedgun = 300,\n");
            generateData.append("snowlauncher = 500,\n");
            generateData.append("theravensnest = 500,\n");
            generateData.append("shotgun = 150,\n");
            generateData.append("handgun = 130,\n");
            generateData.append("handcannon = 150,\n");
            generateData.append("captorsshortbow = 240,\n");
            generateData.append("flintlock = 310,\n");
            generateData.append("necroticbow = 280,\n");

            generateData.append("voidstaff = 200,\n");
            generateData.append("voidmissile = 200,\n");
            generateData.append("swamptome = 250,\n");
            generateData.append("genielamp = 260,\n");
            generateData.append("runeboundscepter = 220,\n");

            generateData.append("brainonastick = 160,\n");
            generateData.append("frostpiercer = 170,\n");
            generateData.append("magicbranch = 150,\n");
            generateData.append("sentientsword = 140,\n");
            generateData.append("slimecanister = 210,\n");
            generateData.append("stabbybush = 210,\n");
            generateData.append("vulturestaff = 200,\n");

            //Cheat Equipment
            generateData.append("GGPickaxe = 9999,\n");
            generateData.append("GGAxe = 9999,\n");
            generateData.append("GGShovel = 9999,\n");
            generateData.append("GGTool = 9999,\n");
            generateData.append("GGSword = 9999,\n");
            generateData.append("GGBow = 9999,\n");
            generateData.append("GGGun = 9999,\n");
            generateData.append("GGFolio = 9999,\n");
            generateData.append("GGSummon = 9999,\n");
            generateData.append("GGProtectivePendant = 9999,\n");

            //Kamikaze's Arsenal
            generateData.append("boomstick = 160,\n");

            //Ranged Aresenal
            generateData.append("Light_Machinegun = 260,\n");
            generateData.append("Flamethrower = 300,\n");
            generateData.append("ProduceCannonMega = 400,\n");
            generateData.append("SeedGunMega = 420,\n");

            //Summoner Expansion
            generateData.append("royalhive = 160,\n");
            generateData.append("wormbucket = 211,\n");
            generateData.append("goblinsword = 170,\n");
            generateData.append("bearhead = 210,\n");
            generateData.append("polarhead = 190,\n");
            generateData.append("explosivesnowball = 160,\n");
            generateData.append("sunflowerstaff = 130,\n");
            generateData.append("iceblossomstaff = 130,\n");
            generateData.append("firemonestaff = 130,\n");
            generateData.append("vampirecoffin = 430,\n");
            generateData.append("magiccastlecandelabra = 420,\n");
            generateData.append("magicdungeoncandelabra = 240,\n");
            generateData.append("magictools = 100,\n");
            generateData.append("bookmushroom = 160,\n");
            generateData.append("bookbee = 100,\n");
            generateData.append("bookmagma = 160,\n");
            generateData.append("bookfrozen = 210,\n");

            //Aphorea
            generateData.append("blowgun = 111,\n");
            generateData.append("adeptsbook = 298,\n");
            generateData.append("firesling = 160,\n");
            generateData.append("frozensling = 180,\n");

            //Soul Chasm
            generateData.append("soulscythe = 500,\n");

            //Vulpes Nova
            generateData.append("theblowingwindvn = 270,\n");
            generateData.append("codblastervn = 300,\n");
            generateData.append("queenspiderstaffvn = 199,\n");
            generateData.append("unholytomevn = 430,\n");
            generateData.append("bigbrainonastickvn = 200,\n");
            generateData.append("verdantstaffvn = 180,\n");
            generateData.append("stonehelmetvn = 200,\n");
            generateData.append("stonechestplatevn = 200,\n");
            generateData.append("stonebootsvn = 200,\n");
            generateData.append("chilledbloodplatehoodvn = 222,\n");
            generateData.append("chilledbloodplatehelmetvn = 222,\n");
            generateData.append("chilledbloodplatehatvn = 222,\n");
            generateData.append("chilledbloodplatechestplatevn = 222,\n");
            generateData.append("chilledbloodplatebootsvn = 222,\n");

            generateData.close();
        } catch (IOException e) {
            System.out.println("Error generating items file.");
            e.printStackTrace();
        }
    }

    //checks file for valid item durability
    public static int checkMatFile(Item item, InventoryItem inventoryItem) {
        File listFile = getMaterialFile();
        File recipeFile = getRecipeFile();
        int value = -1;
        int slot = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(listFile));
            Object[] array = reader.lines().toArray().clone();
            reader.close();
            Iterator<Object> durLines = Arrays.stream(array).iterator();

            BufferedReader readerR = new BufferedReader(new FileReader(recipeFile));
            Object[] arrayR = readerR.lines().toArray().clone();
            readerR.close();
            Iterator<Object> recLines = Arrays.stream(arrayR).iterator();

            while (recLines.hasNext()) {
                String content = (String) recLines.next();
                String checkStr = content.substring(0,content.indexOf("=")-1);
                if (item.getStringID().equalsIgnoreCase(checkStr)) {
                    content = content.substring(content.indexOf("=")+2,content.indexOf(","));
                    try {
                        slot = Integer.valueOf(content);
                    } catch (NumberFormatException e) {
                        slot = -1;
                    }
                    break;
                }
            }

            while (durLines.hasNext()) {
                String content = (String) durLines.next();
                if (!Recipes.getRecipesFromResult(item.getID()).isEmpty() && slot > -1) {
                    if (Recipes.getRecipesFromResult(inventoryItem.item.getID()).get(0).ingredients.length < 1) {
                        if (content.contains(inventoryItem.getGndData().getString("durabilityRepair"))) {
                            content = content.substring(content.indexOf("=") + 2, content.indexOf(","));
                            value = Integer.valueOf(content);
                            break;
                        }
                        break;
                    } else if (content.contains(Recipes.getRecipesFromResult(item.getID()).get(0).ingredients[slot].ingredientStringID)) {
                        content = content.substring(content.indexOf("=") + 2, content.indexOf(","));
                        value = Integer.valueOf(content);
                        break;
                    }
                } else {
                    if (inventoryItem != null && inventoryItem.getGndData().hasKey("durabilityRepair")) {
                        if (ItemRegistry.itemExists(inventoryItem.getGndData().getString("durabilityRepair"))) {
                            if (content.contains(inventoryItem.getGndData().getString("durabilityRepair"))) {
                                content = content.substring(content.indexOf("=") + 2, content.indexOf(","));
                                value = Integer.valueOf(content);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading material.");
            e.printStackTrace();
        }
        return value;
    }

    //checks for recipe overrides
    public static int checkRecipeFile(Item item) {
        File listFile = getRecipeFile();
        int value = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(listFile));
            Iterator lines = reader.lines().iterator();
            while (lines.hasNext()) {
                String content = (String) lines.next();
                String checkStr = content.substring(0,content.indexOf("=")-1);
                if (item.getStringID().equalsIgnoreCase(checkStr)) {
                    content = content.substring(content.indexOf("=")+2,content.indexOf(","));
                    try {
                        value = Integer.valueOf(content);
                    } catch (NumberFormatException e) {
                        value = -1;
                    }
                    break;
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading recipe.");
            e.printStackTrace();
        }
        return value;
    }

    public static String checkRecipeStringFile(Item item) {
        File listFile = getRecipeFile();
        String value = "";
        try {
            BufferedReader reader = new BufferedReader(new FileReader(listFile));
            Iterator lines = reader.lines().iterator();
            while (lines.hasNext()) {
                String content = (String) lines.next();
                String checkStr = content.substring(0,content.indexOf("=")-1);
                if (item.getStringID().equalsIgnoreCase(checkStr)) {
                    content = content.substring(content.indexOf("=")+2,content.indexOf(","));
                    value = content;
                    break;
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading recipe.");
            e.printStackTrace();
        }
        return value;
    }

    //check for durability chance
    public static float checkChanceFile(Item item) {
        File listFile = getChanceFile();
        float value = 0.0F;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(listFile));
            Iterator lines = reader.lines().iterator();
            while (lines.hasNext()) {
                String content = (String) lines.next();
                if (content.contains(item.getStringID() + " = ")) {
                    content = content.substring(content.indexOf("=")+2,content.indexOf(","));
                    value = Float.valueOf(content);
                    break;
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading chance.");
            e.printStackTrace();
        }
        return value;
    }

    //check for durability overrides
    public static int checkItemFile(Item item) {
        File listFile = getItemFile();
        int value = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(listFile));
            Iterator lines = reader.lines().iterator();
            while (lines.hasNext()) {
                String content = (String) lines.next();
                if (content.contains(item.getStringID() + " = ")) {
                    content = content.substring(content.indexOf("=")+2,content.indexOf(","));
                    value = Integer.valueOf(content);
                    break;
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading item.");
            e.printStackTrace();
        }
        return value;
    }
}
