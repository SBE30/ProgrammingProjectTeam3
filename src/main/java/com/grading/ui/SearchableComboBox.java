package com.grading.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;

public class SearchableComboBox {

    private static final String LISTENER_KEY = "searchable_text_listener";
    private static final String MASTER_KEY = "searchable_master_list";

    @SuppressWarnings("unchecked")
    public static <T> void bind(ComboBox<T> comboBox, List<T> items, Function<T, String> labelFn) {
        ObservableList<T> master = (ObservableList<T>) comboBox.getProperties().get(MASTER_KEY);
        if (master != null) {
            master.setAll(items);
            return;
        }

        master = FXCollections.observableArrayList(items);
        FilteredList<T> filtered = new FilteredList<>(master, p -> true);
        comboBox.getProperties().put(MASTER_KEY, master);

        comboBox.setEditable(true);
        comboBox.setVisibleRowCount(10);

        final ObservableList<T> finalMaster = master;
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : labelFn.apply(item);
            }

            @Override
            public T fromString(String text) {
                if (text == null || text.isBlank()) return null;
                for (T item : finalMaster) {
                    if (labelFn.apply(item).equalsIgnoreCase(text.trim())) {
                        return item;
                    }
                }
                return null;
            }
        });

        comboBox.setItems(filtered);

        // Remove any previous listener if re-bound
        ChangeListener<String> old = (ChangeListener<String>) comboBox.getProperties().get(LISTENER_KEY);
        if (old != null) {
            comboBox.getEditor().textProperty().removeListener(old);
        }

        ChangeListener<String> listener = (obs, oldVal, newVal) -> {
            T selected = comboBox.getSelectionModel().getSelectedItem();
            if (selected != null && labelFn.apply(selected).equals(newVal)) {
                return;
            }
            Platform.runLater(() -> {
                String q = (newVal == null) ? "" : newVal.trim().toLowerCase();
                filtered.setPredicate(item -> q.isEmpty() || labelFn.apply(item).toLowerCase().contains(q));
                if (!filtered.isEmpty() && comboBox.isFocused()) {
                    comboBox.show();
                }
            });
        };

        comboBox.getEditor().textProperty().addListener(listener);
        comboBox.getProperties().put(LISTENER_KEY, listener);

        // Reset filter when dropdown closes after selection
        comboBox.setOnHidden(e -> {
            T sel = comboBox.getSelectionModel().getSelectedItem();
            if (sel != null) {
                comboBox.setValue(sel);
            }
        });
    }

    @SuppressWarnings("unchecked")
    public static <T> T getSelected(ComboBox<T> comboBox) {
        T val = comboBox.getValue();
        if (val != null) return val;
        String text = comboBox.getEditor().getText();
        if (text != null && !text.isBlank() && comboBox.getConverter() != null) {
            return comboBox.getConverter().fromString(text);
        }
        return null;
    }

    public static <T> List<T> filterList(List<T> source, String query, Function<T, String> textFn) {
        if (query == null || query.isBlank()) {
            return new ArrayList<>(source);
        }
        String q = query.trim().toLowerCase();
        List<T> result = new ArrayList<>();
        for (T item : source) {
            String hay = textFn.apply(item);
            if (hay != null && hay.toLowerCase().contains(q)) {
                result.add(item);
            }
        }
        return result;
    }
}
