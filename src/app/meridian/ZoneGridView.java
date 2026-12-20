package app.meridian;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** A 24-column grid: one row per city, coloured by whether that hour is work time. */
public class ZoneGridView extends View {

    private final Paint cell = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<Zones.Slot> slots = new ArrayList<>();
    private List<String> names = new ArrayList<>();

    public ZoneGridView(Context context) {
        super(context);
        label.setColor(0xFF6B6F76);
        tick.setColor(0xFF8A8F96);
    }

    public void setData(List<Zones.Slot> slots, List<String> names) {
        this.slots = slots;
        this.names = names;
        invalidate();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        if (slots.isEmpty() || names.isEmpty()) {
            label.setTextSize(dp(13));
            label.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Add a city to see the hours", width / 2f, height / 2f, label);
            return;
        }

        float labelWidth = dp(78);
        float topPad = dp(18);
        float bottomPad = dp(8);
        float gridWidth = width - labelWidth;
        float cellWidth = gridWidth / 24f;
        float rowHeight = Math.min(dp(46), (height - topPad - bottomPad) / Math.max(1, names.size()));

        label.setTextSize(dp(10));
        tick.setTextSize(dp(9));
        tick.setTextAlign(Paint.Align.CENTER);

        for (int hour = 0; hour < 24; hour += 3) {
            float x = labelWidth + cellWidth * hour + cellWidth / 2f;
            canvas.drawText(Zones.hourLabel(hour), x, dp(12), tick);
        }

        for (int row = 0; row < names.size() && row < slots.get(0).hours.length; row++) {
            float top = topPad + row * rowHeight;
            label.setTextAlign(Paint.Align.LEFT);
            label.setTextSize(dp(11));
            canvas.drawText(names.get(row), 0, top + rowHeight / 2f + dp(4), label);

            for (int hour = 0; hour < 24; hour++) {
                int local = slots.get(hour).hours[row];
                cell.setColor(colourFor(local));
                float left = labelWidth + hour * cellWidth;
                canvas.drawRect(left + dp(0.5f), top + dp(1), left + cellWidth - dp(0.5f),
                        top + rowHeight - dp(1), cell);
            }
        }

    }

    static int colourFor(int localHour) {
        if (localHour >= Zones.WORK_START && localHour < Zones.WORK_END) return 0xFF1F6F5C;
        if ((localHour >= 7 && localHour < Zones.WORK_START) || (localHour >= Zones.WORK_END && localHour < 22)) {
            return 0xFFC9A227;
        }
        return 0xFF39424C;
    }
}
