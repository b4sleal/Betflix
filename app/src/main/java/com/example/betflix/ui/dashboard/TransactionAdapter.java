package com.example.betflix.ui.dashboard;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.core.models.Transaction;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {
        private final List<Transaction> transactions =  new ArrayList<>();
        private final Context context;

        public TransactionAdapter(Context context) {
            this.context = context;
            transactions.addAll(Betflix.transaction().getHistory());
        }

        public void addTransaction(Transaction tr) {
            transactions.add(0, tr);
            notifyItemInserted(0);
        }

        @NonNull
        @Override
        public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            TransactionCard card = new TransactionCard(context);
            card.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            return new TransactionViewHolder(card);
        }

        @Override
        public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
            TransactionCard card = holder.card;
            Transaction tr = transactions.get(position);

            card.reset();
            card.bind(tr);
        }

        @Override
        public int getItemCount() { return transactions.size(); }

        public static class TransactionViewHolder extends RecyclerView.ViewHolder {
            TransactionCard card;

            public TransactionViewHolder(@NonNull View itemView) {
                super(itemView);
                this.card = (TransactionCard) itemView;
            }
        }
    }
