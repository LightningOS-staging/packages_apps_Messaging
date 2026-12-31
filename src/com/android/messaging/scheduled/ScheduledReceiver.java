/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.scheduled;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.android.messaging.datamodel.action.InsertNewMessageAction;
import com.android.messaging.datamodel.data.MessageData;
import com.android.messaging.util.PhoneUtils;

public class ScheduledReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final ScheduledMessages.Item item = ScheduledMessages.get(context,
                intent.getStringExtra(ScheduledMessages.EXTRA_ID));
        if (item == null || !PhoneUtils.getDefault().isDefaultSmsApp()) {
            return;
        }
        ScheduledMessages.remove(context, item.id);
        InsertNewMessageAction.insertNewMessage(item.mms
                ? MessageData.createDraftMmsMessage(item.conversationId, item.selfId, item.text,
                        null)
                : MessageData.createDraftSmsMessage(item.conversationId, item.selfId, item.text));
    }
}
