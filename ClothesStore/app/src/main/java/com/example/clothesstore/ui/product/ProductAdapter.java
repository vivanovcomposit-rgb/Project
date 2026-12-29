package com.example.clothesstore.ui.product;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.util.CategoryIcons;
import com.example.clothesstore.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Адаптер карточек товаров для каталога и поиска. Размер выбирается на экране товара. */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface Listener {
        void onProductClick(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public ProductAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<Product> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = items.get(position);
        Context ctx = h.itemView.getContext();
        h.ivIcon.setImageResource(CategoryIcons.forCategory(p.categoryName));
        h.tvBrand.setText(ctx.getString(R.string.brand_color_format, p.brand, p.color));
        h.tvName.setText(p.name);
        h.tvPrice.setText(Formatters.price(ctx, p.price));
        boolean available = p.totalStock > 0 && !TextUtils.isEmpty(p.sizesInStock);
        h.tvSizes.setText(available
                ? ctx.getString(R.string.sizes_format, p.sizesInStock)
                : ctx.getString(R.string.out_of_stock));
        h.tvSizes.setTextColor(ContextCompat.getColor(ctx, available ? R.color.stock_ok : R.color.stock_out));
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvName, tvBrand, tvPrice, tvSizes;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            tvName = itemView.findViewById(R.id.tv_name);
            tvBrand = itemView.findViewById(R.id.tv_brand);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvSizes = itemView.findViewById(R.id.tv_sizes);
        }
    }
}
