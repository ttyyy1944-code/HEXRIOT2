package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.clickgui.DetectionWarningScreen;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/DetectionAlert.class */
@Environment(EnvType.CLIENT)
public class DetectionAlert extends Module {
    private List<String> dbRules;
    private String lastServerIp;
    private boolean fetched;
    private List<Module> previouslyEnabled;

    public DetectionAlert() {
        super("DetectionDB", Category.Misc, "Warns you if you are using detected modules on a server.", true);
        this.dbRules = new ArrayList();
        this.lastServerIp = null;
        this.fetched = false;
        this.previouslyEnabled = new ArrayList();
        setToggled(true);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!isToggled() || mc.field_1724 == null) {
            return;
        }
        String currentServer = mc.method_1558() != null ? mc.method_1558().field_3761 : null;
        if (currentServer != null && !currentServer.equals(this.lastServerIp)) {
            this.lastServerIp = currentServer;
            this.previouslyEnabled.clear();
            if (!this.fetched) {
                fetchDatabaseAndCheck(currentServer);
            } else {
                checkCurrentServer(currentServer);
            }
        } else if (currentServer == null) {
            this.lastServerIp = null;
            this.previouslyEnabled.clear();
        }
        if (this.fetched && currentServer != null && mc.field_1755 == null) {
            List<Module> currentlyEnabled = new ArrayList<>();
            for (Module m : HexRiotClient.INSTANCE.moduleManager.modules) {
                if (m.isToggled()) {
                    currentlyEnabled.add(m);
                }
            }
            List<Module> newlyEnabled = new ArrayList<>(currentlyEnabled);
            newlyEnabled.removeAll(this.previouslyEnabled);
            List<Module> newlyFlagged = new ArrayList<>();
            for (Module m2 : newlyEnabled) {
                if (m2 != this && isModuleDetected(m2, currentServer)) {
                    newlyFlagged.add(m2);
                }
            }
            if (!newlyFlagged.isEmpty()) {
                mc.method_1507(new DetectionWarningScreen(newlyFlagged));
            }
            this.previouslyEnabled = currentlyEnabled;
        }
    }

    private void fetchDatabaseAndCheck(String ip) {
        CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL("https://gitlab.com/tejascerts/marlowww-client-detection-db/-/raw/main/db.txt");
                Scanner s = new Scanner(url.openStream());
                List<String> rules = new ArrayList<>();
                while (s.hasNextLine()) {
                    String line = s.nextLine().trim();
                    if (!line.isEmpty()) {
                        rules.add(line);
                    }
                }
                s.close();
                return rules;
            } catch (Exception e) {
                return null;
            }
        }).thenAccept(rules -> {
            mc.execute(() -> {
                if (rules == null) {
                    if (mc.field_1724 != null) {
                        mc.field_1724.method_7353(class_2561.method_43470("§cYour client is disconnected from the database and does not have the latest detections or bypasses from the database!"), false);
                    }
                } else {
                    this.dbRules = rules;
                    this.fetched = true;
                    checkCurrentServer(ip);
                }
            });
        });
    }

    private void checkCurrentServer(String ip) {
        if (ip == null || this.dbRules.isEmpty() || mc.field_1724 == null) {
            return;
        }
        List<Module> flagged = new ArrayList<>();
        for (Module m : HexRiotClient.INSTANCE.moduleManager.modules) {
            if (m.isToggled() && m != this && isModuleDetected(m, ip)) {
                flagged.add(m);
            }
        }
        if (!flagged.isEmpty()) {
            mc.method_1507(new DetectionWarningScreen(flagged));
        }
    }

    public boolean isModuleDetected(Module m, String ip) {
        boolean matchesServer;
        if (ip == null || this.dbRules.isEmpty()) {
            return false;
        }
        String normalizedIp = ip.toLowerCase();
        for (String rule : this.dbRules) {
            if (rule.contains(":")) {
                String[] parts = rule.split(":");
                if (parts.length < 2) {
                    continue;
                } else {
                    String moduleName = parts[0].trim().toLowerCase();
                    String serverGlob = parts[1].trim().toLowerCase();
                    if (serverGlob.startsWith("*")) {
                        matchesServer = normalizedIp.endsWith(serverGlob.substring(1)) || normalizedIp.equals(serverGlob.substring(1));
                    } else {
                        matchesServer = normalizedIp.equals(serverGlob);
                    }
                    if (matchesServer && (moduleName.equals("*") || moduleName.equals(m.getName().toLowerCase()))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
