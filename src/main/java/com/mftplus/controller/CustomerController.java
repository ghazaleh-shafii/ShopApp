package com.mftplus.controller;

import com.mftplus.model.bl.CustomerBl;
import com.mftplus.model.entity.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {
    @FXML
    private TextField idText, nameText, familyText, phoneText, emailText, familySearchText;

    @FXML
    private Button saveButton, editButton, removeButton, newButton;

    @FXML
    private TableView<Customer> customerTable;

    @FXML
    private TableColumn<Customer, Long> idColumn;

    @FXML
    private TableColumn<Customer, String> nameColumn, familyColumn, phoneColumn, emailColumn;

    private final CustomerBl customerBl = new CustomerBl();
    private boolean resetting = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            resetForm();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Load Error : \n" + e.getMessage(), ButtonType.OK);
            alert.show();
        }

        newButton.setOnAction((event) -> {
            try {
                resetForm();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Reset Error : \n" + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        });

        saveButton.setOnAction((event) -> {
            try {
                save(nameText.getText(), familyText.getText(), phoneText.getText(), emailText.getText());
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Customer Saved", ButtonType.OK);
                alert.show();
                resetForm();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Save Error : \n" + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        });

        editButton.setOnAction((event) -> {
            try {
                if (idText.getText().trim().isEmpty()) {
                    return;
                }
                update(
                        Long.valueOf(idText.getText().trim()),
                        nameText.getText(),
                        familyText.getText(),
                        phoneText.getText(),
                        emailText.getText()
                );
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Customer Updated", ButtonType.OK);
                alert.show();
                resetForm();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Update Error : \n" + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        });

        removeButton.setOnAction((event) -> {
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
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Customer Removed", ButtonType.OK);
                    alert.show();
                    resetForm();
                }
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Remove Error : \n" + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        });

        customerTable.setOnMouseClicked((event) -> {
            try {
                Customer customer = customerTable.getSelectionModel().getSelectedItem();
                if (customer != null) {
                    idText.setText(String.valueOf(customer.getId()));
                    nameText.setText(customer.getName());
                    familyText.setText(customer.getFamily());
                    phoneText.setText(customer.getPhone());
                    emailText.setText(customer.getEmail());
                }
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Show Error : \n" + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        });

        familySearchText.setOnKeyTyped(event -> {
            if (resetting) {
                return;
            }
            try {
                showDataOnTable(findByFamily(familySearchText.getText()));
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Customer Search Error : \n" + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        });
    }

    private void resetForm() throws Exception {
        resetting = true;
        try {
            idText.clear();
            nameText.clear();
            familyText.clear();
            phoneText.clear();
            emailText.clear();
            familySearchText.clear();
            showDataOnTable(findAll());
        } finally {
            resetting = false;
        }
    }

    private void save(String name, String family, String phone, String email) throws Exception {
        Customer customer = Customer.builder()
                .name(name)
                .family(family)
                .phone(phone)
                .email(email)
                .build();
        customerBl.save(customer);
    }

    private void update(Long id, String name, String family, String phone, String email) throws Exception {
        Customer customer = Customer.builder()
                .id(id)
                .name(name)
                .family(family)
                .phone(phone)
                .email(email)
                .build();
        customerBl.update(customer);
    }

    private void deleteById(Long id) throws Exception {
        customerBl.deleteById(id);
    }

    private List<Customer> findAll() throws Exception {
        return customerBl.findAll();
    }

    private List<Customer> findByFamily(String family) throws Exception {
        return customerBl.findByFamily(family);
    }

    private void showDataOnTable(List<Customer> customerList) {
        ObservableList<Customer> customers = FXCollections.observableList(customerList);
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        familyColumn.setCellValueFactory(new PropertyValueFactory<>("family"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        customerTable.setItems(customers);
    }
}