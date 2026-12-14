// SPDX-License-Identifier: GPL-3.0-or-later
package dev.exyos.panel;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
final class BootAnimation {
    static final float INTRO = 1.2f, WIDTH = 232, TOP = -116, BOTTOM = 116;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mark = new Path();
    BootAnimation() {
        mark.moveTo(-70,-65); mark.lineTo(12,-65); mark.lineTo(-18,-35); mark.lineTo(-40,-35);
        mark.lineTo(-40,-15); mark.lineTo(0,-15); mark.lineTo(-30,15); mark.lineTo(-40,15);
        mark.lineTo(-40,35); mark.lineTo(12,35); mark.lineTo(-18,65); mark.lineTo(-70,65); mark.close();
        mark.moveTo(22,-65); mark.lineTo(54,-65); mark.lineTo(85,-25); mark.lineTo(54,15); mark.lineTo(22,15); mark.lineTo(53,-25); mark.close();
        mark.moveTo(22,25); mark.lineTo(54,25); mark.lineTo(85,65); mark.lineTo(53,65); mark.close();
    }
    void draw(Canvas c, float cx, float cy, float unit, float t) {
        c.save(); c.translate(cx,cy); c.scale(unit,unit);
        paint.setColor(0xFF60A5FA); paint.setAlpha(Math.round(255 * Math.max(0,Math.min(1,t/0.6f))));
        c.drawPath(mark,paint); c.restore();
    }
}
