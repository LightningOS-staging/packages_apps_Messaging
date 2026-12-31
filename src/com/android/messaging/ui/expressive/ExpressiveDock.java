/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.ui.expressive;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import com.android.messaging.R;
import com.android.messaging.ui.UIIntents;
import com.android.messaging.ui.conversationlist.ConversationListActivity;

public final class ExpressiveDock {

    public static final int CHATS = 0;
    public static final int ARCHIVED = 1;
    public static final int BLOCKED = 2;
    private static final int SETTINGS = 3;

    private static final int[] TABS = {
        R.id.expressive_tab_chats,
        R.id.expressive_tab_archive,
        R.id.expressive_tab_block,
        R.id.expressive_tab_settings,
    };

    public static void bind(Activity activity, View root, int current) {
        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            final TextView item = root.findViewById(TABS[i]);
            item.setSelected(i == current);
            item.setText(i == current ? (CharSequence) item.getTag() : null);
            item.setCompoundDrawablePadding(i == current ? item.getPaddingStart() / 2 : 0);
            item.setOnClickListener(view -> open(activity, current, tab));
        }
    }

    private static void open(Activity activity, int current, int tab) {
        if (tab == current) {
            return;
        }
        if (tab == CHATS) {
            activity.finish();
            return;
        }
        if (tab == ARCHIVED) {
            UIIntents.get().launchArchivedConversationsActivity(activity);
        } else if (tab == BLOCKED) {
            UIIntents.get().launchBlockedParticipantsActivity(activity);
        } else {
            UIIntents.get().launchSettingsActivity(activity);
        }
        if (tab != SETTINGS && !(activity instanceof ConversationListActivity)) {
            activity.finish();
        }
    }

    private ExpressiveDock() {}
}
