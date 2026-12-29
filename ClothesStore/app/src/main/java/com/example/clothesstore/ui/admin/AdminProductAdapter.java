package com.example.clothesstore.ui.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.util.CategoryIcons;
import com.example.clothesstore.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Список товаров в панели администратора с кнопками «Изменить» и «Удалить». */
public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(Product product);

        void onDelete(Product product, int position);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public AdminProductAdapter(Listener listener) {
        this.listener = listener;
    }

    @android.annotation.SuppressLint("NotifyDataSetChanged")
    public void submit(List<Product> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    public void removeAt(int position) {
        items.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = items.get(position);
        Context ctx = h.itemView.getContext();
        h.ivIcon.setImageResource(CategoryIcons.forCategory(p.categoryName));
        h.tvName.setText(ctx.getString(R.string.admin_product_title_format, p.brand, p.name));
        h.tvInfo.setText(ctx.getString(R.string.admin_product_info_format,
                p.categoryName, Formatters.genderLabel(ctx, p.gender), Formatters.price(ctx, p.price), p.totalStock));
        h.itemView.setOnClickListener(v -> listener.onEdit(p));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(p));
        h.btnDelete.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onDelete(p, pos);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvName, tvInfo;
        final ImageButton btnEdit, btnDelete;

        ViewHolder(@NonNull View v) {
            super(v);
            ivIcon = v.findViewById(R.id.iv_icon);
            tvName = v.findViewById(R.id.tv_name);
            tvInfo = v.findViewById(R.id.tv_info);
            btnEdit = v.findViewById(R.id.btn_edit);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
