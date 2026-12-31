/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.ui.expressive;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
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

    private static final int[][] ICONS = {
        {R.drawable.expressive_ic_chat_outline, R.drawable.ic_message},
        {R.drawable.ic_archive_small_dark, R.drawable.ic_archive_small_dark},
        {R.drawable.expressive_ic_block, R.drawable.expressive_ic_block},
        {R.drawable.expressive_ic_settings, R.drawable.expressive_ic_settings},
    };

    private static int sShown;

    public static void bind(Activity activity, View root, int current) {
        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            final TextView item = root.findViewById(TABS[i]);
            item.setSelected(i == current);
            item.setText(i == current ? (CharSequence) item.getTag() : null);
            item.setCompoundDrawablePadding(i == current ? item.getPaddingStart() / 2 : 0);
            item.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    ICONS[i][i == current ? 1 : 0], 0, 0, 0);
            SlidingPill.squashOnPress(item,
                    () -> ((View) item.getParent()).getBackground().invalidateSelf());
            item.setOnClickListener(view -> {
                if (tab == current) {
                    SlidingPill.pop(item);
                }
                open(activity, current, tab);
            });
        }
        final View dock = root.findViewById(R.id.expressive_dock);
        final SlidingPill pill = new SlidingPill(dock.getBackground(),
                dock.getContext().getDrawable(R.drawable.expressive_dock_item));
        dock.setBackground(pill);
        dock.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (dock.hasWindowFocus()) {
                slide(dock, pill, current);
            } else {
                pill.snapTo(dock.findViewById(TABS[sShown]));
            }
        });
        dock.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> {
            if (focused) {
                slide(dock, pill, current);
            }
        });
    }

    private static void slide(View dock, SlidingPill pill, int current) {
        final View item = dock.findViewById(TABS[current]);
        if (item.getWidth() == 0) {
            return;
        }
        if (sShown != current) {
            pill.snapTo(dock.findViewById(TABS[sShown]));
            final ViewGroup parent = (ViewGroup) dock.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                if (parent.getChildAt(i) != dock) {
                    SlidingPill.slideIn(parent.getChildAt(i), current > sShown);
                }
            }
            SlidingPill.pop((TextView) item);
            sShown = current;
        }
        pill.slideTo(item);
    }

    private static void open(Activity activity, int current, int tab) {
        if (tab == current) {
            return;
        }
        if (tab == CHATS) {
            activity.finish();
            activity.overridePendingTransition(0, 0);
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
        if (tab != SETTINGS) {
            activity.overridePendingTransition(0, 0);
        }
    }

    private ExpressiveDock() {}
}
