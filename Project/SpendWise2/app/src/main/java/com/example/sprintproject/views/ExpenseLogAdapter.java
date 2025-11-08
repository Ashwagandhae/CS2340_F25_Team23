package com.example.sprintproject.views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.Expense;

import java.util.Locale;
import java.util.Objects;

public class ExpenseLogAdapter extends ListAdapter<Expense, ExpenseLogAdapter.VH> {

    public ExpenseLogAdapter() {
        super(DIFF);
        setHasStableIds(true);
    }

    @Override public long getItemId(int position) {
        Expense it = getItem(position);
        return it.getId() != null ? it.getId().hashCode() : position;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.expense_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Expense e = getItem(pos);
        h.tvTitle.setText(e.getName() != null ? e.getName() : "");
        double amt = e.getAmount() != null ? e.getAmount() : 0.0;
        h.tvAmount.setText(String.format(Locale.US, "$%.2f", amt));
    }


    private static final DiffUtil.ItemCallback<Expense> DIFF =
            new DiffUtil.ItemCallback<Expense>() {
                @Override
                public boolean areItemsTheSame(@NonNull Expense a, @NonNull Expense b) {
                    return Objects.equals(a.getId(), b.getId());
                }
                @Override
                public boolean areContentsTheSame(@NonNull Expense a, @NonNull Expense b) {
                    return Objects.equals(a.getName(), b.getName())
                            && Objects.equals(a.getAmount(), b.getAmount())
                            && Objects.equals(a.getCategory(), b.getCategory())
                            && Objects.equals(a.getDate(), b.getDate());
                }
            };

    static class VH extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvAmount;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle  = itemView.findViewById(R.id.tvTitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }

        public TextView getTvTitle() {
            return tvTitle;
        }

        public TextView getTvAmount() {
            return tvAmount;
        }

        public void setTvAmount(TextView tvAmount) {
            this.tvAmount = tvAmount;
        }

        public void setTvTitle(TextView tvTitle) {
            this.tvTitle = tvTitle;
        }
    }
}
