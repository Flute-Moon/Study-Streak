package com.studystreak.app.ui.reviews;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.entity.ReviewResult;
import com.studystreak.app.data.repository.ProblemRepository;

import java.util.List;

public class ReviewsViewModel extends ViewModel {

    private final ProblemRepository repo;

    public ReviewsViewModel(ProblemRepository repo) { this.repo = repo; }

    public LiveData<List<Problem>> getDueProblems() {
        return repo.observeDueForReview(System.currentTimeMillis());
    }

    public void recordReview(long problemId, ReviewResult result) {
        repo.recordReview(problemId, result, 0);
    }
}
