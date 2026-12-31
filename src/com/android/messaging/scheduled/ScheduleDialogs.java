/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.scheduled;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.text.format.DateFormat;

import java.util.Calendar;
import java.util.function.LongConsumer;

public final class ScheduleDialogs {

    public static void pickTime(Context context, LongConsumer callback) {
        final Calendar when = Calendar.getInstance();
        when.add(Calendar.HOUR_OF_DAY, 1);
        final DatePickerDialog dates = new DatePickerDialog(context, (view, year, month, day) -> {
            when.set(year, month, day);
            new TimePickerDialog(context, (timeView, hour, minute) -> {
                when.set(Calendar.HOUR_OF_DAY, hour);
                when.set(Calendar.MINUTE, minute);
                when.set(Calendar.SECOND, 0);
                callback.accept(when.getTimeInMillis());
            }, when.get(Calendar.HOUR_OF_DAY), when.get(Calendar.MINUTE),
                    DateFormat.is24HourFormat(context)).show();
        }, when.get(Calendar.YEAR), when.get(Calendar.MONTH), when.get(Calendar.DAY_OF_MONTH));
        dates.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dates.show();
    }

    private ScheduleDialogs() {}
}
