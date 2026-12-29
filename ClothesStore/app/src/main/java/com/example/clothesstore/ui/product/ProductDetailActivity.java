package com.example.clothesstore.ui.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.model.ProductSize;
import com.example.clothesstore.ui.common.BaseActivity;
import com.example.clothesstore.util.CategoryIcons;
import com.example.clothesstore.util.Formatters;
import com.example.clothesstore.util.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/**
 * Экран товара: описание, выбор размера (ChipGroup), количество, добавление в корзину;
 * для администратора — правка и удаление.
 */
public class ProductDetailActivity extends BaseActivity {

    public static final String EXTRA_PRODUCT_ID = "product_id";
    private static final String STATE_QUANTITY = "quantity";
    private static final String STATE_SIZE_ID = "size_id";

    private long productId;
    private Product product;
    private ProductSize selectedSize;
    private long restoredSizeId;
    private int quantity = 1;

    private ImageView ivImage;
    private TextView tvName, tvBrand, tvCategory, tvPrice, tvStock, tvColor, tvMaterial, tvDescription, tvQuantity;
    private ChipGroup chipSizes;
    private ImageButton btnMinus, btnPlus;
    private Button btnAddToCart;
    private View adminPanel;
    private StoreRepository repo;
    private SessionManager session;

    public static Intent newIntent(Context context, long productId) {
        return new Intent(context, ProductDetailActivity.class).putExtra(EXTRA_PRODUCT_ID, productId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        setupActionBar(R.string.title_product);

        repo = StoreRepository.getInstance(this);
        session = new SessionManager(this);
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, 0);
        if (savedInstanceState != null) {
            quantity = savedInstanceState.getInt(STATE_QUANTITY, 1);
            restoredSizeId = savedInstanceState.getLong(STATE_SIZE_ID);
        }

        ivImage = findViewById(R.id.iv_image);
        tvName = findViewById(R.id.tv_name);
        tvBrand = findViewById(R.id.tv_brand);
        tvCategory = findViewById(R.id.tv_category);
        tvPrice = findViewById(R.id.tv_price);
        tvStock = findViewById(R.id.tv_stock);
        tvColor = findViewById(R.id.tv_color);
        tvMaterial = findViewById(R.id.tv_material);
        tvDescription = findViewById(R.id.tv_description);
        tvQuantity = findViewById(R.id.tv_quantity);
        chipSizes = findViewById(R.id.chip_sizes);
        btnMinus = findViewById(R.id.btn_minus);
        btnPlus = findViewById(R.id.btn_plus);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
        adminPanel = findViewById(R.id.admin_panel);

        adminPanel.setVisibility(session.isAdmin() ? View.VISIBLE : View.GONE);
        btnMinus.setOnClickListener(v -> changeQuantity(-1));
        btnPlus.setOnClickListener(v -> changeQuantity(1));
        btnAddToCart.setOnClickListener(v -> addToCart());
        findViewById(R.id.btn_edit).setOnClickListener(v ->
                startActivity(ProductEditActivity.newIntent(this, productId)));
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());
        chipSizes.setOnCheckedStateChangeListener((group, checkedIds) -> {
            selectedSize = null;
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) selectedSize = (ProductSize) chip.getTag();
            }
            if (selectedSize != null && quantity > selectedSize.stock) quantity = Math.max(1, selectedSize.stock);
            updateSizeState();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_QUANTITY, quantity);
        outState.putLong(STATE_SIZE_ID, selectedSize != null ? selectedSize.id : restoredSizeId);
    }

    private void load() {
        repo.getProduct(productId, p -> {
            if (isFinishing()) return;
            if (p == null) {
                Toast.makeText(this, R.string.error_product_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            if (selectedSize != null) restoredSizeId = selectedSize.id;
            product = p;
            bind();
        });
    }

    private void bind() {
        setActionBarTitle(product.name);
        ivImage.setImageResource(CategoryIcons.forCategory(product.categoryName));
        tvName.setText(product.name);
        tvBrand.setText(product.brand);
        tvCategory.setText(getString(R.string.category_gender_format, product.categoryName,
                Formatters.genderLabel(this, product.gender)));
        tvPrice.setText(Formatters.price(this, product.price));
        tvColor.setText(TextUtils.isEmpty(product.color) ? getString(R.string.not_specified) : product.color);
        tvMaterial.setText(TextUtils.isEmpty(product.material) ? getString(R.string.not_specified) : product.material);
        tvDescription.setText(product.description);
        bindSizes(product.sizes);
    }

    /** Создаёт чипы размеров; размеры без остатка недоступны для выбора. */
    private void bindSizes(List<ProductSize> sizes) {
        chipSizes.removeAllViews();
        selectedSize = null;
        Chip toCheck = null;
        for (ProductSize s : sizes) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_size_chip, chipSizes, false);
            chip.setId(View.generateViewId());
            chip.setText(s.size);
            chip.setTag(s);
            chip.setEnabled(s.stock > 0);
            chipSizes.addView(chip);
            if (s.stock > 0 && (s.id == restoredSizeId || (toCheck == null && sizes.size() == 1))) {
                toCheck = chip;
            }
        }
        if (toCheck != null) {
            chipSizes.check(toCheck.getId());
        } else {
            updateSizeState();
        }
    }

    private void updateSizeState() {
        if (product == null) return;
        if (product.totalStock <= 0) {
            tvStock.setText(R.string.out_of_stock);
            tvStock.setTextColor(ContextCompat.getColor(this, R.color.stock_out));
        } else if (selectedSize == null) {
            tvStock.setText(R.string.choose_size_hint);
            tvStock.setTextColor(ContextCompat.getColor(this, R.color.hint_text));
        } else {
            tvStock.setText(getString(R.string.size_stock_format, selectedSize.size, selectedSize.stock));
            tvStock.setTextColor(ContextCompat.getColor(this, R.color.stock_ok));
        }
        btnAddToCart.setEnabled(product.totalStock > 0);
        updateQuantity();
    }

    private void changeQuantity(int delta) {
        if (selectedSize == null) {
            Toast.makeText(this, R.string.error_choose_size, Toast.LENGTH_SHORT).show();
            return;
        }
        int newValue = quantity + delta;
        if (newValue < 1) return;
        if (newValue > selectedSize.stock) {
            Toast.makeText(this, getString(R.string.error_stock_limit, selectedSize.stock), Toast.LENGTH_SHORT).show();
            return;
        }
        quantity = newValue;
        updateQuantity();
    }

    private void updateQuantity() {
        tvQuantity.setText(String.valueOf(quantity));
        boolean canDecrease = quantity > 1;
        boolean canIncrease = selectedSize != null && quantity < selectedSize.stock;
        btnMinus.setEnabled(canDecrease);
        btnMinus.setAlpha(canDecrease ? 1f : 0.35f);
        btnPlus.setEnabled(canIncrease);
        btnPlus.setAlpha(canIncrease ? 1f : 0.35f);
    }

    private void addToCart() {
        if (product == null) return;
        if (selectedSize == null) {
            Toast.makeText(this, R.string.error_choose_size, Toast.LENGTH_SHORT).show();
            return;
        }
        final ProductSize size = selectedSize;
        repo.addToCart(session.getUserId(), size.id, quantity, ok -> {
            if (isFinishing()) return;
            Toast.makeText(this, Boolean.TRUE.equals(ok)
                    ? getString(R.string.added_to_cart_format, product.name, size.size, quantity)
                    : getString(R.string.error_stock_limit, size.stock), Toast.LENGTH_SHORT).show();
        });
    }

    private void confirmDelete() {
        if (product == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_product_message, product.name))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repo.deleteProduct(product.id, ok -> {
                            if (isFinishing()) return;
                            Toast.makeText(this, R.string.product_deleted, Toast.LENGTH_SHORT).show();
                            finish();
                        }))
                .show();
    }
}
