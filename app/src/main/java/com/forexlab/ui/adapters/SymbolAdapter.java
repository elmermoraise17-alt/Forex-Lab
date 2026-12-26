package com.forexlab.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.forexlab.R;
import com.forexlab.data.source.MarketDao;

import java.util.List;

/**
 * Adaptador para a lista de símbolos de mercado.
 */
public class SymbolAdapter extends RecyclerView.Adapter<SymbolAdapter.SymbolViewHolder> {

    private final Context context;
    private final List<MarketDao.MarketSymbol> symbols;

    public SymbolAdapter(Context context, List<MarketDao.MarketSymbol> symbols) {
        this.context = context;
        this.symbols = symbols;
    }

    @NonNull
    @Override
    public SymbolViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new SymbolViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SymbolViewHolder holder, int position) {
        MarketDao.MarketSymbol symbol = symbols.get(position);
        holder.tvSymbol.setText(symbol.symbol);
        holder.tvName.setText(symbol.name + " (" + symbol.type + ")");
    }

    @Override
    public int getItemCount() {
        return symbols.size();
    }

    public static class SymbolViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvSymbol;
        public final TextView tvName;

        public SymbolViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSymbol = itemView.findViewById(android.R.id.text1);
            tvName = itemView.findViewById(android.R.id.text2);
        }
    }
}