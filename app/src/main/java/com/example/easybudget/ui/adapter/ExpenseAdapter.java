package com.example.easybudget.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.easybudget.data.entities.Expense;
import com.example.easybudget.databinding.ItemExpenseBinding;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private final OnEditListener onEdit;
    private final OnDeleteListener onDelete;
    private List<Expense> expenses = new ArrayList<>();

    public interface OnEditListener {
        void onEdit(Expense expense);
    }

    public interface OnDeleteListener {
        void onDelete(Expense expense);
    }

    public ExpenseAdapter(OnEditListener onEdit, OnDeleteListener onDelete) {
        this.onEdit = onEdit;
        this.onDelete = onDelete;
    }

    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final ItemExpenseBinding binding;

        ExpenseViewHolder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Expense expense) {
            binding.expenseTitle.setText(expense.getTitle());
            binding.expenseCategory.setText(expense.getCategory());
            binding.expenseAmount.setText(expense.getAmount() + " TND");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            binding.expenseDate.setText(dateFormat.format(new Date(expense.getDate())));

            binding.editButton.setOnClickListener(v -> onEdit.onEdit(expense));
            binding.deleteButton.setOnClickListener(v -> onDelete.onDelete(expense));
        }
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExpenseBinding binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new ExpenseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        holder.bind(expenses.get(position));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    public void submitList(List<Expense> newExpenses) {
        expenses = newExpenses != null ? newExpenses : new ArrayList<>();
        notifyDataSetChanged();
    }
}

