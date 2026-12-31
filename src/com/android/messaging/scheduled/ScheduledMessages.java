/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.scheduled;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ScheduledMessages {

    static final String EXTRA_ID = "id";

    private static final String PREFS = "scheduled_messages";

    public static final class Item {
        public final String id;
        public final String conversationId;
        public final String selfId;
        public final String text;
        public final boolean mms;
        public final long time;

        Item(String id, String conversationId, String selfId, String text, boolean mms,
                long time) {
            this.id = id;
            this.conversationId = conversationId;
            this.selfId = selfId;
            this.text = text;
            this.mms = mms;
            this.time = time;
        }
    }

    public static void add(Context context, String conversationId, String selfId, String text,
            boolean mms, long time) {
        final Item item = new Item(UUID.randomUUID().toString(), conversationId, selfId, text,
                mms, time);
        try {
            prefs(context).edit().putString(item.id, new JSONObject()
                    .put("conversation", conversationId)
                    .put("self", selfId)
                    .put("text", text)
                    .put("mms", mms)
                    .put("time", time)
                    .toString()).commit();
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        arm(context, item);
    }

    public static List<Item> all(Context context) {
        final List<Item> items = new ArrayList<>();
        for (Map.Entry<String, ?> entry : prefs(context).getAll().entrySet()) {
            final Item item = parse(entry.getKey(), (String) entry.getValue());
            if (item != null) {
                items.add(item);
            }
        }
        items.sort(Comparator.comparingLong(item -> item.time));
        return items;
    }

    static Item get(Context context, String id) {
        final String value = id == null ? null : prefs(context).getString(id, null);
        return value == null ? null : parse(id, value);
    }

    public static void remove(Context context, String id) {
        prefs(context).edit().remove(id).commit();
        alarms(context).cancel(intent(context, id));
    }

    public static void rearm(Context context) {
        for (Item item : all(context)) {
            arm(context, item);
        }
    }

    private static Item parse(String id, String value) {
        try {
            final JSONObject json = new JSONObject(value);
            return new Item(id, json.getString("conversation"), json.getString("self"),
                    json.getString("text"), json.getBoolean("mms"), json.getLong("time"));
        } catch (JSONException e) {
            return null;
        }
    }

    private static void arm(Context context, Item item) {
        alarms(context).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.time,
                intent(context, item.id));
    }

    private static PendingIntent intent(Context context, String id) {
        final Intent intent = new Intent(context, ScheduledReceiver.class)
                .setIdentifier(id)
                .putExtra(EXTRA_ID, id);
        return PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static AlarmManager alarms(Context context) {
        return context.getSystemService(AlarmManager.class);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private ScheduledMessages() {}
}
