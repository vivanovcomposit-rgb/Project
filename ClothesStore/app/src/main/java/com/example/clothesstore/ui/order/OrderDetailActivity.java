package com.example.clothesstore.ui.order;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.Order;
import com.example.clothesstore.ui.common.BaseActivity;
import com.example.clothesstore.util.Formatters;
import com.example.clothesstore.util.SessionManager;

/**
 * Детали заказа. Клиент может отменить новый заказ,
 * администратор — сменить статус на любой из списка.
 */
public class OrderDetailActivity extends BaseActivity {

    private static final String EXTRA_ORDER_ID = "order_id";

    private long orderId;
    private Order order;
    private TextView tvNumber, tvStatus, tvDate, tvCustomer, tvAddress, tvPhone, tvDelivery, tvComment, tvTotal;
    private Button btnCancel, btnChangeStatus;
    private OrderItemAdapter itemAdapter;
    private StoreRepository repo;
    private boolean isAdmin;

    public static Intent newIntent(Context context, long orderId) {
        return new Intent(context, OrderDetailActivity.class).putExtra(EXTRA_ORDER_ID, orderId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);
        setupActionBar(R.string.title_order);
        repo = StoreRepository.getInstance(this);
        isAdmin = new SessionManager(this).isAdmin();
        orderId = getIntent().getLongExtra(EXTRA_ORDER_ID, 0);

        tvNumber = findViewById(R.id.tv_number);
        tvStatus = findViewById(R.id.tv_status);
        tvDate = findViewById(R.id.tv_date);
        tvCustomer = findViewById(R.id.tv_customer);
        tvAddress = findViewById(R.id.tv_address);
        tvPhone = findViewById(R.id.tv_phone);
        tvDelivery = findViewById(R.id.tv_delivery);
        tvComment = findViewById(R.id.tv_comment);
        tvTotal = findViewById(R.id.tv_total);
        btnCancel = findViewById(R.id.btn_cancel_order);
        btnChangeStatus = findViewById(R.id.btn_change_status);

        RecyclerView rv = findViewById(R.id.rv_items);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setNestedScrollingEnabled(false);
        itemAdapter = new OrderItemAdapter();
        rv.setAdapter(itemAdapter);

        btnCancel.setOnClickListener(v -> confirmCancel());
        btnChangeStatus.setOnClickListener(v -> chooseStatus());
        load();
    }

    private void load() {
        repo.getOrder(orderId, o -> {
            if (isFinishing()) return;
            if (o == null) {
                finish();
                return;
            }
            order = o;
            bind();
        });
        repo.getOrderItems(orderId, items -> {
            if (!isFinishing()) itemAdapter.submit(items);
        });
    }

    private void bind() {
        tvNumber.setText(getString(R.string.order_number_format, order.id));
        setActionBarTitle(getString(R.string.order_number_format, order.id));
        tvStatus.setText(Formatters.statusLabel(this, order.status));
        tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, Formatters.statusColor(order.status))));
        tvDate.setText(getString(R.string.order_created_format, Formatters.dateTime(order.createdAt)));
        tvCustomer.setText(getString(R.string.order_customer_format, order.userLogin));
        tvCustomer.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        tvAddress.setText(order.address);
        tvPhone.setText(order.phone);
        tvDelivery.setText(getString(R.string.delivery_format, order.deliveryDate, order.deliveryTime));
        tvComment.setText(TextUtils.isEmpty(order.comment) ? getString(R.string.no_comment) : order.comment);
        tvTotal.setText(getString(R.string.total_format, Formatters.price(this, order.total)));

        btnChangeStatus.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        btnCancel.setVisibility(!isAdmin && Order.STATUS_NEW.equals(order.status) ? View.VISIBLE : View.GONE);
    }

    private void confirmCancel() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.action_cancel_order)
                .setMessage(R.string.dialog_cancel_order_message)
                .setNegativeButton(R.string.action_no, null)
                .setPositiveButton(R.string.action_yes, (d, w) -> setStatus(Order.STATUS_CANCELLED))
                .show();
    }

    private void chooseStatus() {
        if (order == null) return;
        String[] labels = new String[Order.ALL_STATUSES.length];
        int checked = 0;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = Formatters.statusLabel(this, Order.ALL_STATUSES[i]);
            if (Order.ALL_STATUSES[i].equals(order.status)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_change_status)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (!Order.ALL_STATUSES[which].equals(order.status)) {
                        setStatus(Order.ALL_STATUSES[which]);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void setStatus(String status) {
        repo.updateOrderStatus(orderId, status, ok -> {
            if (isFinishing()) return;
            Toast.makeText(this, Boolean.TRUE.equals(ok) ? R.string.status_updated : R.string.error_status_update,
                    Toast.LENGTH_SHORT).show();
            load();
        });
    }
}
