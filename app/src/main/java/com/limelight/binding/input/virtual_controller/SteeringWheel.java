package com.limelight.binding.input.virtual_controller;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;

/** A multi-turn wheel mapped to the left stick steering axis. */
public class SteeringWheel extends VirtualControllerElement {
    private static final float MAX_ANGLE = 450f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float angle;
    private float lastTouchAngle;
    private boolean tracking;
    private ValueAnimator returnAnimation;

    public SteeringWheel(VirtualController controller, Context context) {
        super(controller, context, EID_LS);
        setContentDescription("Steering wheel");
    }

    private float touchAngle(MotionEvent event) {
        return (float) Math.toDegrees(Math.atan2(event.getY() - getHeight() / 2f,
                event.getX() - getWidth() / 2f));
    }

    private boolean inControlArea(MotionEvent event) {
        float dx = event.getX() - getWidth() / 2f;
        float dy = event.getY() - getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f;
        float distance = (float) Math.hypot(dx, dy);
        // A broad rim works well on phones; ignore the center to prevent angle jumps.
        return distance >= radius * .23f && distance <= radius * 1.2f;
    }

    private void cancelReturn() {
        if (returnAnimation != null) {
            returnAnimation.cancel();
            returnAnimation = null;
        }
    }

    private void setAngle(float value) {
        angle = Math.max(-MAX_ANGLE, Math.min(MAX_ANGLE, value));
        VirtualController.ControllerInputContext input = virtualController.getControllerInputContext();
        short axis = (short) Math.round(angle / MAX_ANGLE * 0x7FFE);
        input.leftStickX = axis;
        // The left stick's vertical axis is unused in wheel mode. Clear any
        // lingering value from a previous joystick layout (which can scroll menus).
        input.leftStickY = 0;
        virtualController.sendControllerInputContext();
        invalidate();
    }

    public void reset() {
        cancelReturn();
        tracking = false;
        setAngle(0);
    }

    private void returnToCenter() {
        cancelReturn();
        final float start = angle;
        if (start == 0f) return;
        returnAnimation = ValueAnimator.ofFloat(start, 0f);
        returnAnimation.setDuration(420);
        returnAnimation.addUpdateListener(animation -> setAngle((float) animation.getAnimatedValue()));
        returnAnimation.start();
    }

    @Override
    public boolean onElementTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!inControlArea(event)) return false;
                cancelReturn();
                tracking = true;
                lastTouchAngle = touchAngle(event);
                setPressed(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!inControlArea(event)) { tracking = false; return true; }
                float next = touchAngle(event);
                if (!tracking) { tracking = true; lastTouchAngle = next; return true; }
                float delta = next - lastTouchAngle;
                if (delta > 180f) delta -= 360f;
                if (delta < -180f) delta += 360f;
                lastTouchAngle = next;
                setAngle(angle + delta);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                setPressed(false);
                returnToCenter();
                return true;
            default:
                return true;
        }
    }

    @Override
    protected void onElementDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float r = Math.min(getWidth(), getHeight()) * .43f;
        float stroke = Math.max(5f, r * .14f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(stroke);
        paint.setColor(getDefaultColor());
        canvas.drawCircle(cx, cy, r - stroke / 2f, paint);
        paint.setColor(0xDD51B5F5);
        paint.setStrokeWidth(Math.max(3f, r * .04f));
        canvas.drawArc(cx-r,cy-r,cx+r,cy+r,225,90,false,paint);
        canvas.save();
        canvas.rotate(angle, cx, cy);
        paint.setColor(getDefaultColor());
        paint.setStrokeWidth(Math.max(6f, r * .11f));
        for (int i = 0; i < 3; i++) {
            double a = Math.toRadians(-90 + i * 120);
            canvas.drawLine(cx + (float)Math.cos(a)*r*.25f, cy + (float)Math.sin(a)*r*.25f,
                    cx + (float)Math.cos(a)*r*.82f, cy + (float)Math.sin(a)*r*.82f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, r * .26f, paint);
        paint.setColor(0xFF111820);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(r * .20f);
        canvas.drawText("W", cx, cy + r*.07f, paint);
        canvas.restore();
        paint.setColor(0xEEFFFFFF);
        paint.setTextSize(r * .13f);
        canvas.drawText("STEERING", cx, cy + r * .77f, paint);
    }
}
