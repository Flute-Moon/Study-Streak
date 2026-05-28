package com.studystreak.app.util;

import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

/**
 * Tiny helper that applies a "press to shrink, release to spring back"
 * scale animation to any tappable card. Mirrors the iOS Liquid Glass tap
 * feel using {@link SpringAnimation}. Cheap to wire up:
 *
 * <pre>
 *   ViewAnimations.attachSpringPress(myCard);
 * </pre>
 */
public final class ViewAnimations {

    private static final float PRESSED_SCALE = 0.96f;

    private ViewAnimations() {}

    /**
     * Attach press-and-spring scale animation to the given view. The view's
     * own click listener is unaffected — we just intercept touch events for
     * visual feedback.
     */
    public static void attachSpringPress(View v) {
        SpringAnimation springX = buildSpring(v, SpringAnimation.SCALE_X);
        SpringAnimation springY = buildSpring(v, SpringAnimation.SCALE_Y);

        v.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    springX.cancel(); springY.cancel();
                    view.setScaleX(PRESSED_SCALE);
                    view.setScaleY(PRESSED_SCALE);
                    // Subtle iOS-like tap tick — only fires if the user has
                    // haptic feedback enabled in system settings.
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    springX.start();
                    springY.start();
                    break;
                default: break;
            }
            return false; // let the click listener still fire
        });
    }

    private static SpringAnimation buildSpring(View v, androidx.dynamicanimation.animation.FloatPropertyCompat<View> prop) {
        SpringAnimation s = new SpringAnimation(v, prop, 1.0f);
        SpringForce force = new SpringForce(1.0f);
        force.setStiffness(SpringForce.STIFFNESS_MEDIUM);
        force.setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
        s.setSpring(force);
        return s;
    }

    /**
     * Stagger-fades a list of children into view. Used to animate a column
     * of cards on first display.
     */
    public static void staggerFadeIn(ViewGroup parent, long startDelayMs, long stepMs) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(24f);
            child.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(startDelayMs + i * stepMs)
                .setDuration(320)
                .start();
        }
    }
}
