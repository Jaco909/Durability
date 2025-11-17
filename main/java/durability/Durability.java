package durability;

import com.sun.jna.platform.FileUtils;
import durability.forms.RepairContainer;
import durability.forms.RepairContainerForm;
import durability.items.FakeAnyLog;
import durability.items.RepairKitItem;
import durability.objects.RepairStation;
import durability.objects.RepairStationObjectEntity;
import durability.scripts.DurabilityListGenerator;
import durability.scripts.Settings;
import necesse.engine.GlobalData;
import necesse.engine.modLoader.LoadedMod;
import necesse.engine.modLoader.ModSettings;
import necesse.engine.modLoader.annotations.ModEntry;
import necesse.engine.network.PacketReader;
import necesse.engine.registries.*;
import necesse.engine.sound.gameSound.GameSound;
import necesse.gfx.gameTexture.GameSprite;
import necesse.gfx.gameTexture.GameTexture;
import necesse.inventory.item.Item;
import necesse.inventory.recipe.Ingredient;
import necesse.inventory.recipe.Recipe;
import necesse.inventory.recipe.Recipes;

import java.io.*;
import java.util.Arrays;
import java.util.Iterator;

import static necesse.engine.registries.ContainerRegistry.registerOEContainer;

@ModEntry
public class Durability {

    //Define settings file
    public static Settings settings;
    public static int REPAIR_CONTAINER;
    public static GameSprite bar_100;
    public static GameSprite bar_90;
    public static GameSprite bar_80;
    public static GameSprite bar_70;
    public static GameSprite bar_60;
    public static GameSprite bar_50;
    public static GameSprite bar_40;
    public static GameSprite bar_30;
    public static GameSprite bar_20;
    public static GameSprite bar_10;

    public static GameSound breakSound;

