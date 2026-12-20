package com.mftplus.controller;

import com.mftplus.model.bl.SellBl;
import com.mftplus.model.entity.Sell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class SellController implements Initializable {
    @FXML
    private TextField idText, customerIdText, productIdText, quantityText, totalPriceText, customerSearchText;

    @FXML
    private DatePicker sellDatePicker;

    @FXML
    private Button saveButton, editButton, removeButton, newButton;

    @FXML
    private TableView<Sell> sellTable;

    @FXML
    private TableColumn<Sell, Long> idColumn, customerIdColumn, productIdColumn;

    @FXML
    private TableColumn<Sell, Integer> quantityColumn;

    @FXML
    private TableColumn<Sell, Double> totalPriceColumn;

    @FXML
    private TableColumn<Sell, LocalDate> sellDateColumn;

    private final SellBl sellBl = new SellBl();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            resetForm();
        } catch (Exception e) {
            showError("Sell Load Error", e.getMessage());
        }

        newButton.setOnAction(event -> {
            try {
                resetForm();
            } catch (Exception e) {
                showError("Sell Reset Error", e.getMessage());
            }
        });

        saveButton.setOnAction(event -> {
            try {
                LocalDate date = (sellDatePicker.getValue() != null) ? sellDatePicker.getValue() : LocalDate.now();
                double totalPrice = totalPriceText.getText().trim().isEmpty()
                        ? 0.0
                        : Double.parseDouble(totalPriceText.getText().trim());
                save(
                        Long.valueOf(customerIdText.getText().trim()),
                        Long.valueOf(productIdText.getText().trim()),
                        Integer.parseInt(quantityText.getText().trim()),
                        totalPrice,
                        date
                );
                showInfo("Sell Saved");
                resetForm();
            } catch (NumberFormatException e) {
                showError("Input Error", "Please enter a valid number");
            } catch (Exception e) {
                showError("Sell Save Error", e.getMessage());
            }
        });

        editButton.setOnAction(event -> {
            try {
                if (idText.getText().trim().isEmpty()) {
                    return;
                }
                LocalDate date = (sellDatePicker.getValue() != null) ? sellDatePicker.getValue() : LocalDate.now();
                double totalPrice = totalPriceText.getText().trim().isEmpty()
                        ? 0.0
                        : Double.parseDouble(totalPriceText.getText().trim());
                update(
                        Long.valueOf(idText.getText().trim()),
                        Long.valueOf(customerIdText.getText().trim()),
                        Long.valueOf(productIdText.getText().trim()),
                        Integer.parseInt(quantityText.getText().trim()),
                        totalPrice,
                        date
                );
                showInfo("Sell Updated");
                resetForm();
            } catch (NumberFormatException e) {
                showError("Input Error", "Please enter a valid number");
            } catch (Exception e) {
                showError("Sell Update Error", e.getMessage());
            }
        });

        removeButton.setOnAction(event -> {
            try {
                if (idText.getText().trim().isEmpty()) {
                    return;
                }
                Alert askRemove = new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Are you sure?",
                        ButtonType.YES, ButtonType.NO
                );
                if (askRemove.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                    deleteById(Long.valueOf(idText.getText().trim()));
                    showInfo("Sell Removed");
                    resetForm();
                }
            } catch (Exception e) {
                showError("Sell Remove Error", e.getMessage());
            }
        });

        sellTable.setOnMouseClicked(event -> {
            Sell sell = sellTable.getSelectionModel().getSelectedItem();
            if (sell != null) {
                idText.setText(String.valueOf(sell.getId()));
                customerIdText.setText(String.valueOf(sell.getCustomerId()));
                productIdText.setText(String.valueOf(sell.getProductId()));
                quantityText.setText(String.valueOf(sell.getQuantity()));
                totalPriceText.setText(String.valueOf(sell.getTotalPrice()));
                sellDatePicker.setValue(sell.getSellDate());
            }
        });

        customerSearchText.textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                String text = newVal.trim();
                if (text.isEmpty()) {
                    showDataOnTable(findAll());
                } else {
                    showDataOnTable(findByCustomerId(Long.valueOf(text)));
                }
            } catch (NumberFormatException ignored) {
            } catch (Exception e) {
                showError("Sell Search Error", e.getMessage());
            }
        });
    }

    private void resetForm() throws Exception {
        idText.clear();
        customerIdText.clear();
        productIdText.clear();
        quantityText.clear();
        totalPriceText.clear();
        customerSearchText.clear();
        sellDatePicker.setValue(LocalDate.now());
        showDataOnTable(findAll());
    }

    private void save(Long customerId, Long productId, int quantity, double totalPrice, LocalDate sellDate) throws Exception {
        Sell sell = Sell.builder()
                .customerId(customerId)
                .productId(productId)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .sellDate(sellDate)
                .build();
        sellBl.save(sell);
    }

    private void update(Long id, Long customerId, Long productId, int quantity, double totalPrice, LocalDate sellDate) throws Exception {
        Sell sell = Sell.builder()
                .id(id)
                .customerId(customerId)
                .productId(productId)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .sellDate(sellDate)
                .build();
        sellBl.update(sell);
    }

    private void deleteById(Long id) throws Exception {
        sellBl.deleteById(id);
    }

    private List<Sell> findAll() throws Exception {
        return sellBl.findAll();
    }

    private List<Sell> findByCustomerId(Long customerId) throws Exception {
        return sellBl.findByCustomerId(customerId);
    }

    private void showDataOnTable(List<Sell> sellList) {
        ObservableList<Sell> sells = FXCollections.observableArrayList(sellList);
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        customerIdColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        productIdColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        sellDateColumn.setCellValueFactory(new PropertyValueFactory<>("sellDate"));
        sellTable.setItems(sells);
    }

    private void showError(String header, String message) {
        new Alert(Alert.AlertType.ERROR, header + " : \n" + message, ButtonType.OK).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).showAndWait();
    }
}