package com.example.diyproject.ui.storage;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.diyproject.service.classes.Material;

import java.util.ArrayList;
import java.util.List;

public class StorageViewModel extends ViewModel {
    private final MutableLiveData<List<Material>> materials = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<Material>> getMaterials() {
        return materials;
    }

    public void addMaterial(Material item) {
        List<Material> current = materials.getValue();
        if (current == null) current = new ArrayList<>();
        current.add(item);
        materials.setValue(new ArrayList<>(current));
    }

    public void updateMaterial(int position, Material item) {
        List<Material> current = materials.getValue();
        if (current != null && position >= 0 && position < current.size()) {
            current.set(position, item);
            materials.setValue(new ArrayList<>(current));
        }
    }

    public void setMaterials(List<Material> items) {
        materials.setValue(new ArrayList<>(items));
    }
}
