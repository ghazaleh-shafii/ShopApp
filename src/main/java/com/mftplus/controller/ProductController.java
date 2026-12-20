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
            new Alert(Alert.AlertType.ERROR, "Product Load Error : \n" + e.getMessage(), ButtonType.OK).showAndWait();
        }

        newButton.setOnAction(event -> {
            try {
                resetForm();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Product Reset Error : \n" + e.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        saveButton.setOnAction(event -> {
            try {
                save(nameText.getText(), brandText.getText(), Double.parseDouble(priceText.getText().trim()));
                new Alert(Alert.AlertType.INFORMATION, "Product Saved", ButtonType.OK).showAndWait();
                resetForm();
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Please enter a valid number", ButtonType.OK).showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Product Save Error : \n" + e.getMessage(), ButtonType.OK).showAndWait();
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
                new Alert(Alert.AlertType.INFORMATION, "Product Updated", ButtonType.OK).showAndWait();
                resetForm();
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Please enter a valid number", ButtonType.OK).showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Product Update Error : \n" + e.getMessage(), ButtonType.OK).showAndWait();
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
                    new Alert(Alert.AlertType.INFORMATION, "Product Removed", ButtonType.OK).showAndWait();
                    resetForm();
                }
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Product Remove Error : \n" + e.getMessage(), ButtonType.OK).showAndWait();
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

        nameSearchText.setOnKeyTyped(event -> {
            try {
                showDataOnTable(findByNameLike(nameSearchText.getText()));
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Product Search Error : \n" + e.getMessage(), ButtonType.OK).showAndWait();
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
}