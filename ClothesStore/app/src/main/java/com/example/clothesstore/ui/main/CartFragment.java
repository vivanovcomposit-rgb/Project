package com.example.clothesstore.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.CartItem;
import com.example.clothesstore.ui.order.CheckoutActivity;
import com.example.clothesstore.ui.product.ProductDetailActivity;
import com.example.clothesstore.util.Formatters;
import com.example.clothesstore.util.SessionManager;
import com.google.android.material.snackbar.Snackbar;

/** Корзина: изменение количества, удаление с возможностью отмены, подсчёт суммы, переход к оформлению. */
public class CartFragment extends Fragment implements CartAdapter.Listener {

    private CartAdapter adapter;
    private TextView tvTotal, tvEmpty;
    private Button btnCheckout;
    private View summaryPanel;
    private StoreRepository repo;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = StoreRepository.getInstance(requireContext());
        userId = new SessionManager(requireContext()).getUserId();
        tvTotal = view.findViewById(R.id.tv_total);
        tvEmpty = view.findViewById(R.id.tv_empty);
        btnCheckout = view.findViewById(R.id.btn_checkout);
        summaryPanel = view.findViewById(R.id.summary_panel);
        RecyclerView recycler = view.findViewById(R.id.rv_cart);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartAdapter(this);
        recycler.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> startActivity(new Intent(requireContext(), CheckoutActivity.class)));
        view.findViewById(R.id.btn_go_catalog).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectTab(R.id.nav_catalog);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        repo.getCart(userId, items -> {
            if (!isAdded()) return;
            adapter.submit(items);
            updateSummary();
        });
    }

    private void updateSummary() {
        boolean empty = adapter.getItemCount() == 0;
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        requireView().findViewById(R.id.btn_go_catalog).setVisibility(empty ? View.VISIBLE : View.GONE);
        summaryPanel.setVisibility(empty ? View.GONE : View.VISIBLE);
        int count = 0;
        for (CartItem i : adapter.getItems()) count += i.quantity;
        tvTotal.setText(getString(R.string.cart_total_format, count, Formatters.price(requireContext(), adapter.getTotal())));
        btnCheckout.setEnabled(!empty);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refreshCartBadge();
        }
    }

    @Override
    public void onQuantityChange(CartItem item, int newQuantity) {
        if (newQuantity < 1 || newQuantity > item.stock) return;
        repo.updateCartQuantity(item.id, newQuantity, ok -> {
            if (!isAdded() || !Boolean.TRUE.equals(ok)) return;
            adapter.updateQuantity(item, newQuantity);
            updateSummary();
        });
    }

    @Override
    public void onRemove(CartItem item, int position) {
        repo.removeCartItem(item.id, ok -> {
            if (!isAdded() || !Boolean.TRUE.equals(ok)) return;
            adapter.removeAt(position);
            updateSummary();
            Snackbar.make(requireView(), getString(R.string.cart_item_removed, item.productName), Snackbar.LENGTH_LONG)
                    .setAnchorView(summaryPanel.getVisibility() == View.VISIBLE ? summaryPanel : null)
                    .setAction(R.string.action_undo, v -> repo.addToCart(userId, item.sizeId, item.quantity, restored -> {
                        if (isAdded()) load();
                    }))
                    .show();
        });
    }

    @Override
    public void onItemClick(CartItem item) {
        startActivity(ProductDetailActivity.newIntent(requireContext(), item.productId));
    }
}
