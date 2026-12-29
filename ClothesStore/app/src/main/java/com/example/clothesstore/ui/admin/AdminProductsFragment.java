package com.example.clothesstore.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.ui.product.ProductEditActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

/** Вкладка «Товары»: список, добавление (FAB), редактирование, удаление со Snackbar. */
public class AdminProductsFragment extends Fragment implements AdminProductAdapter.Listener {

    private AdminProductAdapter adapter;
    private TextView tvEmpty;
    private FloatingActionButton fab;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvEmpty.setText(R.string.empty_products);
        RecyclerView rv = view.findViewById(R.id.rv_list);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AdminProductAdapter(this);
        rv.setAdapter(adapter);
        fab = view.findViewById(R.id.fab_add);
        fab.setContentDescription(getString(R.string.title_product_add));
        fab.setOnClickListener(v -> startActivity(ProductEditActivity.newIntent(requireContext(), 0)));
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        StoreRepository.getInstance(requireContext()).getProducts(0, null, null, list -> {
            if (!isAdded()) return;
            adapter.submit(list);
            updateEmpty();
        });
    }

    private void updateEmpty() {
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEdit(Product product) {
        startActivity(ProductEditActivity.newIntent(requireContext(), product.id));
    }

    @Override
    public void onDelete(Product product, int position) {
        StoreRepository.getInstance(requireContext()).deleteProduct(product.id, ok -> {
            if (!isAdded()) return;
            if (Boolean.TRUE.equals(ok)) {
                adapter.removeAt(position);
                updateEmpty();
                Snackbar.make(requireView(), getString(R.string.product_deleted_format, product.name),
                        Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            } else {
                Snackbar.make(requireView(), R.string.error_delete, Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            }
        });
    }
}
