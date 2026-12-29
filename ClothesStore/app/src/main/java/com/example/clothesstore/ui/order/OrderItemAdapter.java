package com.example.clothesstore.ui.order;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.model.OrderItem;
import com.example.clothesstore.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Адаптер позиций заказа. */
public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.ViewHolder> {

    private final List<OrderItem> items = new ArrayList<>();

    @android.annotation.SuppressLint("NotifyDataSetChanged")
    public void submit(List<OrderItem> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        OrderItem i = items.get(position);
        Context ctx = h.itemView.getContext();
        h.tvName.setText(i.productName);
        h.tvQuantity.setText(ctx.getString(R.string.qty_price_format, i.size, i.quantity, Formatters.price(ctx, i.price)));
        h.tvSum.setText(Formatters.price(ctx, i.getSum()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvQuantity, tvSum;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_name);
            tvQuantity = v.findViewById(R.id.tv_quantity);
            tvSum = v.findViewById(R.id.tv_sum);
        }
    }
}
