package com.eclipseware.hexriot.client.utils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_310;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/FriendManager.class */
@Environment(EnvType.CLIENT)
public class FriendManager {
    private static final File FILE = new File(class_310.method_1551().field_1697, "config/hexriot/friends.txt");
    private static final Set<String> friends = new HashSet();

    public static boolean isFriend(class_1657 player) {
        return friends.contains(player.method_7334().name());
    }

    public static boolean isFriend(String name) {
        return friends.contains(name);
    }

    public static void toggleFriend(String name) {
        if (friends.contains(name)) {
            friends.remove(name);
        } else {
            friends.add(name);
        }
        save();
    }

    public static Set<String> getFriends() {
        return new HashSet(friends);
    }

    public static void load() {
        if (FILE.exists()) {
            try {
                for (String line : Files.readAllLines(FILE.toPath())) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) {
                        friends.add(trimmed);
                    }
                }
            } catch (Exception e) {
            }
        }
    }

    public static void save() {
        try {
            FILE.getParentFile().mkdirs();
            Files.write(FILE.toPath(), String.join("\n", friends).getBytes(), new OpenOption[0]);
        } catch (Exception e) {
        }
    }
}
