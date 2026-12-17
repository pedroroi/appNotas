package com.notas.app.presentation.editor.richtext;

import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;

import com.notas.app.presentation.editor.richtext.spans.BoldSpan;
import com.notas.app.presentation.editor.richtext.spans.ItalicSpan;
import com.notas.app.presentation.editor.richtext.spans.SizeSpan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.TreeMap;
import java.util.List;
import java.util.Map;

/**
 * Salva o texto rico como JSON:
 * <pre>{"v":1,"text":"Olá","spans":[{"type":"bold","start":0,"end":3}]}</pre>
 * Trechos vizinhos com a mesma formatação são unidos e a saída é ordenada, então o mesmo
 * conteúdo gera sempre o mesmo JSON (evita "alterações" falsas que mudariam a data da nota).
 */
public final class JsonRichTextSerializer implements RichTextSerializer {

    private static final int VERSION = 1;
    private static final String KEY_VERSION = "v";
    private static final String KEY_TEXT = "text";
    private static final String KEY_SPANS = "spans";
    private static final String KEY_TYPE = "type";
    private static final String KEY_VALUE = "value";
    private static final String KEY_START = "start";
    private static final String KEY_END = "end";

    private static final String TYPE_BOLD = "bold";
    private static final String TYPE_ITALIC = "italic";
    private static final String TYPE_SIZE = "size";

    @Override
    public String serialize(Spanned text) {
        if (text == null) {
            return "";
        }
        Map<String, List<int[]>> rangesByKey = new TreeMap<>();
        for (BoldSpan span : text.getSpans(0, text.length(), BoldSpan.class)) {
            add(rangesByKey, TYPE_BOLD, text, span);
        }
        for (ItalicSpan span : text.getSpans(0, text.length(), ItalicSpan.class)) {
            add(rangesByKey, TYPE_ITALIC, text, span);
        }
        for (SizeSpan span : text.getSpans(0, text.length(), SizeSpan.class)) {
            add(rangesByKey, TYPE_SIZE + ":" + span.getTextSize().name(), text, span);
        }

        try {
            JSONArray spans = new JSONArray();
            for (Map.Entry<String, List<int[]>> entry : rangesByKey.entrySet()) {
                String[] parts = entry.getKey().split(":", 2);
                for (int[] range : merge(entry.getValue())) {
                    JSONObject json = new JSONObject();
                    json.put(KEY_TYPE, parts[0]);
                    if (parts.length > 1) {
                        json.put(KEY_VALUE, parts[1]);
                    }
                    json.put(KEY_START, range[0]);
                    json.put(KEY_END, range[1]);
                    spans.put(json);
                }
            }
            JSONObject root = new JSONObject();
            root.put(KEY_VERSION, VERSION);
            root.put(KEY_TEXT, text.toString());
            root.put(KEY_SPANS, spans);
            return root.toString();
        } catch (JSONException e) {
            // Nunca perde o texto: no pior caso, salva sem formatação.
            return text.toString();
        }
    }

    @Override
    public Spannable deserialize(String data) {
        if (data == null || data.isEmpty()) {
            return new SpannableStringBuilder();
        }
        if (!data.startsWith("{")) {
            return new SpannableStringBuilder(data);
        }
        try {
            JSONObject root = new JSONObject(data);
            SpannableStringBuilder builder = new SpannableStringBuilder(root.optString(KEY_TEXT, ""));
            JSONArray spans = root.optJSONArray(KEY_SPANS);
            if (spans != null) {
                for (int i = 0; i < spans.length(); i++) {
                    JSONObject json = spans.optJSONObject(i);
                    if (json != null) {
                        applySpan(builder, json);
                    }
                }
            }
            return builder;
        } catch (JSONException e) {
            return new SpannableStringBuilder(data);
        }
    }

    private void applySpan(SpannableStringBuilder builder, JSONObject json) {
        int length = builder.length();
        int start = Math.max(0, Math.min(json.optInt(KEY_START, 0), length));
        int end = Math.max(0, Math.min(json.optInt(KEY_END, 0), length));
        if (start >= end) {
            return;
        }
        Object span = createSpan(json.optString(KEY_TYPE), json.optString(KEY_VALUE));
        if (span != null) {
            builder.setSpan(span, start, end, SpanRichTextFormatter.SPAN_FLAGS);
        }
    }

    private Object createSpan(String type, String value) {
        switch (type) {
            case TYPE_BOLD:
                return new BoldSpan();
            case TYPE_ITALIC:
                return new ItalicSpan();
            case TYPE_SIZE:
                TextSize size = TextSize.fromName(value);
                return size == TextSize.BODY ? null : new SizeSpan(size);
            default:
                return null;
        }
    }

    private static void add(Map<String, List<int[]>> map, String key, Spanned text, Object span) {
        int start = text.getSpanStart(span);
        int end = text.getSpanEnd(span);
        if (start < end) {
            List<int[]> list = map.get(key);
            if (list == null) {
                list = new ArrayList<>();
                map.put(key, list);
            }
            list.add(new int[]{start, end});
        }
    }

    private static List<int[]> merge(List<int[]> ranges) {
        ranges.sort((a, b) -> Integer.compare(a[0], b[0]));
        List<int[]> merged = new ArrayList<>();
        for (int[] range : ranges) {
            if (!merged.isEmpty() && range[0] <= merged.get(merged.size() - 1)[1]) {
                int[] last = merged.get(merged.size() - 1);
                last[1] = Math.max(last[1], range[1]);
            } else {
                merged.add(new int[]{range[0], range[1]});
            }
        }
        return merged;
    }
}
