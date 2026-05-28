package com.studystreak.app.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.studystreak.app.R;
import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.databinding.FragmentSettingsBinding;
import com.studystreak.app.ui.ViewModelFactory;

/**
 * Settings fragment — daily-goal slider + morning / evening reminder toggles.
 */
public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding b;
    private SettingsViewModel vm;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentSettingsBinding.inflate(inflater, parent, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        StudyStreakApp app = (StudyStreakApp) requireActivity().getApplication();
        ViewModelFactory factory = new ViewModelFactory(app);
        vm = new ViewModelProvider(this, factory).get(SettingsViewModel.class);

        b.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        wireGoal();
        wireReminders();
    }

    // ============== Daily goal ==============

    private void wireGoal() {
        vm.getDailyGoal().observe(getViewLifecycleOwner(), goal -> {
            if (goal == null) goal = 0;
            boolean enabled = goal > 0;
            b.goalSwitch.setOnCheckedChangeListener(null);
            b.goalSwitch.setChecked(enabled);
            b.goalSwitch.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) {
                    int v = (int) b.goalSlider.getValue();
                    vm.setDailyGoal(v <= 0 ? 3 : v);
                } else {
                    vm.setDailyGoal(0);
                }
            });

            b.goalSlider.setValue(Math.max(1, goal));
            if (enabled) {
                b.goalRow.setAlpha(1f);
                b.goalSlider.setEnabled(true);
                b.goalValueLabel.setText(getString(R.string.daily_goal_value, goal));
            } else {
                b.goalRow.setAlpha(0.5f);
                b.goalSlider.setEnabled(false);
                b.goalValueLabel.setText(R.string.daily_goal_disabled);
            }
        });

        b.goalSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (!fromUser) return;
            int n = (int) value;
            vm.setDailyGoal(n);
        });
    }

    // ============== Reminders ==============

    private void wireReminders() {
        vm.getMorningEnabled().observe(getViewLifecycleOwner(), v -> {
            b.morningSwitch.setOnCheckedChangeListener(null);
            b.morningSwitch.setChecked(Boolean.TRUE.equals(v));
            b.morningSwitch.setOnCheckedChangeListener((btn, c) -> vm.setMorning(c));
        });
        vm.getEveningEnabled().observe(getViewLifecycleOwner(), v -> {
            b.eveningSwitch.setOnCheckedChangeListener(null);
            b.eveningSwitch.setChecked(Boolean.TRUE.equals(v));
            b.eveningSwitch.setOnCheckedChangeListener((btn, c) -> vm.setEvening(c));
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
