package com.studystreak.app.ui.add;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.snackbar.Snackbar;
import com.studystreak.app.R;
import com.studystreak.app.StudyStreakApp;
import com.studystreak.app.data.entity.Difficulty;
import com.studystreak.app.data.entity.Platform;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.databinding.FragmentAddProblemBinding;
import com.studystreak.app.ui.ViewModelFactory;

/**
 * Add OR edit a problem. The {@code problemId} argument decides:
 *  <ul>
 *    <li>{@code 0} (default): create a new problem.</li>
 *    <li>{@code &gt; 0}: edit the existing record — fields are pre-filled
 *        from the database, the toolbar/title flips to "Edit problem"
 *        and the save button to "Save changes".</li>
 *  </ul>
 */
public class AddProblemFragment extends Fragment {

    private FragmentAddProblemBinding b;
    private AddProblemViewModel vm;

    /** Guards the LiveData observer so user edits aren't overwritten by a
     *  re-emit of the same row from Room. */
    private boolean prefilled = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentAddProblemBinding.inflate(inflater, parent, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ViewModelFactory factory = new ViewModelFactory((StudyStreakApp) requireActivity().getApplication());
        vm = new ViewModelProvider(this, factory).get(AddProblemViewModel.class);

        // Default selections (overridden in edit mode by prefill())
        b.difficultyGroup.check(R.id.diff_medium);
        b.platformGroup.check(R.id.plat_leetcode);

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        long editId = (getArguments() != null) ? getArguments().getLong("problemId", 0L) : 0L;
        if (editId > 0) {
            // -------- EDIT MODE --------
            b.toolbar.setTitle(R.string.edit_problem_title);
            b.saveButton.setText(R.string.save_changes);

            vm.loadForEdit(editId).observe(getViewLifecycleOwner(), p -> {
                if (p == null) return;
                vm.cacheLoaded(p);
                if (!prefilled) {
                    prefill(p);
                    prefilled = true;
                }
            });
        }

        b.saveButton.setOnClickListener(v -> vm.save(
            text(b.titleInput),
            text(b.urlInput),
            readPlatform(),
            readDifficulty(),
            text(b.topicInput),
            text(b.companyInput),
            text(b.notesInput)
        ));

        vm.savedEvents().observe(getViewLifecycleOwner(), event -> {
            if (event == null) return;
            Boolean ok = event.consume();
            if (Boolean.TRUE.equals(ok)) {
                int msg = vm.isEditMode() ? R.string.problem_updated : R.string.problem_saved;
                Snackbar.make(b.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).popBackStack();
            }
        });
        vm.errorEvents().observe(getViewLifecycleOwner(), event -> {
            if (event == null) return;
            String msg = event.consume();
            if (msg != null) Snackbar.make(b.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });
    }

    /** Populate every input from an existing {@link Problem} record. */
    private void prefill(Problem p) {
        b.titleInput.setText(p.title);
        b.urlInput.setText(p.url == null ? "" : p.url);
        b.topicInput.setText(p.topic);
        b.companyInput.setText(p.companyTags == null ? "" : p.companyTags);
        b.notesInput.setText(p.notes == null ? "" : p.notes);

        // Difficulty
        switch (p.difficulty) {
            case EASY:  b.difficultyGroup.check(R.id.diff_easy);   break;
            case HARD:  b.difficultyGroup.check(R.id.diff_hard);   break;
            default:    b.difficultyGroup.check(R.id.diff_medium);
        }

        // Platform
        switch (p.platform) {
            case GFG:        b.platformGroup.check(R.id.plat_gfg);        break;
            case CODEFORCES: b.platformGroup.check(R.id.plat_codeforces); break;
            case HACKERRANK: b.platformGroup.check(R.id.plat_hackerrank); break;
            case CODECHEF:   b.platformGroup.check(R.id.plat_codechef);   break;
            case OTHER:      b.platformGroup.check(R.id.plat_other);      break;
            default:         b.platformGroup.check(R.id.plat_leetcode);
        }
    }

    private Difficulty readDifficulty() {
        int id = b.difficultyGroup.getCheckedChipId();
        if (id == R.id.diff_easy)  return Difficulty.EASY;
        if (id == R.id.diff_hard)  return Difficulty.HARD;
        return Difficulty.MEDIUM;
    }

    private Platform readPlatform() {
        int id = b.platformGroup.getCheckedChipId();
        if (id == R.id.plat_gfg)         return Platform.GFG;
        if (id == R.id.plat_codeforces)  return Platform.CODEFORCES;
        if (id == R.id.plat_hackerrank)  return Platform.HACKERRANK;
        if (id == R.id.plat_codechef)    return Platform.CODECHEF;
        if (id == R.id.plat_other)       return Platform.OTHER;
        return Platform.LEETCODE;
    }

    private String text(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
