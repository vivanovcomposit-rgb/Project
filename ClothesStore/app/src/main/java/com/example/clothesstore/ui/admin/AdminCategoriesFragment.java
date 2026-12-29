package com.example.clothesstore.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.Category;
import com.example.clothesstore.util.Validators;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

/** Вкладка «Категории»: справочник категорий (добавление, переименование, удаление). */
public class AdminCategoriesFragment extends Fragment implements CategoryAdapter.Listener {

    private CategoryAdapter adapter;
    private TextView tvEmpty;
    private FloatingActionButton fab;
    private StoreRepository repo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = StoreRepository.getInstance(requireContext());
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvEmpty.setText(R.string.empty_categories);
        RecyclerView rv = view.findViewById(R.id.rv_list);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CategoryAdapter(this);
        rv.setAdapter(adapter);
        fab = view.findViewById(R.id.fab_add);
        fab.setContentDescription(getString(R.string.dialog_category_add));
        fab.setOnClickListener(v -> showDialog(null));
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        repo.getCategories(list -> {
            if (!isAdded()) return;
            adapter.submit(list);
            tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        });
    }

    /** @param category null — создание новой категории */
    private void showDialog(@Nullable Category category) {
        View content = getLayoutInflater().inflate(R.layout.dialog_category, null);
        TextInputEditText etName = content.findViewById(R.id.et_name);
        if (category != null) etName.setText(category.name);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(category == null ? R.string.dialog_category_add : R.string.dialog_category_edit)
                .setView(content)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, null)
                .create();
        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(v -> {
                if (!Validators.required(etName, getString(R.string.error_required))) return;
                String name = Validators.text(etName);
                if (category == null) {
                    repo.addCategory(name, id -> {
                        if (!isAdded()) return;
                        if (id != null && id > 0) {
                            dialog.dismiss();
                            load();
                        } else {
                            Validators.showError(etName, getString(R.string.error_category_exists));
                        }
                    });
                } else {
                    repo.renameCategory(category.id, name, ok -> {
                        if (!isAdded()) return;
                        if (Boolean.TRUE.equals(ok)) {
                            dialog.dismiss();
                            load();
                        } else {
                            Validators.showError(etName, getString(R.string.error_category_exists));
                        }
                    });
                }
            });
        });
        dialog.show();
    }

    @Override
    public void onEdit(Category category) {
        showDialog(category);
    }

    @Override
    public void onDelete(Category category, int position) {
        repo.deleteCategory(category.id, ok -> {
            if (!isAdded()) return;
            if (Boolean.TRUE.equals(ok)) {
                adapter.removeAt(position);
                tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                Snackbar.make(requireView(), getString(R.string.category_deleted_format, category.name),
                        Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            } else {
                Snackbar.make(requireView(), R.string.error_category_not_empty, Snackbar.LENGTH_LONG)
                        .setAnchorView(fab).show();
            }
        });
    }
}
