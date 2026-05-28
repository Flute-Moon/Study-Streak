package com.studystreak.app.ui.detail;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.studystreak.app.R;
import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.databinding.FragmentProblemDetailBinding;
import com.studystreak.app.ui.ViewModelFactory;
import com.studystreak.app.util.DateUtils;

public class ProblemDetailFragment extends Fragment {

    private FragmentProblemDetailBinding b;
    private ProblemDetailViewModel vm;
    private Problem currentProblem;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentProblemDetailBinding.inflate(inflater, parent, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ViewModelFactory factory = new ViewModelFactory((StudyStreakApp) requireActivity().getApplication());
        vm = new ViewModelProvider(this, factory).get(ProblemDetailViewModel.class);

        long id = requireArguments().getLong("problemId");

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        b.toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_edit && currentProblem != null) {
                Bundle args = new Bundle();
                args.putLong("problemId", currentProblem.id);
                NavHostFragment.findNavController(this)
                    .navigate(R.id.action_detail_to_edit, args);
                return true;
            }
            if (itemId == R.id.action_delete && currentProblem != null) {
                new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.delete_problem)
                    .setMessage(R.string.delete_confirm)
                    .setPositiveButton(R.string.delete, (d, w) -> {
                        vm.delete(currentProblem);
                        NavHostFragment.findNavController(this).popBackStack();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
                return true;
            }
            return false;
        });

        vm.getProblem(id).observe(getViewLifecycleOwner(), p -> {
            if (p == null) return;
            currentProblem = p;
            bind(p);
        });
    }

    private void bind(Problem p) {
        b.title.setText(p.title);
        b.topicChip.setText(p.topic);
        b.platformChip.setText(p.platform.displayName());
        b.difficultyChip.setText(p.difficulty.name());

        // Difficulty color tint
        int color;
        switch (p.difficulty) {
            case EASY:   color = R.color.diff_easy;   break;
            case HARD:   color = R.color.diff_hard;   break;
            default:     color = R.color.diff_medium;
        }
        b.difficultyChip.setChipBackgroundColorResource(color);

        b.companyTags.setText(
            (p.companyTags == null || p.companyTags.isEmpty())
                ? getString(R.string.no_company_tags) : p.companyTags
        );
        b.notes.setText((p.notes == null || p.notes.isEmpty()) ? getString(R.string.no_notes) : p.notes);

        b.statsAttempts.setText(String.valueOf(p.totalAttempts));
        b.statsStreak.setText(String.valueOf(p.consecutiveCorrect));
        b.statsInterval.setText(getString(R.string.days_value, p.intervalDays));
        b.statsEase.setText(String.format(java.util.Locale.getDefault(), "%.2f", p.easeFactor));

        b.firstSolved.setText(DateUtils.formatDate(p.firstSolvedAt));
        b.lastReviewed.setText(DateUtils.formatDate(p.lastReviewedAt));
        b.nextReview.setText(DateUtils.formatDueRelative(requireContext(), p.nextReviewAt, System.currentTimeMillis()));

        if (p.url != null && !p.url.isEmpty()) {
            b.openLink.setVisibility(View.VISIBLE);
            b.openLink.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(p.url))));
        } else {
            b.openLink.setVisibility(View.GONE);
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
