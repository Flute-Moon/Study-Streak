package com.studystreak.app.ui.add;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.studystreak.app.data.entity.Difficulty;
import com.studystreak.app.data.entity.Platform;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.repository.ProblemRepository;

/**
 * Drives both "create new" AND "edit existing" modes for the problem
 * form. The mode is decided by the {@code editingId}:
 *
 * <ul>
 *   <li><b>0</b> — create a brand-new problem (default).</li>
 *   <li><b>&gt; 0</b> — edit the existing problem with that primary key.
 *       Spaced-repetition fields (intervalDays, easeFactor, attempts,
 *       firstSolvedAt, …) are preserved; only user-visible metadata is
 *       overwritten.</li>
 * </ul>
 *
 * <p>Save / error channels use the {@link OneShotEvent} wrapper so a
 * config-change rotation doesn't replay the last "saved" value and
 * pop the user back unexpectedly.
 */
public class AddProblemViewModel extends ViewModel {

    private final ProblemRepository repo;

    /** 0 = create new, >0 = edit existing problem with that id. */
    private long editingId = 0;

    /** Cache of the problem we loaded for editing — preserves SR fields. */
    private Problem loadedForEdit;

    private final MutableLiveData<OneShotEvent<Boolean>> saved = new MutableLiveData<>();
    private final MutableLiveData<OneShotEvent<String>>  error = new MutableLiveData<>();

    public AddProblemViewModel(ProblemRepository repo) { this.repo = repo; }

    public LiveData<OneShotEvent<Boolean>> savedEvents() { return saved; }
    public LiveData<OneShotEvent<String>>  errorEvents() { return error; }

    public boolean isEditMode() { return editingId > 0; }

    /** Switch the VM into edit-mode for the given id and expose the live record. */
    public LiveData<Problem> loadForEdit(long id) {
        editingId = id;
        return repo.observeById(id);
    }

    /** Cache the latest snapshot from {@link #loadForEdit}. The fragment calls
     *  this after pre-filling so {@link #save} can reuse SR fields verbatim. */
    public void cacheLoaded(Problem p) { this.loadedForEdit = p; }

    public void save(String title, String url, Platform platform, Difficulty difficulty,
                     String topic, String companyTags, String notes) {
        if (title == null || title.trim().isEmpty()) {
            error.setValue(new OneShotEvent<>("Title is required"));
            return;
        }
        if (topic == null || topic.trim().isEmpty()) {
            error.setValue(new OneShotEvent<>("Topic is required"));
            return;
        }

        if (isEditMode() && loadedForEdit != null) {
            // EDIT — mutate the cached row and persist; SR fields untouched.
            loadedForEdit.title       = title.trim();
            loadedForEdit.url         = empty(url)         ? null : url.trim();
            loadedForEdit.platform    = platform   != null ? platform   : Platform.LEETCODE;
            loadedForEdit.difficulty  = difficulty != null ? difficulty : Difficulty.MEDIUM;
            loadedForEdit.topic       = topic.trim();
            loadedForEdit.companyTags = empty(companyTags) ? null : companyTags.trim();
            loadedForEdit.notes       = empty(notes)       ? null : notes.trim();
            repo.updateProblem(loadedForEdit);
        } else {
            // CREATE — repository will fill SR / firstSolvedAt fields itself.
            Problem p = new Problem();
            p.title       = title.trim();
            p.url         = empty(url)         ? null : url.trim();
            p.platform    = platform   != null ? platform   : Platform.LEETCODE;
            p.difficulty  = difficulty != null ? difficulty : Difficulty.MEDIUM;
            p.topic       = topic.trim();
            p.companyTags = empty(companyTags) ? null : companyTags.trim();
            p.notes       = empty(notes)       ? null : notes.trim();
            repo.addNewProblem(p);
        }

        saved.setValue(new OneShotEvent<>(true));
    }

    private static boolean empty(String s) { return s == null || s.trim().isEmpty(); }

    /**
     * Wraps a value so observers can consume it exactly once. Using this
     * pattern instead of raw {@link MutableLiveData} avoids the classic
     * "popping back twice on rotation" bug.
     */
    public static final class OneShotEvent<T> {
        private final T payload;
        private boolean handled = false;

        public OneShotEvent(T payload) { this.payload = payload; }

        /** Returns the value the first time this is called and {@code null} after. */
        public T consume() {
            if (handled) return null;
            handled = true;
            return payload;
        }
    }
}
