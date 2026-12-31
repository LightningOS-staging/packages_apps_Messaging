/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.ui.expressive;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;

import com.android.messaging.R;

public final class ExpressiveMaterial implements Application.ActivityLifecycleCallbacks {

  public static final int SOLID = 0;
  public static final int FROSTED = 1;
  public static final int LIQUID = 2;

  public static int get(Context context) {
    int type;
    try {
      type = Settings.System.getInt(context.getContentResolver(), "lightning_ui_material", SOLID);
    } catch (RuntimeException e) {
      return SOLID;
    }
    return type == FROSTED || type == LIQUID ? type : SOLID;
  }

  public static void apply(Context context) {
    int type = get(context);
    context.getTheme().applyStyle(type == FROSTED ? R.style.ExpressiveMaterialFrosted
        : type == LIQUID ? R.style.ExpressiveMaterialLiquid
        : R.style.ExpressiveMaterialSolid, true);
  }

  public static int color(Context context, int attr) {
    TypedValue value = new TypedValue();
    context.getTheme().resolveAttribute(attr, value, true);
    return value.data;
  }

  @Override
  public void onActivityPreCreated(Activity activity, Bundle state) {
    apply(activity);
  }

  @Override
  public void onActivityCreated(Activity activity, Bundle state) {}

  @Override
  public void onActivityStarted(Activity activity) {}

  @Override
  public void onActivityResumed(Activity activity) {}

  @Override
  public void onActivityPaused(Activity activity) {}

  @Override
  public void onActivityStopped(Activity activity) {}

  @Override
  public void onActivitySaveInstanceState(Activity activity, Bundle state) {}

  @Override
  public void onActivityDestroyed(Activity activity) {}
}
