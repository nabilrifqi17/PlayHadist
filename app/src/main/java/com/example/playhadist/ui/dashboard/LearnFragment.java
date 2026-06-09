package com.example.playhadist.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.playhadist.adapter.CategoryAdapter;
import com.example.playhadist.databinding.FragmentLearnBinding;
import com.example.playhadist.model.Category;
import com.example.playhadist.repository.HadithRepository;
import com.example.playhadist.ui.selection.ChapterSelectionActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LearnFragment extends Fragment {

    private FragmentLearnBinding binding;
    private CategoryAdapter adapter;
    private HadithRepository hadithRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLearnBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        hadithRepository = new HadithRepository(requireActivity().getApplication());

        setupRecyclerView();
        loadCategories();
    }

    private void setupRecyclerView() {
        binding.rvCategoriesLearn.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CategoryAdapter(new ArrayList<>(), this::startActivityForStudy);
        binding.rvCategoriesLearn.setAdapter(adapter);
    }

    private void startActivityForStudy(Category category) {
        if (getActivity() == null) return;
        
        Intent intent = new Intent(getActivity(), ChapterSelectionActivity.class);
        intent.putExtra("TABLE_NAME", category.getTableName());
        intent.putExtra("KITAB_NAME", category.getName());
        intent.putExtra("IS_LEARN_MODE", true);
        startActivity(intent);
    }

    private void loadCategories() {
        android.util.Log.d("LearnFragment", "Loading categories...");
        hadithRepository.getCategories(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    android.util.Log.d("LearnFragment", "Loaded " + response.body().size() + " categories");
                    adapter.updateCategories(response.body());
                } else {
                    android.util.Log.e("LearnFragment", "Failed to load categories: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                android.util.Log.e("LearnFragment", "Error loading categories", t);
                if (isAdded()) {
                    Toast.makeText(getContext(), "Gagal memuat kategori: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
