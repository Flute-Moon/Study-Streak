package com.studystreak.app.ui.stats;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.studystreak.app.R;
import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.databinding.FragmentStatsBinding;
import com.studystreak.app.ui.ViewModelFactory;

import java.util.ArrayList;
import java.util.List;

public class StatsFragment extends Fragment {

    private FragmentStatsBinding b;
    private StatsViewModel vm;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentStatsBinding.inflate(inflater, parent, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ViewModelFactory factory = new ViewModelFactory((StudyStreakApp) requireActivity().getApplication());
        vm = new ViewModelProvider(this, factory).get(StatsViewModel.class);

        styleCharts();

        // Counters
        vm.getTotal().observe (getViewLifecycleOwner(), c -> b.totalCount.setText(String.valueOf(c == null ? 0 : c)));
        vm.getEasy().observe  (getViewLifecycleOwner(), c -> b.easyCount.setText(String.valueOf(c == null ? 0 : c)));
        vm.getMedium().observe(getViewLifecycleOwner(), c -> b.mediumCount.setText(String.valueOf(c == null ? 0 : c)));
        vm.getHard().observe  (getViewLifecycleOwner(), c -> b.hardCount.setText(String.valueOf(c == null ? 0 : c)));

        vm.getStreak().observe(getViewLifecycleOwner(), s -> {
            if (s == null) return;
            b.currentStreakValue.setText(String.valueOf(s.currentStreak));
            b.longestStreakValue.setText(String.valueOf(s.longestStreak));
        });

        vm.getTopicBreakdown().observe(getViewLifecycleOwner(), data -> {
            if (data == null || data.isEmpty()) {
                b.topicChart.setNoDataText(getString(R.string.no_data_yet));
                b.topicChart.setNoDataTextColor(
                    ContextCompat.getColor(requireContext(), R.color.text_secondary));
                b.topicChart.invalidate();
                return;
            }
            List<PieEntry> entries = new ArrayList<>();
            for (com.studystreak.app.data.db.TopicCount tc : data) {
                entries.add(new PieEntry(tc.count, tc.topic));
            }
            PieDataSet ds = new PieDataSet(entries, "");
            ds.setColors(buildAuroraPalette());
            ds.setValueTextColor(Color.WHITE);
            ds.setValueTextSize(12f);
            ds.setSliceSpace(3f);
            ds.setSelectionShift(6f);
            b.topicChart.setData(new PieData(ds));
            b.topicChart.animateY(750, Easing.EaseInOutCubic);
            b.topicChart.invalidate();
        });

        vm.getDailyActivity().observe(getViewLifecycleOwner(), data -> {
            if (data == null || data.isEmpty()) {
                b.activityChart.setNoDataText(getString(R.string.no_data_yet));
                b.activityChart.setNoDataTextColor(
                    ContextCompat.getColor(requireContext(), R.color.text_secondary));
                b.activityChart.invalidate();
                return;
            }
            List<BarEntry> entries = new ArrayList<>();
            for (int i = 0; i < data.size(); i++) {
                entries.add(new BarEntry(i, data.get(i).count));
            }
            BarDataSet ds = new BarDataSet(entries, "Attempts / day");
            // Vertical gradient: brand indigo at top → soft lilac at bottom
            ds.setGradientColor(
                ContextCompat.getColor(requireContext(), R.color.aurora_d),
                ContextCompat.getColor(requireContext(), R.color.primary)
            );
            ds.setValueTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            ds.setValueTextSize(10f);
            ds.setHighlightEnabled(false);
            BarData bd = new BarData(ds);
            bd.setBarWidth(0.7f);
            b.activityChart.setData(bd);
            b.activityChart.animateY(700, Easing.EaseOutCubic);
            b.activityChart.invalidate();
        });
    }

    /**
     * Aurora-leaning palette for the topic pie. Pulls colours straight
     * from the same tokens the rest of the UI uses, so the chart sits
     * visually inside the glass aesthetic instead of feeling bolted-on.
     */
    private List<Integer> buildAuroraPalette() {
        List<Integer> c = new ArrayList<>();
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_a));   // indigo
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_g));   // rose
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_c));   // mint
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_h));   // soft blue
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_d));   // lilac
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_f));   // butter
        c.add(ContextCompat.getColor(requireContext(), R.color.aurora_b));   // peach
        c.add(ContextCompat.getColor(requireContext(), R.color.primary));    // brand
        return c;
    }

    private void styleCharts() {
        // ---- Pie ----
        b.topicChart.setUsePercentValues(false);
        b.topicChart.getDescription().setEnabled(false);
        b.topicChart.setHoleColor(Color.TRANSPARENT);
        b.topicChart.setHoleRadius(58f);
        b.topicChart.setTransparentCircleRadius(62f);
        b.topicChart.setEntryLabelColor(
            ContextCompat.getColor(requireContext(), R.color.text_primary));
        b.topicChart.setEntryLabelTextSize(11f);
        b.topicChart.setRotationEnabled(true);
        b.topicChart.setHighlightPerTapEnabled(true);
        b.topicChart.setExtraOffsets(8f, 8f, 8f, 8f);

        Legend pieLegend = b.topicChart.getLegend();
        pieLegend.setEnabled(false);

        // ---- Bar ----
        b.activityChart.getDescription().setEnabled(false);
        b.activityChart.setDrawGridBackground(false);
        b.activityChart.setFitBars(true);
        b.activityChart.setExtraOffsets(0f, 4f, 0f, 4f);
        b.activityChart.setScaleEnabled(false);
        b.activityChart.setDoubleTapToZoomEnabled(false);

        XAxis x = b.activityChart.getXAxis();
        x.setDrawGridLines(false);
        x.setDrawAxisLine(false);
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        x.setTextSize(10f);

        b.activityChart.getAxisRight().setEnabled(false);

        YAxis yL = b.activityChart.getAxisLeft();
        yL.setDrawGridLines(true);
        yL.setDrawAxisLine(false);
        yL.setGridColor(ContextCompat.getColor(requireContext(), R.color.glass_stroke_subtle));
        yL.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        yL.setTextSize(10f);
        yL.setAxisMinimum(0f);
        yL.setGranularity(1f);

        Legend barLegend = b.activityChart.getLegend();
        barLegend.setEnabled(false);
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