    public void preInit(){
        //generate lists on first run
        //if the mod version has changed, the lists will be regenerated
        File verFile = new File(GlobalData.appDataPath() + "cfg\\mods\\durability\\version.cfg");
        DurabilityListGenerator.getModSavesPath();
        if (!verFile.exists()) {
            try {
                FileWriter generateData = new FileWriter(verFile);
                generateData.write(LoadedMod.getRunningMod().version);
                generateData.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            DurabilityListGenerator.getMaterialFile();
            DurabilityListGenerator.getRecipeFile();
            DurabilityListGenerator.getChanceFile();
            DurabilityListGenerator.getItemFile();
        } else {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(verFile));
                String content = (String) reader.lines().iterator().next();
                reader.close();
                if (!LoadedMod.getRunningMod().version.equalsIgnoreCase(content)) {
                    System.out.println("Updated durability version detected. Regenerating durability files.");
                    File dir = new File(GlobalData.appDataPath() + "cfg/mods/durability/");
                    Iterator files = Arrays.stream(dir.listFiles()).iterator();
                    while (files.hasNext()) {
                        File oldFile = (File)files.next();
                        if (oldFile.getName().contains("previous_") && !oldFile.getName().contains(LoadedMod.getRunningMod().version)) {
                            //oldFile.delete();
                        } else {
                            File newFile = new File(GlobalData.appDataPath() + "cfg/mods/durability/previous_" + content + "_" + oldFile.getName());
                            oldFile.renameTo(newFile);
                        }
                    }
                    try {
                        FileWriter generateData = new FileWriter(verFile);
                        generateData.write(LoadedMod.getRunningMod().version);
                        generateData.close();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    DurabilityListGenerator.getMaterialFile();
                    DurabilityListGenerator.getRecipeFile();
                    DurabilityListGenerator.getChanceFile();
                    DurabilityListGenerator.getItemFile();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
    }

    public void init() {
        System.out.println("Durability Loaded!");

        ItemRegistry.registerItem("repairKit", new RepairKitItem(), 10f, true);
        ItemRegistry.registerItem("fakeAnyLog", new FakeAnyLog(), 10f, false);
        RecipeTechRegistry.registerTech("REPAIRSTATION", "RepairStation");
        ObjectRegistry.registerObject("RepairStation", new RepairStation(), 10f, true);
        REPAIR_CONTAINER = registerOEContainer((client, uniqueSeed, oe, content) -> new RepairContainerForm(client, new RepairContainer(client.getClient(), uniqueSeed, (RepairStationObjectEntity)oe, new PacketReader(content))), (client, uniqueSeed, oe, content, serverObject) -> new RepairContainer(client, uniqueSeed, (RepairStationObjectEntity)oe, new PacketReader(content)));
    }
    public void initResources() {
        breakSound = GameSound.fromFile("break");

        try {
            bar_100 = new GameSprite(GameTexture.fromFileRaw("misc/bar_100"));
            bar_90 = new GameSprite(GameTexture.fromFileRaw("misc/bar_90"));
            bar_80 = new GameSprite(GameTexture.fromFileRaw("misc/bar_80"));
            bar_70 = new GameSprite(GameTexture.fromFileRaw("misc/bar_70"));
            bar_60 = new GameSprite(GameTexture.fromFileRaw("misc/bar_60"));
            bar_50 = new GameSprite(GameTexture.fromFileRaw("misc/bar_50"));
            bar_40 = new GameSprite(GameTexture.fromFileRaw("misc/bar_40"));
            bar_30 = new GameSprite(GameTexture.fromFileRaw("misc/bar_30"));
            bar_20 = new GameSprite(GameTexture.fromFileRaw("misc/bar_20"));
            bar_10 = new GameSprite(GameTexture.fromFileRaw("misc/bar_10"));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void postInit() {

        /*/////////////////////////////////////////
        //Hi modders.
        //You can use the functions below to append custom data into the list file.
        //I've marked where you can input your own itemStringIDs.
        //Just rip this out and put it in your mod's postInit if you want to avoid dependency issues.
        //The initial list file is generated for the first time in this mod's preInit.
        //
        //material_list = durability # for given material
        //recipe_list = what item in a recipe should be used as the material item. You can also set a specific itemStringID to use.
        //chance_list = if a tool should have a % chance to not consume durability
        //item_list = if a tool should use a custom durability
        //
        //Items use the FIRST item in their crafting recipe for their durability calculations by default.
        //This can be overwritten with recipe_list
        //
        /////////////////////////////////////////*/
        //hi I'm writing this the day before upload
        //the file system is fully finalized
        //I haven't had time to update this patch system properly
        //if you want to actually use it just bother me in the modding channel
        //I haven't balance tested this yet and I'm tired
/*
        //patch material file
        File listFile = new File(GlobalData.appDataPath() + "cfg/mods/durability/material_list.cfg");
        if (listFile.exists()) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(listFile));
                Object[] array = reader.lines().toArray().clone();
                reader.close();
                Iterator<Object> lines = Arrays.stream(array).iterator();
                List<String> items = new ArrayList<String>();
                FileWriter generateData = new FileWriter(listFile);
                while (lines.hasNext()) {
                    String content = (String)lines.next();

                    //Add your item here to override the base list file
                    if (content.contains("myItemStringID = ")) {
                        generateData.append("myItemStringID = 999,\n");
                        items.add("myItemStringID = 999,\n");
                    } else if (content.contains("myItemStringID2 = ")) {
                        generateData.append("myItemStringID2 = 9999,\n");
                        items.add("myItemStringID2 = 9999,\n");
                    } else {
                        generateData.append(content + "\n");
                        items.add(content + "\n");
                    }
                }

                //If your item isn't already defined in the base list file, add it here
                if (items.stream().noneMatch((a) -> a.contains("myItemStringID3 = "))) {
                    generateData.append("myItemStringID3 = 100,\n");
                }
                if (items.stream().noneMatch((a) -> a.contains("myItemStringID4 = "))) {
                    generateData.append("myItemStringID4 = 999,\n");
                }

                generateData.close();
            } catch (IOException e) {
                System.out.println("Error append.");
                e.printStackTrace();
            }
        }

        //patch recipe file
        File respFile = new File(GlobalData.appDataPath() + "cfg/mods/durability/recipe_list.cfg");
        if (respFile.exists()) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(respFile));
                Object[] array = reader.lines().toArray().clone();
                reader.close();
                Iterator<Object> lines = Arrays.stream(array).iterator();
                List<String> items = new ArrayList<String>();
                FileWriter generateData = new FileWriter(respFile);
                while (lines.hasNext()) {
                    String content = (String)lines.next();

                    //Add your item here to override the base list file
                    if (content.contains("myItemStringID = ")) {
                        generateData.append("myItemStringID = 1,\n");
                        items.add("myItemStringID = 1,\n");
                    } else if (content.contains("myItemStringID2 = ")) {
                        generateData.append("myItemStringID2 = 2,\n");
                        items.add("myItemStringID2 = 2,\n");
                    } else {
                        generateData.append(content + "\n");
                        items.add(content + "\n");
                    }
                }

                //If your item isn't already defined in the base list file, add it here
                if (items.stream().noneMatch((a) -> a.contains("myItemStringID3 = "))) {
                    generateData.append("myItemStringID3 = 1,\n");
                }
                if (items.stream().noneMatch((a) -> a.contains("myItemStringID4 = "))) {
                    generateData.append("myItemStringID4 = 2,\n");
                }

                generateData.close();
            } catch (IOException e) {
                System.out.println("Error append.");
                e.printStackTrace();
            }
        }
*/

        Recipes.registerModRecipe(new Recipe(
                "repairKit",
                1,
                RecipeTechRegistry.WORKSTATION,
                new Ingredient[]{
                        new Ingredient("leather", 1),
                        new Ingredient("wool", 1),
                        new Ingredient("glass", 1),
                        new Ingredient("copperbar", 1),
                        new Ingredient("ironbar", 1),
                        new Ingredient("goldbar", 1),
                        new Ingredient("anylog", 10),
                        new Ingredient("anystone", 10)
                }
        ));
        Recipes.registerModRecipe(new Recipe(
                "RepairStation",
                1,
                RecipeTechRegistry.WORKSTATION,
                new Ingredient[]{
                        new Ingredient("leather", 5),
                        new Ingredient("copperbar", 5),
                        new Ingredient("ironbar", 10),
                        new Ingredient("anylog", 20)
                }
        ));
    }

    public ModSettings initSettings() {
        settings = new Settings();
        return settings;
    }
}
