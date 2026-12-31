/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.scheduled;

import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.android.messaging.R;
import com.android.messaging.ui.BugleActionBarActivity;

import java.util.List;

public class ScheduledActivity extends BugleActionBarActivity {

    private ListView mList;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle(R.string.expressive_scheduled);
        setContentView(R.layout.expressive_list_activity);
        findViewById(R.id.expressive_query).setVisibility(View.GONE);
        final TextView empty = findViewById(R.id.expressive_empty);
        empty.setText(R.string.expressive_scheduled_empty);
        mList = findViewById(R.id.expressive_results);
        mList.setEmptyView(empty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        final List<ScheduledMessages.Item> items = ScheduledMessages.all(this);
        mList.setAdapter(new ArrayAdapter<ScheduledMessages.Item>(this,
                R.layout.expressive_result_item, R.id.expressive_result_title, items) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                final View view = super.getView(position, convertView, parent);
                final ScheduledMessages.Item item = getItem(position);
                ((TextView) view.findViewById(R.id.expressive_result_title)).setText(item.text);
                ((TextView) view.findViewById(R.id.expressive_result_summary))
                        .setText(DateUtils.formatDateTime(getContext(), item.time,
                                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME));
                return view;
            }
        });
        mList.setOnItemClickListener((parent, view, position, id) ->
                new AlertDialog.Builder(this)
                        .setMessage(R.string.expressive_scheduled_delete)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                            ScheduledMessages.remove(this, items.get(position).id);
                            refresh();
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show());
    }
}
