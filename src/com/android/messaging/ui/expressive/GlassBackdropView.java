/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.messaging.ui.expressive;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import com.android.messaging.R;

public class GlassBackdropView extends View {

  private static final long CYCLE_DURATION_MS = 40_000L;

  private static final float[][] LAYOUT = {
    {0.08f, 0.11f, 0.92f, 1f},
    {0.92f, 0.36f, 0.77f, -1f},
    {0.20f, 0.70f, 0.62f, 1f},
  };

  private final Drawable[] blobs = new Drawable[3];
  private final float driftPx;

  private ValueAnimator animator;
  private float progress;

  public GlassBackdropView(Context context) {
    this(context, null);
  }

  public GlassBackdropView(Context context, AttributeSet attrs) {
    super(context, attrs);
    int[] colors = {
      R.color.expressive_blob_primary,
      R.color.expressive_blob_secondary,
      R.color.expressive_blob_tertiary
    };
    int[] shapes = {
      R.drawable.expressive_shape_cookie,
      R.drawable.expressive_shape_clover,
      R.drawable.expressive_shape_sunny
    };
    int material = ExpressiveMaterial.get(context);
    for (int i = 0; i < blobs.length; i++) {
      Drawable blob = context.getDrawable(shapes[i]).mutate();
      blob.setTint(context.getColor(colors[i]));
      blobs[i] = blob;
    }
    driftPx = getResources().getDisplayMetrics().density * 24;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      float blur = getResources().getDimension(R.dimen.expressive_backdrop_blur_radius);
      if (material == ExpressiveMaterial.LIQUID) {
        blur /= 4;
      }
      setRenderEffect(RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.DECAL));
    }
    if (material == ExpressiveMaterial.SOLID) {
      setVisibility(GONE);
    }
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    setForceDarkAllowed(false);
  }

  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);
    int width = getWidth();
    int height = getHeight();
    if (width == 0 || height == 0) {
      return;
    }
    double angle = progress * Math.PI * 2;
    for (int i = 0; i < blobs.length; i++) {
      float[] spec = LAYOUT[i];
      int half = (int) (spec[2] * width / 2);
      float drift = (float) Math.sin(angle + i) * driftPx;
      canvas.save();
      canvas.translate(spec[0] * width + drift, spec[1] * height - drift);
      canvas.rotate(progress * 360f * spec[3] + i * 40f);
      blobs[i].setBounds(-half, -half, half, half);
      blobs[i].draw(canvas);
      canvas.restore();
    }
  }

  @Override
  public void onVisibilityAggregated(boolean isVisible) {
    super.onVisibilityAggregated(isVisible);
    if (isVisible) {
      startAnimation();
    } else {
      stopAnimation();
    }
  }

  @Override
  protected void onDetachedFromWindow() {
    stopAnimation();
    super.onDetachedFromWindow();
  }

  private void startAnimation() {
    if (animator != null) {
      return;
    }
    animator = ValueAnimator.ofFloat(0f, 1f);
    animator.setDuration(CYCLE_DURATION_MS);
    animator.setRepeatCount(ValueAnimator.INFINITE);
    animator.setInterpolator(new LinearInterpolator());
    animator.addUpdateListener(
        animation -> {
          progress = (float) animation.getAnimatedValue();
          invalidate();
        });
    animator.start();
  }

  private void stopAnimation() {
    if (animator != null) {
      animator.cancel();
      animator = null;
    }
  }
}
