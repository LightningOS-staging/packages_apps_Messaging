/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.ui.photoviewer;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import com.android.messaging.R;
import com.android.ex.photo.PhotoViewActivity;
import com.android.ex.photo.PhotoViewController;

/**
 * Activity to display the conversation images in full-screen. Most of the customization is in
 * {@link BuglePhotoViewController}.
 */
public class BuglePhotoViewActivity extends PhotoViewActivity {
    private BuglePhotoViewController mBugleController;

    @Override
    protected void onCreate(final Bundle state) {
        super.onCreate(state);
        final View bar = getLayoutInflater().inflate(R.layout.expressive_photo_bar, null);
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = Math.round(48 * getResources().getDisplayMetrics().density);
        addContentView(bar, params);
        bar.setVisibility(View.GONE);
        mBugleController.setBar(bar);
    }

    @Override
    public PhotoViewController createController() {
        mBugleController = new BuglePhotoViewController(this);
        return mBugleController;
    }
}
