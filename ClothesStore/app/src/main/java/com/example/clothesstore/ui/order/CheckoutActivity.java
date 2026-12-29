package com.example.clothesstore.ui.order;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.CartItem;
import com.example.clothesstore.model.Order;
import com.example.clothesstore.ui.common.BaseActivity;
import com.example.clothesstore.util.Formatters;
import com.example.clothesstore.util.SessionManager;
import com.example.clothesstore.util.Validators;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Оформление заказа: адрес, телефон, дата и время доставки (DatePicker/TimePicker), комментарий. */
public class CheckoutActivity extends BaseActivity {

    private static final int DELIVERY_FROM_HOUR = 9;
    private static final int DELIVERY_TO_HOUR = 21;

    private TextInputEditText etAddress, etPhone, etDate, etTime, etComment;
    private TextView tvSummary, tvTotal;
    private Button btnPlaceOrder;
    private StoreRepository repo;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        setupActionBar(R.string.title_checkout);
        repo = StoreRepository.getInstance(this);
        session = new SessionManager(this);

        etAddress = findViewById(R.id.et_address);
        etPhone = findViewById(R.id.et_phone);
        etDate = findViewById(R.id.et_date);
        etTime = findViewById(R.id.et_time);
        etComment = findViewById(R.id.et_comment);
        tvSummary = findViewById(R.id.tv_summary);
        tvTotal = findViewById(R.id.tv_total);
        btnPlaceOrder = findViewById(R.id.btn_place_order);

        etDate.setOnClickListener(v -> pickDate());
        etTime.setOnClickListener(v -> pickTime());
        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        loadCart();
        if (savedInstanceState == null) prefillFromProfile();
    }

    private void loadCart() {
        repo.getCart(session.getUserId(), items -> {
            if (isFinishing()) return;
            if (items == null || items.isEmpty()) {
                Toast.makeText(this, R.string.cart_empty, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            bindSummary(items);
        });
    }

    private void bindSummary(List<CartItem> items) {
        StringBuilder sb = new StringBuilder();
        double total = 0;
        for (CartItem i : items) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(getString(R.string.checkout_line_format, i.productName, i.size, i.quantity,
                    Formatters.price(this, i.getSum())));
            total += i.getSum();
        }
        tvSummary.setText(sb);
        tvTotal.setText(getString(R.string.total_format, Formatters.price(this, total)));
    }

    private void prefillFromProfile() {
        repo.getUser(session.getUserId(), user -> {
            if (isFinishing() || user == null) return;
            if (TextUtils.isEmpty(Validators.text(etAddress)) && user.address != null) etAddress.setText(user.address);
            if (TextUtils.isEmpty(Validators.text(etPhone)) && user.phone != null) etPhone.setText(user.phone);
        });
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) ->
                etDate.setText(String.format(Locale.ROOT, "%02d.%02d.%04d", day, month + 1, year)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        // Доставка — не раньше завтрашнего дня и не позже чем через 30 дней
        Calendar min = Calendar.getInstance();
        min.add(Calendar.DAY_OF_MONTH, 1);
        Calendar max = Calendar.getInstance();
        max.add(Calendar.DAY_OF_MONTH, 30);
        dialog.getDatePicker().setMinDate(min.getTimeInMillis());
        dialog.getDatePicker().setMaxDate(max.getTimeInMillis());
        dialog.show();
    }

    private void pickTime() {
        new TimePickerDialog(this, (view, hour, minute) -> {
            if (hour < DELIVERY_FROM_HOUR || hour >= DELIVERY_TO_HOUR) {
                Validators.showError(etTime, getString(R.string.error_time_range, DELIVERY_FROM_HOUR, DELIVERY_TO_HOUR));
                return;
            }
            Validators.clearError(etTime);
            etTime.setText(String.format(Locale.ROOT, "%02d:%02d", hour, minute));
        }, 12, 0, true).show();
    }

    private boolean validate() {
        boolean ok = Validators.required(etTime, getString(R.string.error_choose_time));
        ok = Validators.required(etDate, getString(R.string.error_choose_date)) && ok;
        String phone = Validators.text(etPhone);
        if (phone.isEmpty() || !Patterns.PHONE.matcher(phone).matches()) {
            Validators.showError(etPhone, getString(R.string.error_phone));
            ok = false;
        } else {
            Validators.clearError(etPhone);
        }
        ok = Validators.required(etAddress, getString(R.string.error_required)) && ok;
        return ok;
    }

    private void placeOrder() {
        if (!validate()) return;
        Order order = new Order();
        order.userId = session.getUserId();
        order.address = Validators.text(etAddress);
        order.phone = Validators.text(etPhone);
        order.deliveryDate = Validators.text(etDate);
        order.deliveryTime = Validators.text(etTime);
        order.comment = Validators.text(etComment);

        btnPlaceOrder.setEnabled(false);
        repo.placeOrder(order, id -> {
            if (isFinishing()) return;
            btnPlaceOrder.setEnabled(true);
            long result = id == null ? StoreRepository.ORDER_ERROR_DB : id;
            if (result == StoreRepository.ORDER_ERROR_NO_STOCK) {
                Toast.makeText(this, R.string.error_order_no_stock, Toast.LENGTH_LONG).show();
                loadCart();
            } else if (result == StoreRepository.ORDER_ERROR_EMPTY_CART) {
                Toast.makeText(this, R.string.cart_empty, Toast.LENGTH_SHORT).show();
                finish();
            } else if (result < 0) {
                Toast.makeText(this, R.string.error_save, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, getString(R.string.order_placed_format, result), Toast.LENGTH_LONG).show();
                startActivity(OrderDetailActivity.newIntent(this, result)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            }
        });
    }
}
