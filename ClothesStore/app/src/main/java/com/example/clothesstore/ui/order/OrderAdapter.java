package com.example.clothesstore.ui.order;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.model.Order;
import com.example.clothesstore.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Адаптер списка заказов (для клиента и для панели администратора). */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    public interface Listener {
        void onOrderClick(Order order);
    }

    private final List<Order> items = new ArrayList<>();
    private final boolean showCustomer;
    private final Listener listener;

    public OrderAdapter(boolean showCustomer, Listener listener) {
        this.showCustomer = showCustomer;
        this.listener = listener;
    }

    @android.annotation.SuppressLint("NotifyDataSetChanged")
    public void submit(List<Order> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Order o = items.get(position);
        Context ctx = h.itemView.getContext();
        h.tvNumber.setText(ctx.getString(R.string.order_number_format, o.id));
        h.tvDate.setText(Formatters.dateTime(o.createdAt));
        h.tvStatus.setText(Formatters.statusLabel(ctx, o.status));
        h.tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(ctx, Formatters.statusColor(o.status))));
        h.tvTotal.setText(Formatters.price(ctx, o.total));
        h.tvItems.setText(ctx.getString(R.string.order_items_count_format, o.itemCount));
        h.tvCustomer.setVisibility(showCustomer ? View.VISIBLE : View.GONE);
        h.tvCustomer.setText(ctx.getString(R.string.order_customer_format, o.userLogin));
        h.itemView.setOnClickListener(v -> listener.onOrderClick(o));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNumber, tvDate, tvStatus, tvTotal, tvItems, tvCustomer;

        ViewHolder(@NonNull View v) {
            super(v);
            tvNumber = v.findViewById(R.id.tv_number);
            tvDate = v.findViewById(R.id.tv_date);
            tvStatus = v.findViewById(R.id.tv_status);
            tvTotal = v.findViewById(R.id.tv_total);
            tvItems = v.findViewById(R.id.tv_items);
            tvCustomer = v.findViewById(R.id.tv_customer);
        }
    }
}
