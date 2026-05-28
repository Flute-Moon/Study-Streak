package com.studystreak.app.ui.home;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.studystreak.app.R;
import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.databinding.FragmentHomeBinding;
import com.studystreak.app.ui.ViewModelFactory;
import com.studystreak.app.ui.common.ProblemAdapter;
import com.studystreak.app.util.ViewAnimations;

public class HomeFragment extends Fragment {

    /** ms to wait after the last keystroke before re-querying. */
    private static final long SEARCH_DEBOUNCE_MS = 220;

    /** dp gap above the bottom nav we want the FAB to clear. */
    private static final int  FAB_LIFT_DP = 88;

    private FragmentHomeBinding b;
    private HomeViewModel vm;
    private ProblemAdapter adapter;

    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    @Nullable private Runnable pendingSearch;
    @Nullable private ObjectAnimator streakBreath;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentHomeBinding.inflate(inflater, parent, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ViewModelFactory factory = new ViewModelFactory((StudyStreakApp) requireActivity().getApplication());
        vm = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        // ---- List with click + long-press → Edit / Delete popup ----
        adapter = new ProblemAdapter(new ProblemAdapter.Callbacks() {
            @Override public void onClick(Problem p) {
                Bundle args = new Bundle();
                args.putLong("problemId", p.id);
                NavHostFragment.findNavController(HomeFragment.this)
                    .navigate(R.id.action_home_to_detail, args);
            }
            @Override public void onLongPress(View anchor, Problem p) {
                showItemMenu(anchor, p);
            }
        });
        b.problemList.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.problemList.setAdapter(adapter);
        b.problemList.setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator());

        // ---- Spring tap feedback for the dueCard ----
        ViewAnimations.attachSpringPress(b.dueCard);

        // ---- Subtle "breathing" scale on the streak emoji so the hero feels alive ----
        startStreakBreathing();

        // ---- Lift the FAB above the floating bottom nav ----
        applyFabInset();

        // ---- Streak header ----
        vm.getStreak().observe(getViewLifecycleOwner(), s -> {
            b.streakValue.setText(String.valueOf(s.currentStreak));
            b.longestStreakValue.setText(getString(R.string.longest_label, s.longestStreak));
        });

        vm.getDueCount().observe(getViewLifecycleOwner(), c -> {
            int n = c == null ? 0 : c;
            b.dueCount.setText(String.valueOf(n));
            b.dueLabel.setText(getResources().getQuantityString(R.plurals.due_label, n));
        });

        vm.getTotalCount().observe(getViewLifecycleOwner(), c ->
            b.totalCount.setText(String.valueOf(c == null ? 0 : c)));

        vm.getProblems().observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            boolean empty = list == null || list.isEmpty();
            b.emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            b.problemList.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        // ---- Search (debounced) ----
        b.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b1, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b1, int c)    {}
            @Override public void afterTextChanged(Editable s) {
                if (pendingSearch != null) debounceHandler.removeCallbacks(pendingSearch);
                final String q = s.toString();
                pendingSearch = () -> vm.setSearchQuery(q);
                debounceHandler.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MS);
            }
        });

        // ---- Navigation ----
        b.fabAdd.setOnClickListener(v ->
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_add));
        b.dueCard.setOnClickListener(v -> {
            // Route through the bottom nav so NavigationUI clears the back
            // stack the same way a real tab tap would.
            BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
            if (nav != null) {
                nav.setSelectedItemId(R.id.reviewsFragment);
            } else {
                NavHostFragment.findNavController(this).navigate(R.id.reviewsFragment);
            }
        });
        b.settingsButton.setOnClickListener(v ->
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_settings));
    }

    /**
     * The FAB lives in {@code CoordinatorLayout} with {@code gravity="bottom|end"}.
     * Without this, on phones with gesture-nav the system inset pushes the
     * floating bottom nav UP into the FAB. We listen for window insets and
     * keep the FAB pinned a fixed dp above the nav.
     */
    private void applyFabInset() {
        ViewCompat.setOnApplyWindowInsetsListener(b.fabAdd, (v, insets) -> {
            Insets sb = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            int density = (int) getResources().getDisplayMetrics().density;
            lp.bottomMargin = (FAB_LIFT_DP * density) + sb.bottom;
            v.setLayoutParams(lp);
            return insets;
        });
        // Force an inset pass once we have the window
        b.fabAdd.requestApplyInsets();
    }

    /** Pop-up menu shown on long-press of a list item. */
    private void showItemMenu(View anchor, Problem p) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(0, 1, 0, getString(R.string.edit));
        menu.getMenu().add(0, 2, 1, getString(R.string.delete));
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                Bundle args = new Bundle();
                args.putLong("problemId", p.id);
                NavHostFragment.findNavController(this)
                    .navigate(R.id.action_home_to_add, args);
                return true;
            }
            if (item.getItemId() == 2) {
                confirmDelete(p);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void confirmDelete(Problem p) {
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_problem)
            .setMessage(R.string.delete_confirm)
            .setPositiveButton(R.string.delete, (d, w) -> {
                ((StudyStreakApp) requireActivity().getApplication())
                    .getRepository().deleteProblem(p);
                Snackbar.make(b.getRoot(),
                    getString(R.string.delete) + ": " + p.title,
                    Snackbar.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (vm != null) vm.refreshStreak();
    }

    /** Slow scale loop on the 🔥 emoji so the streak chip feels alive. */
    private void startStreakBreathing() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(b.streakEmoji, "scaleX", 1.0f, 1.15f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(b.streakEmoji, "scaleY", 1.0f, 1.15f);
        for (ObjectAnimator a : new ObjectAnimator[] { scaleX, scaleY }) {
            a.setDuration(1400);
            a.setRepeatMode(ObjectAnimator.REVERSE);
            a.setRepeatCount(ObjectAnimator.INFINITE);
            a.setInterpolator(new AccelerateDecelerateInterpolator());
            a.start();
        }
        streakBreath = scaleX;       // keep one handle so we can cancel via stop()
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (pendingSearch != null) debounceHandler.removeCallbacks(pendingSearch);
        if (streakBreath != null) streakBreath.cancel();
        if (b != null && b.streakEmoji != null) b.streakEmoji.clearAnimation();
        b = null;
    }
}
