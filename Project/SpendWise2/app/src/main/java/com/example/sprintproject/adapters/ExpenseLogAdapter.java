package com.example.sprintproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.Expense;
import com.example.sprintproject.objects.Budget;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class ExpenseLogAdapter extends ListAdapter<Expense, ExpenseLogAdapter.VH> {

    public ExpenseLogAdapter() {
        super(DIFF);
        setHasStableIds(true);
    }

    private OnExpenseDeleteListener deleteListener;

    public void setOnExpenseDeleteListener(OnExpenseDeleteListener listener) {
        this.deleteListener = listener;
    }


    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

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
        h.tvCategory.setText(prettyCategory(e.getCategory()));

        Date d = e.getDate();
        h.tvDate.setText(d != null ? DATE_FMT.format(d) : "—");
        tintStatus(h.statusIndicator, e.getCategory());

        h.deleteButton.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(e);
            }
        });
    }


    private static String prettyCategory(Budget.Category cat) {
        if (cat == null) return "OTHER";
        // FOOD -> Food, TRANSPORTATION -> Transportation
        String s = cat.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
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
        private TextView tvCategory;
        private TextView tvDate;
        private View statusIndicator;
        private ImageButton deleteButton;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle    = itemView.findViewById(R.id.tvTitle);
            tvAmount   = itemView.findViewById(R.id.tvAmount);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate     = itemView.findViewById(R.id.tvDate);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
            deleteButton = itemView.findViewById(R.id.btnDelete);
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

    private void tintStatus(View v, Budget.Category cat) {
        @ColorInt int color;
        switch (cat == null ? Budget.Category.OTHER : cat) {
            case FOOD:          color = 0xFFE57373; break;
            case TRANSPORTATION:color = 0xFF64B5F6; break;
            case ENTERTAINMENT: color = 0xFFFFB74D; break;
            case UTILITIES:     color = 0xFF81C784; break;
            default:            color = 0xFFBDBDBD;
        }
        v.setBackgroundColor(color);
    }

    public interface OnExpenseDeleteListener {
        void onDelete(Expense expense);
    }

}
