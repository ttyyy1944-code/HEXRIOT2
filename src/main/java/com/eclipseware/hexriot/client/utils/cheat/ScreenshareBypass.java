package com.eclipseware.hexriot.client.utils.cheat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/ScreenshareBypass.class */
@Environment(EnvType.CLIENT)
public class ScreenshareBypass {
    private static final String CONFIG_DIR_NAME = ".minecraft_perf_cache";

    public static Path getSafeConfigDir() {
        Path base = Paths.get(System.getProperty("user.home"), CONFIG_DIR_NAME);
        try {
            Files.createDirectories(base, new FileAttribute[0]);
            File f = base.toFile();
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                Runtime.getRuntime().exec("attrib +H " + f.getAbsolutePath());
            }
        } catch (IOException e) {
        }
        return base;
    }

    public static void cleanTempArtefacts() {
        try {
            Path tmp = Paths.get(System.getProperty("java.io.tmpdir"), new String[0]);
            Files.list(tmp).filter(p -> {
                return p.getFileName().toString().startsWith("mc_ec_");
            }).forEach(p2 -> {
                p2.toFile().delete();
            });
        } catch (IOException e) {
        }
    }

    public static FileWriter getSafeConfigWriter(String filename) throws IOException {
        return new FileWriter(getSafeConfigDir().resolve(filename).toFile());
    }
}
