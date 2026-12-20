package com.mftplus.controller;

import com.mftplus.model.bl.ProductBl;
import com.mftplus.model.entity.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ProductController implements Initializable {
    @FXML
    private TextField idText, nameText, brandText, priceText, nameSearchText;

    @FXML
    private Button saveButton, editButton, removeButton, newButton;

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, Long> idColumn;

    @FXML
    private TableColumn<Product, String> nameColumn, brandColumn;

    @FXML
    private TableColumn<Product, Double> priceColumn;

    private final ProductBl productBl = new ProductBl();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            resetForm();
        } catch (Exception e) {
            showError("Product Load Error", e.getMessage());
        }

        newButton.setOnAction(event -> {
            try {
                resetForm();
            } catch (Exception e) {
                showError("Product Reset Error", e.getMessage());
            }
        });

        saveButton.setOnAction(event -> {
            try {
                save(nameText.getText(), brandText.getText(), Double.parseDouble(priceText.getText().trim()));
                showInfo("Product Saved");
                resetForm();
            } catch (NumberFormatException e) {
                showError("Input Error", "Please enter a valid number");
            } catch (Exception e) {
                showError("Product Save Error", e.getMessage());
            }
        });

        editButton.setOnAction(event -> {
            try {
                if (idText.getText().trim().isEmpty()) {
                    return;
                }
                update(
                        Long.valueOf(idText.getText().trim()),
                        nameText.getText(),
                        brandText.getText(),
                        Double.parseDouble(priceText.getText().trim())
                );
                showInfo("Product Updated");
                resetForm();
            } catch (NumberFormatException e) {
                showError("Input Error", "Please enter a valid number");
            } catch (Exception e) {
                showError("Product Update Error", e.getMessage());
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
                    showInfo("Product Removed");
                    resetForm();
                }
            } catch (Exception e) {
                showError("Product Remove Error", e.getMessage());
            }
        });

        productTable.setOnMouseClicked(event -> {
            Product product = productTable.getSelectionModel().getSelectedItem();
            if (product != null) {
                idText.setText(String.valueOf(product.getId()));
                nameText.setText(product.getName());
                brandText.setText(product.getBrand());
                priceText.setText(String.valueOf(product.getPrice()));
            }
        });

        nameSearchText.textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                showDataOnTable(findByNameLike(newVal));
            } catch (Exception e) {
                showError("Product Search Error", e.getMessage());
            }
        });
    }

    private void resetForm() throws Exception {
        idText.clear();
        nameText.clear();
        brandText.clear();
        priceText.clear();
        nameSearchText.clear();
        showDataOnTable(findAll());
    }

    private void save(String name, String brand, double price) throws Exception {
        Product product = Product.builder()
                .name(name)
                .brand(brand)
                .price(price)
                .build();
        productBl.save(product);
    }

    private void update(Long id, String name, String brand, double price) throws Exception {
        Product product = Product.builder()
                .id(id)
                .name(name)
                .brand(brand)
                .price(price)
                .build();
        productBl.update(product);
    }

    private void deleteById(Long id) throws Exception {
        productBl.deleteById(id);
    }

    private List<Product> findAll() throws Exception {
        return productBl.findAll();
    }

    private List<Product> findByNameLike(String name) throws Exception {
        return productBl.findByNameLike(name);
    }

    private void showDataOnTable(List<Product> productList) {
        ObservableList<Product> products = FXCollections.observableArrayList(productList);
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        brandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        productTable.setItems(products);
    }

    private void showError(String header, String message) {
        new Alert(Alert.AlertType.ERROR, header + " : \n" + message, ButtonType.OK).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).showAndWait();
    }
}