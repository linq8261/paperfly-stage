package cn.paperfly.workbench;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户给应用（含分身）起的显示名，按 {@code userId:component} 存。
 *
 * <p>系统里没有「分身显示名」这种字段：分身只是独立用户（ColorOS 上 995~999 全叫 MultiApp），
 * 启动器上看到的名字来自启动器自己的数据库 {@code launcher.db}，shell 身份读不到。
 * 所以这里自己存一份别名，只影响本机显示，不改应用本身。
 */
final class AppAliases {
    private static final String PREFS = "app_aliases";
    private static final String PREFIX = "name:";

    private final SharedPreferences prefs;
    private final Map<String, String> cache = new HashMap<>();

    AppAliases(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key.startsWith(PREFIX) && value instanceof String) cache.put(key.substring(PREFIX.length()), (String) value);
        }
    }

    static String key(int userId, String component) {
        return userId + ":" + component;
    }

    /** 别名优先，没有别名就返回 fallback。 */
    String resolve(int userId, String component, String fallback) {
        if (component == null) return fallback;
        String alias = cache.get(key(userId, component));
        return alias == null || alias.trim().isEmpty() ? fallback : alias;
    }

    /** 没有别名时返回空串，便于调用方决定要不要显示「恢复原名」。 */
    String alias(int userId, String component) {
        if (component == null) return "";
        String alias = cache.get(key(userId, component));
        return alias == null ? "" : alias;
    }

    void set(int userId, String component, String name) {
        if (component == null) return;
        String value = name == null ? "" : name.trim();
        if (value.isEmpty()) {
            clear(userId, component);
            return;
        }
        cache.put(key(userId, component), value);
        prefs.edit().putString(PREFIX + key(userId, component), value).apply();
    }

    void clear(int userId, String component) {
        if (component == null) return;
        cache.remove(key(userId, component));
        prefs.edit().remove(PREFIX + key(userId, component)).apply();
    }
}
