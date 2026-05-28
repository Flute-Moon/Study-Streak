package com.studystreak.app.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studystreak.app.R;
import com.studystreak.app.data.entity.Problem;
import com.studystreak.app.databinding.ItemProblemBinding;
import com.studystreak.app.util.DateUtils;
import com.studystreak.app.util.ViewAnimations;

import java.util.Objects;

/**
 * RecyclerView adapter for the home "Your problems" list. Items support
 * a tap (open detail) and a long-press (caller decides what to show —
 * typically a popup menu with Edit / Delete).
 */
public class ProblemAdapter extends ListAdapter<Problem, ProblemAdapter.VH> {

    /** Callbacks the adapter fires; the fragment provides the actual UI. */
    public interface Callbacks {
        void onClick(Problem p);
        /** Anchor view is the list-item root, so callers can position a PopupMenu on it. */
        void onLongPress(View anchor, Problem p);
    }

    private final Callbacks callbacks;

    public ProblemAdapter(Callbacks callbacks) {
        super(DIFF);
        this.callbacks = callbacks;
        setHasStableIds(true);
    }

    /** Backwards-compat helper: used to take a single OnClick lambda. */
    public ProblemAdapter(OnClick onClick) {
        this(new Callbacks() {
            @Override public void onClick(Problem p) { onClick.onClick(p); }
            @Override public void onLongPress(View anchor, Problem p) { /* no-op */ }
        });
    }

    /** Legacy single-click interface kept so older call sites compile. */
    public interface OnClick { void onClick(Problem p); }

    @Override
    public long getItemId(int position) { return getItem(position).id; }

    public void submit(java.util.List<Problem> list) { submitList(list); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProblemBinding b = ItemProblemBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        VH vh = new VH(b);
        ViewAnimations.attachSpringPress(b.getRoot());
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Problem p = getItem(position);
        h.b.title.setText(p.title);
        h.b.topic.setText(p.topic);
        h.b.platform.setText(p.platform.displayName());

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

        h.itemView.setOnClickListener(v -> callbacks.onClick(p));
        h.itemView.setOnLongClickListener(v -> {
            callbacks.onLongPress(v, p);
            return true;
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemProblemBinding b;
        VH(ItemProblemBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    private static final DiffUtil.ItemCallback<Problem> DIFF =
        new DiffUtil.ItemCallback<Problem>() {
            @Override public boolean areItemsTheSame(@NonNull Problem a, @NonNull Problem b) {
                return a.id == b.id;
            }
            @Override public boolean areContentsTheSame(@NonNull Problem a, @NonNull Problem b) {
                return Objects.equals(a.title, b.title)
                    && a.difficulty == b.difficulty
                    && a.platform == b.platform
                    && Objects.equals(a.topic, b.topic)
                    && a.nextReviewAt == b.nextReviewAt
                    && a.totalAttempts == b.totalAttempts
                    && Objects.equals(a.url, b.url)
                    && Objects.equals(a.companyTags, b.companyTags)
                    && Objects.equals(a.notes, b.notes);
            }
        };
}
