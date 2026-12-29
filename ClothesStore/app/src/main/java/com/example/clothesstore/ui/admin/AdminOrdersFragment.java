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
import com.example.clothesstore.ui.order.OrderAdapter;
import com.example.clothesstore.ui.order.OrderDetailActivity;

/** Вкладка «Заказы»: все заказы магазина; по нажатию — детали и смена статуса. */
public class AdminOrdersFragment extends Fragment {

    private OrderAdapter adapter;
    private TextView tvEmpty;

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
        tvEmpty.setText(R.string.empty_orders);
        view.findViewById(R.id.fab_add).setVisibility(View.GONE);
        RecyclerView rv = view.findViewById(R.id.rv_list);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter(true, order ->
                startActivity(OrderDetailActivity.newIntent(requireContext(), order.id)));
        rv.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        StoreRepository.getInstance(requireContext()).getOrders(-1, list -> {
            if (!isAdded()) return;
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
