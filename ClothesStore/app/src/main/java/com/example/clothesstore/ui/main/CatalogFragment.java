package com.example.clothesstore.ui.main;

import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.Category;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.ui.product.ProductAdapter;
import com.example.clothesstore.ui.product.ProductDetailActivity;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Каталог: вкладки по полу (TabLayout), фильтр по категории (Spinner)
 * и сетка товаров (RecyclerView).
 */
public class CatalogFragment extends Fragment implements ProductAdapter.Listener {

    private static final String STATE_CATEGORY_ID = "category_id";
    private static final String STATE_TAB = "gender_tab";
    private static final String STATE_LIST = "list_state";

    /** Вкладки: Все / Женское / Мужское / Детское. */
    private static final String[] TAB_GENDERS = {null, Product.GENDER_WOMEN, Product.GENDER_MEN, Product.GENDER_KIDS};
    private static final int[] TAB_TITLES = {R.string.tab_all, R.string.tab_women, R.string.tab_men, R.string.tab_kids};

    private TabLayout tabs;
    private Spinner spinner;
    private RecyclerView recycler;
    private TextView tvEmpty;
    private ProgressBar progress;
    private ProductAdapter adapter;
    private ArrayAdapter<Category> spinnerAdapter;
    private final List<Category> categories = new ArrayList<>();
    private long selectedCategoryId = 0;
    private int selectedTab = 0;
    private Parcelable pendingListState;
    private StoreRepository repo;
    /** Номер запроса — чтобы не показать устаревший результат при быстром переключении фильтров. */
    private int requestSeq = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = StoreRepository.getInstance(requireContext());
        tabs = view.findViewById(R.id.tab_gender);
        spinner = view.findViewById(R.id.spinner_category);
        recycler = view.findViewById(R.id.rv_products);
        tvEmpty = view.findViewById(R.id.tv_empty);
        progress = view.findViewById(R.id.progress);

        if (savedInstanceState != null) {
            selectedCategoryId = savedInstanceState.getLong(STATE_CATEGORY_ID);
            selectedTab = savedInstanceState.getInt(STATE_TAB, 0);
            pendingListState = savedInstanceState.getParcelable(STATE_LIST);
        }

        for (int i = 0; i < TAB_TITLES.length; i++) {
            tabs.addTab(tabs.newTab().setText(TAB_TITLES[i]), i == selectedTab);
        }
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition();
                loadProducts();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        int span = getResources().getInteger(R.integer.catalog_span_count);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), span));
        adapter = new ProductAdapter(this);
        recycler.setAdapter(adapter);

        spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                long newId = categories.get(position).id;
                if (newId != selectedCategoryId) {
                    selectedCategoryId = newId;
                    loadProducts();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
        loadProducts();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_CATEGORY_ID, selectedCategoryId);
        outState.putInt(STATE_TAB, selectedTab);
        if (recycler != null && recycler.getLayoutManager() != null) {
            outState.putParcelable(STATE_LIST, recycler.getLayoutManager().onSaveInstanceState());
        }
    }

    private void loadCategories() {
        repo.getCategories(list -> {
            if (!isAdded() || list == null) return;
            categories.clear();
            categories.add(new Category(0, getString(R.string.all_categories)));
            categories.addAll(list);
            spinnerAdapter.notifyDataSetChanged();
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).id == selectedCategoryId) {
                    spinner.setSelection(i, false);
                    break;
                }
            }
        });
    }

    private void loadProducts() {
        final int seq = ++requestSeq;
        progress.setVisibility(View.VISIBLE);
        repo.getProducts(selectedCategoryId, TAB_GENDERS[selectedTab], null, list -> {
            if (!isAdded() || seq != requestSeq) return;
            progress.setVisibility(View.GONE);
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            if (pendingListState != null && recycler.getLayoutManager() != null) {
                recycler.getLayoutManager().onRestoreInstanceState(pendingListState);
                pendingListState = null;
            }
        });
    }

    @Override
    public void onProductClick(Product product) {
        startActivity(ProductDetailActivity.newIntent(requireContext(), product.id));
    }
}
