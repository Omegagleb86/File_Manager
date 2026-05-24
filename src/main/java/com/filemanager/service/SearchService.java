package com.filemanager.service;

import com.filemanager.model.FileTableModel;

import java.util.List;

public class SearchService {

    public List<FileTableModel> filterByName(List<FileTableModel> source, String query) {
        if (source == null) {
            return List.of();
        }

        if (query == null || query.isBlank()) {
            return source;
        }

        String normalizedQuery = query.trim().toLowerCase();
        return source.stream()
                .filter(item -> item.getName().toLowerCase().contains(normalizedQuery))
                .toList();
    }
}
