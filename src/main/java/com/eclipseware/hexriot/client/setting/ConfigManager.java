package com.eclipseware.hexriot.client.setting;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.CryptoUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/setting/ConfigManager.class */
@Environment(EnvType.CLIENT)
public class ConfigManager {
    private static final File DIR = new File(class_310.method_1551().field_1697, "config/hexriot");
    private static final File CONFIG_FILE = new File(DIR, "config.enc");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static boolean welcomeCompleted;
    private static int welcomeVersion;
    private static final int CURRENT_WELCOME_VERSION = 2;

    public static boolean hasCompletedWelcome() {
        return welcomeCompleted && welcomeVersion >= CURRENT_WELCOME_VERSION;
    }

    public static void markWelcomeCompleted() {
        welcomeCompleted = true;
        welcomeVersion = CURRENT_WELCOME_VERSION;
        save();
    }

    public static String exportSpecific(List<Module> modulesToInclude) {
        JsonObject json = new JsonObject();
        JsonArray modulesArray = new JsonArray();
        for (Module m : modulesToInclude) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("Name", m.getName());
            moduleJson.addProperty("Toggled", Boolean.valueOf(m.isToggled()));
            moduleJson.addProperty("Keybind", Integer.valueOf(m.getKeyBind()));
            JsonArray settingsArray = new JsonArray();
            if (HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(m) != null) {
                for (Setting s : HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(m)) {
                    JsonObject settingJson = new JsonObject();
                    settingJson.addProperty("Name", s.getName());
                    if (s.isCheck()) {
                        settingJson.addProperty("Value", Boolean.valueOf(s.getValBoolean()));
                    } else if (s.isSlider()) {
                        settingJson.addProperty("Value", Double.valueOf(s.getValDouble()));
                    } else if (s.isCombo()) {
                        settingJson.addProperty("Value", s.getValString());
                    }
                    settingsArray.add(settingJson);
                }
            }
            moduleJson.add("Settings", settingsArray);
            modulesArray.add(moduleJson);
        }
        json.add("Modules", modulesArray);
        try {
            return CryptoUtils.encrypt(GSON.toJson(json));
        } catch (Exception e) {
            System.err.println("[EclipseWare] Failed to export config: " + e.getMessage());
            return "";
        }
    }

    public static void importString(String encrypted) {
        try {
            String rawJson = CryptoUtils.decrypt(encrypted);
            if (rawJson == null) {
                return;
            }
            JsonObject json = JsonParser.parseString(rawJson).getAsJsonObject();
            if (json.has("Modules")) {
                JsonArray modulesArray = json.getAsJsonArray("Modules");
                for (JsonElement elem : modulesArray) {
                    JsonObject moduleJson = elem.getAsJsonObject();
                    String name = moduleJson.get("Name").getAsString();
                    Module m = HexRiotClient.INSTANCE.moduleManager.getModule(name);
                    if (m != null) {
                        if (moduleJson.has("Toggled")) {
                            boolean shouldBeToggled = moduleJson.get("Toggled").getAsBoolean();
                            if (shouldBeToggled && !m.isToggled()) {
                                m.toggle();
                            } else if (!shouldBeToggled && m.isToggled()) {
                                m.toggle();
                            }
                        }
                        if (moduleJson.has("Keybind")) {
                            m.setKeyBind(moduleJson.get("Keybind").getAsInt());
                        }
                        if (moduleJson.has("Settings")) {
                            JsonArray settingsArray = moduleJson.getAsJsonArray("Settings");
                            for (JsonElement sElem : settingsArray) {
                                JsonObject settingJson = sElem.getAsJsonObject();
                                Setting s = HexRiotClient.INSTANCE.settingsManager.getSettingByName(m, settingJson.get("Name").getAsString());
                                if (s != null) {
                                    if (s.isCheck()) {
                                        s.setValBoolean(settingJson.get("Value").getAsBoolean());
                                    } else if (s.isSlider()) {
                                        s.setValDouble(settingJson.get("Value").getAsDouble());
                                    } else if (s.isCombo()) {
                                        s.setValString(settingJson.get("Value").getAsString());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[EclipseWare] Failed to import config string: " + e.getMessage());
        }
    }

    public static void save() {
        if (!DIR.exists()) {
            DIR.mkdirs();
        }
        JsonObject json = new JsonObject();
        JsonArray modulesArray = new JsonArray();
        for (Module m : HexRiotClient.INSTANCE.moduleManager.modules) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("Name", m.getName());
            moduleJson.addProperty("Toggled", Boolean.valueOf(m.isToggled()));
            moduleJson.addProperty("Keybind", Integer.valueOf(m.getKeyBind()));
            JsonArray settingsArray = new JsonArray();
            if (HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(m) != null) {
                for (Setting s : HexRiotClient.INSTANCE.settingsManager.getSettingsByMod(m)) {
                    JsonObject settingJson = new JsonObject();
                    settingJson.addProperty("Name", s.getName());
                    if (s.isCheck()) {
                        settingJson.addProperty("Value", Boolean.valueOf(s.getValBoolean()));
                    } else if (s.isSlider()) {
                        settingJson.addProperty("Value", Double.valueOf(s.getValDouble()));
                    } else if (s.isCombo()) {
                        settingJson.addProperty("Value", s.getValString());
                    }
                    settingsArray.add(settingJson);
                }
            }
            moduleJson.add("Settings", settingsArray);
            modulesArray.add(moduleJson);
        }
        json.add("Modules", modulesArray);
        json.addProperty("WelcomeCompleted", Boolean.valueOf(welcomeCompleted));
        json.addProperty("WelcomeVersion", Integer.valueOf(welcomeVersion));
        try {
            String rawJson = GSON.toJson(json);
            String encrypted = CryptoUtils.encrypt(rawJson);
            if (encrypted != null) {
                FileWriter writer = new FileWriter(CONFIG_FILE);
                writer.write(encrypted);
                writer.close();
            }
        } catch (Exception e) {
            System.err.println("[EclipseWare] Failed to save config to disk: " + e.getMessage());
        }
    }

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try {
                String encrypted = new String(Files.readAllBytes(CONFIG_FILE.toPath()));
                String rawJson = CryptoUtils.decrypt(encrypted);
                if (rawJson == null) {
                    return;
                }
                JsonObject json = JsonParser.parseString(rawJson).getAsJsonObject();
                if (json.has("WelcomeCompleted")) {
                    welcomeCompleted = json.get("WelcomeCompleted").getAsBoolean();
                }
                welcomeVersion = json.has("WelcomeVersion") ? json.get("WelcomeVersion").getAsInt() : 0;
                if (json.has("Modules")) {
                    JsonArray modulesArray = json.getAsJsonArray("Modules");
                    for (JsonElement elem : modulesArray) {
                        JsonObject moduleJson = elem.getAsJsonObject();
                        String name = moduleJson.get("Name").getAsString();
                        Module m = HexRiotClient.INSTANCE.moduleManager.getModule(name);
                        if (m != null) {
                            if (moduleJson.has("Toggled")) {
                                boolean shouldBeToggled = moduleJson.get("Toggled").getAsBoolean();
                                if (shouldBeToggled && !m.isToggled()) {
                                    m.toggle();
                                } else if (!shouldBeToggled && m.isToggled()) {
                                    m.toggle();
                                }
                            }
                            if (moduleJson.has("Keybind")) {
                                m.setKeyBind(moduleJson.get("Keybind").getAsInt());
                            }
                            if (moduleJson.has("Settings")) {
                                JsonArray settingsArray = moduleJson.getAsJsonArray("Settings");
                                for (JsonElement sElem : settingsArray) {
                                    JsonObject settingJson = sElem.getAsJsonObject();
                                    Setting s = HexRiotClient.INSTANCE.settingsManager.getSettingByName(m, settingJson.get("Name").getAsString());
                                    if (s != null) {
                                        if (s.isCheck()) {
                                            s.setValBoolean(settingJson.get("Value").getAsBoolean());
                                        } else if (s.isSlider()) {
                                            s.setValDouble(settingJson.get("Value").getAsDouble());
                                        } else if (s.isCombo()) {
                                            s.setValString(settingJson.get("Value").getAsString());
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("[EclipseWare] Failed to load config from disk: " + e.getMessage());
            }
        }
    }
}
