package app.meridian;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Meridian — pick cities, see which hour works for everyone.
 *
 * All the arithmetic is local: the phone's own time-zone database, no network,
 * no permissions, nothing stored.
 */
public class MainActivity extends Activity {

    private final List<Zones.City> selected = new ArrayList<>();
    private final List<Zones.City> presets = Zones.presets();

    private ZoneGridView gridView;
    private LinearLayout cityList;
    private TextView summaryView;
    private Spinner citySpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        selected.add(presets.get(0));  // Cairo
        selected.add(presets.get(1));  // London
        selected.add(presets.get(9));  // New York
        setContentView(buildUi());
        rebuild();
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFBFAF7);
        root.setPadding(dp(16), dp(18), dp(16), dp(14));

        TextView title = new TextView(this);
        title.setText("Meridian");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF16202A);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Pick the cities in the call. Green is 9am-5pm, amber is early or late, dark is the middle of the night.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF6B6F76);
        root.addView(subtitle);

        LinearLayout addRow = new LinearLayout(this);
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        addRow.setPadding(0, dp(12), 0, 0);

        citySpinner = new Spinner(this);
        List<String> names = new ArrayList<>();
        for (Zones.City city : presets) names.add(city.name);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        citySpinner.setAdapter(adapter);
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        spinnerParams.rightMargin = dp(8);
        addRow.addView(citySpinner, spinnerParams);

        Button add = new Button(this);
        add.setText("Add city");
        add.setAllCaps(false);
        add.setTextSize(13);
        compact(add);
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { addSelectedCity(); }
        });
        addRow.addView(add);
        root.addView(addRow);

        cityList = new LinearLayout(this);
        cityList.setOrientation(LinearLayout.VERTICAL);
        cityList.setPadding(0, dp(8), 0, 0);
        root.addView(cityList);

        gridView = new ZoneGridView(this);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        gridParams.topMargin = dp(10);
        root.addView(gridView, gridParams);

        summaryView = new TextView(this);
        summaryView.setTextSize(13);
        summaryView.setTextColor(0xFF16202A);
        summaryView.setPadding(0, dp(10), 0, 0);
        root.addView(summaryView);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFFBFAF7);
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void compact(Button button) {
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setPadding(dp(14), dp(6), dp(14), dp(6));
    }

    private void addSelectedCity() {
        int index = citySpinner.getSelectedItemPosition();
        if (index < 0 || index >= presets.size()) return;
        Zones.City city = presets.get(index);
        for (Zones.City existing : selected) {
            if (existing.zoneId.equals(city.zoneId)) {
                summaryView.setText(city.name + " is already in the list.");
                return;
            }
        }
        if (selected.size() >= 6) {
            summaryView.setText("Six cities is plenty for one grid. Remove one first.");
            return;
        }
        selected.add(city);
        rebuild();
    }

    private void removeCity(int index) {
        if (index < 0 || index >= selected.size()) return;
        selected.remove(index);
        rebuild();
    }

    /** Package-private so the Robolectric test can render real states. */
    void setCities(List<Zones.City> cities) {
        selected.clear();
        selected.addAll(cities);
        rebuild();
    }

    private void rebuild() {
        cityList.removeAllViews();
        for (int i = 0; i < selected.size(); i++) {
            final int index = i;
            Zones.City city = selected.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(2), 0, dp(2));

            TextView name = new TextView(this);
            long now = System.currentTimeMillis();
            int hour = Zones.localHour(city.zoneId, now);
            int minute = Zones.localMinute(city.zoneId, now);
            name.setText(city.name + "  \u00b7  " + Zones.clockLabel(hour, minute));
            name.setTextSize(13);
            name.setTextColor(0xFF16202A);
            row.addView(name, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Button remove = new Button(this);
            remove.setText("Remove");
            remove.setAllCaps(false);
            remove.setTextSize(11);
            compact(remove);
            remove.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { removeCity(index); }
            });
            row.addView(remove);
            cityList.addView(row);
        }

        List<String> names = new ArrayList<>();
        for (Zones.City city : selected) names.add(city.name);
        if (selected.isEmpty()) {
            gridView.setData(new ArrayList<Zones.Slot>(), names);
            summaryView.setText("Add at least one city.");
            return;
        }

        long dayStart = Zones.dayStart(selected.get(0).zoneId, System.currentTimeMillis());
        List<Zones.Slot> slots = Zones.grid(selected, dayStart);
        gridView.setData(slots, names);
        summaryView.setText(summary(slots));
    }

    private String summary(List<Zones.Slot> slots) {
        String reference = selected.get(0).name;
        List<int[]> full = Zones.fullOverlaps(slots);
        if (!full.isEmpty()) {
            StringBuilder builder = new StringBuilder("Everyone is at work ");
            for (int i = 0; i < full.size() && i < 3; i++) {
                if (i > 0) builder.append(", ");
                builder.append(Zones.rangeLabel(full.get(i)));
            }
            return builder.append(" (").append(reference).append(" time).").toString();
        }
        List<int[]> best = Zones.bestPartial(slots);
        int most = 0;
        for (Zones.Slot slot : slots) most = Math.max(most, slot.awake);
        StringBuilder builder = new StringBuilder("No hour suits everyone. Closest: ");
        for (int i = 0; i < best.size() && i < 3; i++) {
            if (i > 0) builder.append(", ");
            builder.append(Zones.rangeLabel(best.get(i)));
        }
        return builder.append(" with ").append(most).append(" of ").append(selected.size())
                .append(" awake (").append(reference).append(" time).").toString();
    }
}
