package com.studystreak.app.ui.reviews;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studystreak.app.R;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.data.entity.ReviewResult;
import com.studystreak.app.databinding.ItemReviewProblemBinding;
import com.studystreak.app.util.DateUtils;

public class ReviewProblemAdapter
        extends ListAdapter<Problem, ReviewProblemAdapter.VH> {

    public interface OnReviewAction {
        void onReview(Problem problem, ReviewResult result);
    }

    private final OnReviewAction onAction;

    public ReviewProblemAdapter(OnReviewAction onAction) {
        super(DIFF);
        this.onAction = onAction;
    }

    public void submit(java.util.List<Problem> list) { submitList(list); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReviewProblemBinding b = ItemReviewProblemBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Problem p = getItem(position);
        h.b.title.setText(p.title);
        h.b.topic.setText(p.topic);
        h.b.difficulty.setText(p.difficulty.name());

        int color;
        switch (p.difficulty) {
            case EASY:   color = R.color.diff_easy;   break;
            case HARD:   color = R.color.diff_hard;   break;
            default:     color = R.color.diff_medium;
        }
        h.b.difficulty.setChipBackgroundColorResource(color);

        h.b.dueText.setText(DateUtils.formatDueRelative(
            h.itemView.getContext(),
            p.nextReviewAt,
            System.currentTimeMillis()));

        h.b.btnFailed.setOnClickListener(v -> onAction.onReview(p, ReviewResult.FAILED));
        h.b.btnHard.setOnClickListener(v   -> onAction.onReview(p, ReviewResult.SOLVED_WITH_EFFORT));
        h.b.btnEasy.setOnClickListener(v   -> onAction.onReview(p, ReviewResult.SOLVED_EASILY));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemReviewProblemBinding b;
        VH(ItemReviewProblemBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    private static final DiffUtil.ItemCallback<Problem> DIFF =
        new DiffUtil.ItemCallback<Problem>() {
            @Override public boolean areItemsTheSame(@NonNull Problem a, @NonNull Problem b)    { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull Problem a, @NonNull Problem b) { return a.nextReviewAt == b.nextReviewAt && a.title.equals(b.title); }
        };
}
