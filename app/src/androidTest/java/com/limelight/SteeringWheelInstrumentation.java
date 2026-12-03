package com.limelight;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import com.limelight.binding.input.virtual_controller.SteeringWheel;
import com.limelight.binding.input.virtual_controller.VirtualController;
import com.limelight.binding.input.virtual_controller.VirtualControllerConfigurationLoader;
import com.limelight.nvstream.input.ControllerPacket;

import java.io.File;
import java.io.FileOutputStream;

/** Verifies axis output and centering with real Android touch events. */
public class SteeringWheelInstrumentation extends Instrumentation {
    @Override public void onCreate(Bundle args) { super.onCreate(args); start(); }

    private void touch(SteeringWheel wheel, int action, float x, float y) {
        runOnMainSync(() -> {
            long now = SystemClock.uptimeMillis();
            MotionEvent event = MotionEvent.obtain(now, now, action, x, y, 0);
            wheel.onTouchEvent(event);
            event.recycle();
        });
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context context = getTargetContext();
            VirtualControllerConfigurationLoader.setWheelEnabled(context, true);
            VirtualController controller = new VirtualController(null, new FrameLayout(context), context);
            runOnMainSync(controller::refreshLayout);
            boolean hasWheel = false, hasRightStick = false, hasLeftTrigger = false, hasRightTrigger = false;
            for (com.limelight.binding.input.virtual_controller.VirtualControllerElement element : controller.getElements()) {
                if (element.getElementId() == 12) hasWheel = element instanceof SteeringWheel;
                if (element.getElementId() == 13) hasRightStick = !(element instanceof SteeringWheel);
                if (element.getElementId() == 2) hasLeftTrigger = true;
                if (element.getElementId() == 3) hasRightTrigger = true;
            }
            if (!hasWheel || !hasRightStick || !hasLeftTrigger || !hasRightTrigger)
                throw new AssertionError("wheel layout displaced camera stick or pedals");
            controller.getControllerInputContext().leftStickY = -12000;
            controller.getControllerInputContext().inputMap = (short) ControllerPacket.UP_FLAG;
            runOnMainSync(controller::refreshLayout);
            if (controller.getControllerInputContext().leftStickY != 0 ||
                    controller.getControllerInputContext().inputMap != 0)
                throw new AssertionError("stale up input survived layout change");
            SteeringWheel wheel = new SteeringWheel(controller, context);
            runOnMainSync(() -> wheel.layout(0, 0, 300, 300));
            controller.getControllerInputContext().leftStickY = -12000;
            touch(wheel, MotionEvent.ACTION_DOWN, 150, 30);
            touch(wheel, MotionEvent.ACTION_MOVE, 270, 150);
            short first = controller.getControllerInputContext().leftStickX;
            if (first < 5000 || first > 8000) throw new AssertionError("quarter turn: " + first);
            if (controller.getControllerInputContext().leftStickY != 0) throw new AssertionError("wheel retained vertical axis");
            touch(wheel, MotionEvent.ACTION_MOVE, 150, 270);
            if (controller.getControllerInputContext().leftStickX < first * 1.8f) throw new AssertionError("continuous turn");
            touch(wheel, MotionEvent.ACTION_UP, 150, 270);
            SystemClock.sleep(520);
            if (controller.getControllerInputContext().leftStickX != 0) throw new AssertionError("spring return");
            if (controller.getControllerInputContext().rightStickX != 0) throw new AssertionError("camera axis changed");
            touch(wheel, MotionEvent.ACTION_DOWN, 150, 30);
            touch(wheel, MotionEvent.ACTION_MOVE, 270, 150);
            wheel.reset();
            if (controller.getControllerInputContext().leftStickX != 0) throw new AssertionError("reset");
            controller.getControllerInputContext().rightStickY = 12345;
            controller.getControllerInputContext().leftTrigger = (byte) 100;
            runOnMainSync(controller::releaseAllInputs);
            if (controller.getControllerInputContext().rightStickY != 0 ||
                    controller.getControllerInputContext().leftTrigger != 0)
                throw new AssertionError("release all inputs");
            Bitmap bitmap = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888);
            runOnMainSync(() -> {
                Canvas canvas = new Canvas(bitmap);
                canvas.drawColor(0xFF17202B);
                canvas.translate(30, 30);
                wheel.layout(0, 0, 360, 360);
                wheel.draw(canvas);
            });
            File previewFile = new File(context.getExternalFilesDir(null), "wheel-preview.png");
            try (FileOutputStream out = new FileOutputStream(previewFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            result.putString("stream", "PASS: left-axis steering, camera stick and triggers preserved, continuous turn, spring return, stale UP/vertical-axis cleared, all inputs released\n");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable error) {
            result.putString("stream", "FAIL: " + android.util.Log.getStackTraceString(error) + "\n");
            finish(Activity.RESULT_CANCELED, result);
        }
    }
}
