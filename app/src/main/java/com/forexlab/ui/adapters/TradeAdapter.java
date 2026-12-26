package com.forexlab.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.forexlab.R;
import com.forexlab.data.source.TradeDao;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adaptador para a lista de operações fechadas (histórico).
 */
public class TradeAdapter extends RecyclerView.Adapter<TradeAdapter.TradeViewHolder> {

    private final Context context;
    private final List<TradeDao.ClosedTrade> trades;
    private final SimpleDateFormat dateFormat;

    public TradeAdapter(Context context, List<TradeDao.ClosedTrade> trades) {
        this.context = context;
        this.trades = trades;
        this.dateFormat = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public TradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new TradeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TradeViewHolder holder, int position) {
        TradeDao.ClosedTrade trade = trades.get(position);
        holder.tvSymbol.setText(trade.symbol + " " + trade.type);
        holder.tvDetails.setText(
                String.format("Entrada: %.5f | Saída: %.5f | Lucro: %.2f | %s",
                        trade.entryPrice, trade.exitPrice, trade.profit,
                        dateFormat.format(trade.closedAt)));
        holder.tvDetails.setTextColor(trade.profit >= 0
                ? context.getResources().getColor(com.forexlab.R.color.success)
                : context.getResources().getColor(com.forexlab.R.color.danger));
    }

    @Override
    public int getItemCount() {
        return trades.size();
    }

    public static class TradeViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvSymbol;
        public final TextView tvDetails;

        public TradeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSymbol = itemView.findViewById(android.R.id.text1);
            tvDetails = itemView.findViewById(android.R.id.text2);
        }
    }
}