package com.studystreak.app.ui.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.studystreak.app.data.entity.Attempt;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.repository.ProblemRepository;

import java.util.List;

public class ProblemDetailViewModel extends ViewModel {

    private final ProblemRepository repo;

    public ProblemDetailViewModel(ProblemRepository repo) { this.repo = repo; }

    public LiveData<Problem>       getProblem(long id)    { return repo.observeById(id); }
    public LiveData<List<Attempt>> getAttempts(long id)   { return repo.observeAttemptsFor(id); }

    public void delete(Problem p)  { repo.deleteProblem(p); }
}
