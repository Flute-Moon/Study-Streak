package com.studystreak.app.ui.reviews;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.studystreak.app.R;
import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.data.entity.ReviewResult;
import com.studystreak.app.databinding.FragmentReviewsBinding;
import com.studystreak.app.ui.ViewModelFactory;

public class ReviewsFragment extends Fragment {

    private FragmentReviewsBinding b;
    private ReviewsViewModel vm;
    private ReviewProblemAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentReviewsBinding.inflate(inflater, parent, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ViewModelFactory factory = new ViewModelFactory((StudyStreakApp) requireActivity().getApplication());
        vm = new ViewModelProvider(this, factory).get(ReviewsViewModel.class);

        adapter = new ReviewProblemAdapter((problem, result) -> {
            vm.recordReview(problem.id, result);
            String msg = result == ReviewResult.FAILED
                ? getString(R.string.review_failed_msg, problem.title)
                : getString(R.string.review_solved_msg, problem.title);
            Snackbar.make(b.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });

        b.reviewList.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.reviewList.setAdapter(adapter);

        vm.getDueProblems().observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            boolean empty = list == null || list.isEmpty();
            b.emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            b.reviewList.setVisibility(empty ? View.GONE : View.VISIBLE);

            int n = list == null ? 0 : list.size();
            b.subtitle.setText(getResources().getQuantityString(R.plurals.problems_due, n, n));
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
