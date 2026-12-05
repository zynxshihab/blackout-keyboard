package com.blackout.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class BanglaEngine {

    private static final String PREFS_NAME = "blackout_bangla_dict";
    private static final String KEY_WORDS_JSON = "custom_words_json";

    private final SharedPreferences prefs;
    private final Map<String, String> customDictionary = new LinkedHashMap<>();

    public BanglaEngine(Context context) {
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadCustomWords();
    }

    private void loadCustomWords() {
        customDictionary.clear();
        String raw = prefs.getString(KEY_WORDS_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                customDictionary.put(key.toLowerCase(), obj.optString(key, ""));
            }
        } catch (JSONException ignored) {
        }
    }

    private void saveCustomWords() {
        JSONObject obj = new JSONObject();
        for (Map.Entry<String, String> entry : customDictionary.entrySet()) {
            try {
                obj.put(entry.getKey(), entry.getValue());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_WORDS_JSON, obj.toString()).apply();
    }

    public void addCustomWord(String banglishOrKey, String banglaWord) {
        if (banglishOrKey == null || banglaWord == null) return;
        String k = banglishOrKey.trim().toLowerCase();
        String v = banglaWord.trim();
        if (!k.isEmpty() && !v.isEmpty()) {
            customDictionary.put(k, v);
            saveCustomWords();
        }
    }

    public int getCustomWordCount() {
        return customDictionary.size();
    }

    public String lookupOrConvert(String input) {
        if (input == null) return "";
        String trimmed = input.trim();
        String dictMatch = customDictionary.get(trimmed.toLowerCase());
        if (dictMatch != null && !dictMatch.isEmpty()) {
            return dictMatch;
        }
        return convertBanglishPhonetic(trimmed);
    }

    public String convertBanglishPhonetic(String text) {
        if (text == null || text.isEmpty()) return "";
        String s = text.toLowerCase();

        // Multi-character clusters first
        s = s.replace("kh", "খ")
             .replace("gh", "ঘ")
             .replace("ch", "চ")
             .replace("jh", "ঝ")
             .replace("th", "থ")
             .replace("dh", "ধ")
             .replace("ph", "ফ")
             .replace("bh", "ভ")
             .replace("sh", "শ")
             .replace("ng", "ং");

        // Single letters & vowels
        s = s.replace("a", "আ")
             .replace("i", "ই")
             .replace("u", "উ")
             .replace("e", "এ")
             .replace("o", "ও")
             .replace("k", "ক")
             .replace("g", "গ")
             .replace("c", "ক")
             .replace("j", "জ")
             .replace("t", "ত")
             .replace("d", "দ")
             .replace("n", "ন")
             .replace("p", "প")
             .replace("f", "ফ")
             .replace("b", "ব")
             .replace("m", "ম")
             .replace("y", "য")
             .replace("r", "র")
             .replace("l", "ল")
             .replace("s", "স")
             .replace("h", "হ");

        return s;
    }
}
