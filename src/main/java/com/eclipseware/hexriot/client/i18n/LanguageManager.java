package com.eclipseware.hexriot.client.i18n;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class LanguageManager {
    private static final String[] LANGUAGES = {"es_es", "en_us", "ru_ru", "ja_jp", "ko_kr", "zh_cn", "zh_tw"};
    private static final String[] LANGUAGE_NAMES = {
        "Español", "English", "Русский", "日本語", "한국어", "简体中文", "繁體中文"
    };
    private static final Map<String, String[]> TEXT = new LinkedHashMap<>();
    private static final File FILE = new File(class_310.method_1551().field_1697, "config/hexriot/language.properties");
    private static String current = "es_es";
    private static boolean dontAskAgain;
    private static boolean shownThisSession;

    static {
        put("welcome", "Bienvenido a HEXRIOT2", "Welcome to HEXRIOT2", "Добро пожаловать в HEXRIOT2", "HEXRIOT2へようこそ", "HEXRIOT2에 오신 것을 환영합니다", "欢迎来到 HEXRIOT2", "歡迎來到 HEXRIOT2");
        put("choose_language", "Selecciona tu idioma", "Choose your language", "Выберите язык", "言語を選択", "언어를 선택하세요", "选择语言", "選擇語言");
        put("continue", "CONTINUAR", "CONTINUE", "ПРОДОЛЖИТЬ", "続ける", "계속", "继续", "繼續");
        put("dont_ask", "No volver a preguntar", "Don't ask again", "Больше не спрашивать", "次回から表示しない", "다시 묻지 않기", "不再询问", "不再詢問");
        put("language_saved", "Idioma guardado", "Language saved", "Язык сохранён", "言語を保存しました", "언어가 저장되었습니다", "语言已保存", "語言已儲存");
        put("category.combat", "Combate", "Combat", "Бой", "戦闘", "전투", "战斗", "戰鬥");
        put("category.crystal", "Cristal", "Crystal", "Кристаллы", "クリスタル", "크리스탈", "水晶", "水晶");
        put("category.movement", "Movimiento", "Movement", "Движение", "移動", "이동", "移动", "移動");
        put("category.render", "Visual", "Render", "Графика", "描画", "렌더링", "渲染", "渲染");
        put("category.misc", "Varios", "Misc", "Разное", "その他", "기타", "杂项", "雜項");
        put("category.world", "Mundo", "World", "Мир", "ワールド", "월드", "世界", "世界");
        put("category.blatant", "Agresivo", "Blatant", "Откровенный", "強力", "강력", "强力", "強力");
        put("category.configs", "Configuraciones", "Configs", "Конфигурации", "設定", "설정", "配置", "設定");
        put("category.client", "Cliente", "Client", "Клиент", "クライアント", "클라이언트", "客户端", "用戶端");
    }

    private LanguageManager() {}

    private static void put(String key, String... values) {
        TEXT.put(key, values);
    }

    public static void load() {
        if (!FILE.exists()) return;
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(FILE)) {
            properties.load(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
            String saved = properties.getProperty("language", "es_es");
            for (String language : LANGUAGES) if (language.equals(saved)) current = saved;
            dontAskAgain = Boolean.parseBoolean(properties.getProperty("dontAskAgain", "false"));
        } catch (Exception exception) {
            System.err.println("[HEXRIOT2] Could not load language settings: " + exception.getMessage());
        }
    }

    public static void saveSelection(String language, boolean skipWelcome) {
        for (String supported : LANGUAGES) {
            if (supported.equals(language)) current = supported;
        }
        dontAskAgain = skipWelcome;
        if (!FILE.getParentFile().exists()) FILE.getParentFile().mkdirs();
        Properties properties = new Properties();
        properties.setProperty("language", current);
        properties.setProperty("dontAskAgain", Boolean.toString(dontAskAgain));
        try (FileOutputStream output = new FileOutputStream(FILE)) {
            properties.store(new java.io.OutputStreamWriter(output, StandardCharsets.UTF_8), "HEXRIOT2 language");
        } catch (Exception exception) {
            System.err.println("[HEXRIOT2] Could not save language settings: " + exception.getMessage());
        }
    }

    public static boolean shouldPromptThisSession() {
        if (dontAskAgain || shownThisSession) return false;
        shownThisSession = true;
        return true;
    }

    public static void previewLanguage(String language) {
        for (String supported : LANGUAGES) {
            if (supported.equals(language)) current = supported;
        }
    }

    public static void applyMinecraftLanguage() {
        class_310 client = class_310.method_1551();
        String code = current;
        client.field_1690.field_1883 = code;
        client.method_1526().method_4667(code);
        client.field_1690.method_1640();
        client.method_1521();
    }

    public static String getLanguage() { return current; }
    public static String[] getLanguages() { return LANGUAGES.clone(); }
    public static String getLanguageName(int index) { return LANGUAGE_NAMES[index]; }

    public static String tr(String key) {
        String[] values = TEXT.get(key);
        if (values == null) return key;
        for (int i = 0; i < LANGUAGES.length; i++) {
            if (LANGUAGES[i].equals(current)) return values[i];
        }
        return values[0];
    }

    public static String category(String name) {
        return tr("category." + name.toLowerCase(java.util.Locale.ROOT));
    }
}
