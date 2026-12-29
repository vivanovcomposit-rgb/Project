package com.example.clothesstore.ui.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.Category;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.model.ProductSize;
import com.example.clothesstore.ui.common.BaseActivity;
import com.example.clothesstore.util.Formatters;
import com.example.clothesstore.util.SizeParser;
import com.example.clothesstore.util.Validators;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/** Форма добавления/редактирования товара с размерной сеткой (панель администратора). */
public class ProductEditActivity extends BaseActivity {

    private static final String EXTRA_PRODUCT_ID = "product_id";
    private static final String STATE_CATEGORY_ID = "category_id";
    private static final String STATE_LOADED = "loaded";

    private long productId;
    /** Категория, которую нужно выбрать в Spinner после загрузки списка. */
    private long pendingCategoryId;
    /** Поля уже заполнены (из БД или восстановлены после поворота). */
    private boolean loaded;

    private TextInputEditText etName, etBrand, etColor, etMaterial, etPrice, etSizes, etDescription;
    private Spinner spinnerCategory, spinnerGender;
    private Button btnSave;
    private final List<Category> categories = new ArrayList<>();
    private ArrayAdapter<Category> categoryAdapter;
    private StoreRepository repo;

    /** @param productId 0 — создание нового товара */
    public static Intent newIntent(Context context, long productId) {
        return new Intent(context, ProductEditActivity.class).putExtra(EXTRA_PRODUCT_ID, productId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_edit);
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, 0);
        setupActionBar(productId == 0 ? R.string.title_product_add : R.string.title_product_edit);
        repo = StoreRepository.getInstance(this);

        etName = findViewById(R.id.et_name);
        etBrand = findViewById(R.id.et_brand);
        etColor = findViewById(R.id.et_color);
        etMaterial = findViewById(R.id.et_material);
        etPrice = findViewById(R.id.et_price);
        etSizes = findViewById(R.id.et_sizes);
        etDescription = findViewById(R.id.et_description);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerGender = findViewById(R.id.spinner_gender);
        btnSave = findViewById(R.id.btn_save);

        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        List<String> genderLabels = new ArrayList<>();
        for (String g : Product.ALL_GENDERS) genderLabels.add(Formatters.genderLabel(this, g));
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genderLabels);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        if (savedInstanceState != null) {
            pendingCategoryId = savedInstanceState.getLong(STATE_CATEGORY_ID);
            loaded = savedInstanceState.getBoolean(STATE_LOADED);
        } else if (productId == 0) {
            etSizes.setText(R.string.default_sizes);
        }
        btnSave.setOnClickListener(v -> save());
        loadCategories();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Category selected = (Category) spinnerCategory.getSelectedItem();
        outState.putLong(STATE_CATEGORY_ID, selected != null ? selected.id : pendingCategoryId);
        outState.putBoolean(STATE_LOADED, loaded);
    }

    private void loadCategories() {
        repo.getCategories(list -> {
            if (isFinishing() || list == null) return;
            categories.clear();
            categories.addAll(list);
            categoryAdapter.notifyDataSetChanged();
            if (categories.isEmpty()) {
                Toast.makeText(this, R.string.error_no_categories, Toast.LENGTH_LONG).show();
                btnSave.setEnabled(false);
                return;
            }
            if (productId != 0 && !loaded) {
                loadProduct();
            } else {
                selectCategory(pendingCategoryId);
            }
        });
    }

    private void loadProduct() {
        repo.getProduct(productId, p -> {
            if (isFinishing()) return;
            if (p == null) {
                finish();
                return;
            }
            etName.setText(p.name);
            etBrand.setText(p.brand);
            etColor.setText(p.color);
            etMaterial.setText(p.material);
            etPrice.setText(String.valueOf((long) p.price));
            etSizes.setText(SizeParser.format(p.sizes));
            etDescription.setText(p.description);
            selectCategory(p.categoryId);
            for (int i = 0; i < Product.ALL_GENDERS.length; i++) {
                if (Product.ALL_GENDERS[i].equals(p.gender)) spinnerGender.setSelection(i);
            }
            loaded = true;
        });
    }

    private void selectCategory(long categoryId) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == categoryId) {
                spinnerCategory.setSelection(i);
                return;
            }
        }
    }

    private void save() {
        boolean ok = true;
        double price = 0;
        List<ProductSize> sizes = SizeParser.parse(Validators.text(etSizes));
        if (sizes == null) {
            Validators.showError(etSizes, getString(R.string.error_sizes));
            ok = false;
        } else {
            Validators.clearError(etSizes);
        }
        try {
            price = Double.parseDouble(Validators.text(etPrice).replace(',', '.'));
            if (price <= 0) throw new NumberFormatException();
            Validators.clearError(etPrice);
        } catch (NumberFormatException e) {
            Validators.showError(etPrice, getString(R.string.error_price));
            ok = false;
        }
        if (!Validators.required(etName, getString(R.string.error_required))) ok = false;
        Category category = (Category) spinnerCategory.getSelectedItem();
        if (category == null) {
            Toast.makeText(this, R.string.error_no_categories, Toast.LENGTH_SHORT).show();
            ok = false;
        }
        if (!ok) return;

        Product p = new Product();
        p.id = productId;
        p.name = Validators.text(etName);
        p.brand = Validators.text(etBrand);
        p.color = Validators.text(etColor);
        p.material = Validators.text(etMaterial);
        p.description = Validators.text(etDescription);
        p.gender = Product.ALL_GENDERS[Math.max(0, spinnerGender.getSelectedItemPosition())];
        p.price = price;
        p.categoryId = category.id;
        p.sizes = sizes;

        btnSave.setEnabled(false);
        repo.saveProduct(p, id -> {
            if (isFinishing()) return;
            btnSave.setEnabled(true);
            if (id == null || id <= 0) {
                Toast.makeText(this, R.string.error_save, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, R.string.product_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
