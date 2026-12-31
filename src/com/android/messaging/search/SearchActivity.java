/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.search;

import android.text.TextUtils;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import com.android.messaging.R;
import com.android.messaging.datamodel.DataModel;
import com.android.messaging.datamodel.DatabaseHelper;
import com.android.messaging.datamodel.DatabaseHelper.ConversationColumns;
import com.android.messaging.datamodel.DatabaseHelper.MessageColumns;
import com.android.messaging.datamodel.DatabaseHelper.PartColumns;
import com.android.messaging.datamodel.data.MessageData;
import com.android.messaging.ui.BugleActionBarActivity;
import com.android.messaging.ui.UIIntents;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends BugleActionBarActivity {

    private static final String SELECT = "SELECT p." + PartColumns.CONVERSATION_ID
            + ", c." + ConversationColumns.NAME
            + ", p." + PartColumns.TEXT
            + ", m." + MessageColumns.RECEIVED_TIMESTAMP
            + " FROM " + DatabaseHelper.PARTS_TABLE + " p"
            + " JOIN " + DatabaseHelper.MESSAGES_TABLE + " m"
            + " ON p." + PartColumns.MESSAGE_ID + "=m." + MessageColumns._ID
            + " JOIN " + DatabaseHelper.CONVERSATIONS_TABLE + " c"
            + " ON p." + PartColumns.CONVERSATION_ID + "=c." + ConversationColumns._ID
            + " WHERE m." + MessageColumns.STATUS + "!="
            + MessageData.BUGLE_STATUS_OUTGOING_DRAFT + " AND ";
    private static final String ORDER =
            " ORDER BY m." + MessageColumns.RECEIVED_TIMESTAMP + " DESC LIMIT 200";
    private static final String MATCH_TEXT = "p." + PartColumns.TEXT + " LIKE ? ESCAPE '!'";
    private static final String[] FILTERS = {
        MATCH_TEXT,
        "p." + PartColumns.CONTENT_TYPE + " LIKE 'image/%' AND c." + ConversationColumns.NAME
                + " LIKE ? ESCAPE '!'",
        MATCH_TEXT + " AND (p." + PartColumns.TEXT + " LIKE '%http://%' OR p."
                + PartColumns.TEXT + " LIKE '%https://%' OR p." + PartColumns.TEXT
                + " LIKE '%www.%')"
    };
    private static final int[] CHIPS =
            {R.id.expressive_chip_all, R.id.expressive_chip_pictures, R.id.expressive_chip_links};

    private int mFilter;

    private static final class Result {
        final String conversationId;
        final String name;
        final String text;
        final long time;

        Result(String conversationId, String name, String text, long time) {
            this.conversationId = conversationId;
            this.name = name;
            this.text = text;
            this.time = time;
        }
    }

    private ListView mList;
    private EditText mQuery;
    private AsyncTask<Void, Void, List<Result>> mTask;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle(R.string.expressive_search_messages);
        setContentView(R.layout.expressive_list_activity);
        mList = findViewById(R.id.expressive_results);
        final TextView empty = findViewById(R.id.expressive_empty);
        empty.setText(R.string.expressive_search_empty);
        empty.setVisibility(View.GONE);
        mList.setOnItemClickListener((parent, view, position, id) -> {
            final Result result = (Result) parent.getItemAtPosition(position);
            UIIntents.get().launchConversationActivity(this, result.conversationId, null);
        });
        mQuery = findViewById(R.id.expressive_query);
        mQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                search(s.toString().trim());
            }
        });
        findViewById(R.id.expressive_chips).setVisibility(View.VISIBLE);
        for (int i = 0; i < CHIPS.length; i++) {
            final int filter = i;
            findViewById(CHIPS[i]).setOnClickListener(view -> select(filter));
        }
        select(0);
        mQuery.requestFocus();
    }

    private void select(int filter) {
        mFilter = filter;
        for (int i = 0; i < CHIPS.length; i++) {
            findViewById(CHIPS[i]).setSelected(i == filter);
        }
        search(mQuery.getText().toString().trim());
    }

    private void search(String text) {
        if (mTask != null) {
            mTask.cancel(false);
        }
        if (text.isEmpty() && mFilter == 0) {
            mList.setAdapter(null);
            findViewById(R.id.expressive_empty).setVisibility(View.GONE);
            return;
        }
        final String pattern = "%"
                + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        final String query = SELECT + FILTERS[mFilter] + ORDER;
        mTask = new AsyncTask<Void, Void, List<Result>>() {
            @Override
            protected List<Result> doInBackground(Void... unused) {
                final List<Result> results = new ArrayList<>();
                try (Cursor cursor = DataModel.get().getDatabase()
                        .rawQuery(query, new String[] {pattern})) {
                    while (cursor.moveToNext() && !isCancelled()) {
                        results.add(new Result(cursor.getString(0), cursor.getString(1),
                                cursor.getString(2), cursor.getLong(3)));
                    }
                }
                return results;
            }

            @Override
            protected void onPostExecute(List<Result> results) {
                show(results);
            }
        };
        mTask.execute();
    }

    private void show(List<Result> results) {
        findViewById(R.id.expressive_empty)
                .setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
        mList.setAdapter(new ArrayAdapter<Result>(this, R.layout.expressive_result_item,
                R.id.expressive_result_title, results) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                final View view = super.getView(position, convertView, parent);
                final Result result = getItem(position);
                ((TextView) view.findViewById(R.id.expressive_result_title)).setText(result.name
                        + " \u00b7 " + DateUtils.getRelativeTimeSpanString(result.time));
                ((TextView) view.findViewById(R.id.expressive_result_summary))
                        .setText(TextUtils.isEmpty(result.text)
                                ? getContext().getString(R.string.expressive_picture)
                                : result.text);
                return view;
            }
        });
    }
}
