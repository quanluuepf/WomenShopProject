package com.example.projectwomenshop.controller;

import com.example.projectwomenshop.model.*;
import com.example.projectwomenshop.service.WomenShopService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.Optional;

public class MainController {

    @FXML
    private Label capitalLabel;
    @FXML
    private Label revenueLabel;
    @FXML
    private Label costLabel;

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, Integer> idCol;
    @FXML
    private TableColumn<Product, String> nameCol;
    @FXML
    private TableColumn<Product, String> typeCol;
    @FXML
    private TableColumn<Product, Double> purchaseCol;
    @FXML
    private TableColumn<Product, Double> saleCol;
    @FXML
    private TableColumn<Product, Double> discountCol;
    @FXML
    private TableColumn<Product, Integer> stockCol;
    @FXML
    private TableColumn<Product, String> sizeCol;

    @FXML
    private ComboBox<String> categoryFilter;
    @FXML
    private Button toggleDiscountButton;

    private WomenShopService service;
    private ObservableList<Product> productList;
    private boolean discountsActive = false;

    public void initialize() {
        service = new WomenShopService();
        productList = FXCollections.observableArrayList();

        setupTable();
        refreshData();
        setupFilter();
    }

    private void setupTable() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("productType"));
        purchaseCol.setCellValueFactory(new PropertyValueFactory<>("purchasePrice"));
        saleCol.setCellValueFactory(new PropertyValueFactory<>("salePrice"));
        discountCol.setCellValueFactory(new PropertyValueFactory<>("discountPrice"));
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));

        sizeCol.setCellValueFactory(cellData -> {
            Product p = cellData.getValue();
            if (p instanceof Clothing) {
                return new SimpleStringProperty(String.valueOf(((Clothing) p).getSize()));
            } else if (p instanceof Shoes) {
                return new SimpleStringProperty(String.valueOf(((Shoes) p).getSize()));
            }
            return new SimpleStringProperty("-");
        });

        productTable.setItems(productList);
    }

    private void setupFilter() {
        categoryFilter.setItems(FXCollections.observableArrayList("All", "Clothing", "Shoes", "Accessory"));
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.setOnAction(e -> filterProducts());
    }

    private void refreshData() {
        productList.setAll(service.getAllProducts());
        updateFinancials();
    }

    private void updateFinancials() {
        Financials f = service.getFinancials();
        capitalLabel.setText(String.format("%.2f €", f.getCapital()));
        revenueLabel.setText(String.format("%.2f €", f.getTotalRevenue()));
        costLabel.setText(String.format("%.2f €", f.getTotalCost()));
    }

    @FXML
    private void filterProducts() {
        String category = categoryFilter.getValue();
        if (category == null || category.equals("All")) {
            productList.setAll(service.getAllProducts());
        } else {
            productList.setAll(service.getProductsByCategory(category));
        }
    }

    @FXML
    private void sortProducts() {
        productList.sort(Comparator.comparingDouble(Product::getSalePrice));
    }

    @FXML
    private void onToggleDiscounts() {
        discountsActive = !discountsActive;
        service.toggleDiscounts(discountsActive);
        toggleDiscountButton.setText(discountsActive ? "Stop Discounts" : "Apply Discounts");
        refreshData();
    }

    @FXML
    private void onAddProduct() {
        // Dialog to add product
        // Simplified for this step, just showing logic structure
        showProductDialog(null);
    }

    @FXML
    private void onEditProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a product to edit.");
            return;
        }
        showProductDialog(selected);
    }

    @FXML
    private void onDeleteProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a product to delete.");
            return;
        }
        try {
            service.deleteProduct(selected);
            refreshData();
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    @FXML
    private void onBuyStock() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a product to buy stock for.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Buy Stock");
        dialog.setHeaderText("Enter quantity to buy");
        dialog.setContentText("Quantity:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(qty -> {
            try {
                int quantity = Integer.parseInt(qty);
                if (quantity <= 0)
                    throw new NumberFormatException();

                service.purchaseStock(selected, quantity);
                refreshData();
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid positive number.");
            } catch (Exception e) {
                showAlert("Error", e.getMessage());
            }
        });
    }

    @FXML
    private void onSellItem() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a product to sell.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Sell Item");
        dialog.setHeaderText("Enter quantity to sell");
        dialog.setContentText("Quantity:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(qty -> {
            try {
                int quantity = Integer.parseInt(qty);
                if (quantity <= 0)
                    throw new NumberFormatException();

                service.sellProduct(selected, quantity);
                refreshData();
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid positive number.");
            } catch (Exception e) {
                showAlert("Error", e.getMessage());
            }
        });
    }

    private void showProductDialog(Product product) {
        // Create a custom dialog for editing/adding
        // For simplicity in this turn, I will implement a basic dialog here or use
        // another method.
        // Given the requirement for specific fields and validation, a custom Dialog
        // class or method is best.

        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle(product == null ? "Add Product" : "Edit Product");
        dialog.setHeaderText("Product Details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        VBox content = new VBox(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Name");

        TextField purchaseField = new TextField();
        purchaseField.setPromptText("Purchase Price");

        TextField saleField = new TextField();
        saleField.setPromptText("Sale Price");

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("Clothing", "Shoes", "Accessory"));
        typeBox.setPromptText("Type");

        TextField sizeField = new TextField();
        sizeField.setPromptText("Size");

        // If editing
        if (product != null) {
            nameField.setText(product.getName());
            purchaseField.setText(String.valueOf(product.getPurchasePrice()));
            saleField.setText(String.valueOf(product.getSalePrice()));
            typeBox.setValue(
                    product instanceof Clothing ? "Clothing" : (product instanceof Shoes ? "Shoes" : "Accessory"));
            typeBox.setDisable(true); // Cannot change type

            if (product instanceof Clothing)
                sizeField.setText(String.valueOf(((Clothing) product).getSize()));
            else if (product instanceof Shoes)
                sizeField.setText(String.valueOf(((Shoes) product).getSize()));
            else
                sizeField.setDisable(true);
        }

        typeBox.setOnAction(e -> {
            String val = typeBox.getValue();
            sizeField.setDisable("Accessory".equals(val));
        });

        content.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Type:"), typeBox,
                new Label("Purchase Price:"), purchaseField,
                new Label("Sale Price:"), saleField,
                new Label("Size:"), sizeField);

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String name = nameField.getText();
                    double pPrice = Double.parseDouble(purchaseField.getText());
                    double sPrice = Double.parseDouble(saleField.getText());
                    String type = typeBox.getValue();

                    if (pPrice < 0 || sPrice < 0)
                        throw new Exception("Prices cannot be negative");
                    if (pPrice > sPrice)
                        throw new Exception("Purchase price cannot be > Sale price");

                    // Logic to create new object or update existing
                    if (product == null) {
                        // CREATE
                        if ("Clothing".equals(type)) {
                            int size = Integer.parseInt(sizeField.getText());
                            if (size < 34 || size > 54)
                                throw new Exception("Clothing size must be 34-54");
                            return new Clothing(name, pPrice, sPrice, 0, size);
                        } else if ("Shoes".equals(type)) {
                            int size = Integer.parseInt(sizeField.getText());
                            if (size < 36 || size > 50)
                                throw new Exception("Shoes size must be 36-50");
                            return new Shoes(name, pPrice, sPrice, 0, size);
                        } else {
                            return new Accessory(name, pPrice, sPrice, 0);
                        }
                    } else {
                        // UPDATE
                        product.setName(name);
                        product.setPurchasePrice(pPrice);
                        product.setSalePrice(sPrice);

                        if (product instanceof Clothing) {
                            int size = Integer.parseInt(sizeField.getText());
                            if (size < 34 || size > 54)
                                throw new Exception("Clothing size must be 34-54");
                            ((Clothing) product).setSize(size);
                        } else if (product instanceof Shoes) {
                            int size = Integer.parseInt(sizeField.getText());
                            if (size < 36 || size > 50)
                                throw new Exception("Shoes size must be 36-50");
                            ((Shoes) product).setSize(size);
                        }
                        return product;
                    }

                } catch (Exception e) {
                    showAlert("Validation Error", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Product> result = dialog.showAndWait();
        result.ifPresent(p -> {
            try {
                if (product == null) {
                    service.addProduct(p);
                } else {
                    service.updateProduct(p);
                }
                refreshData();
            } catch (Exception e) {
                showAlert("Error", e.getMessage());
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
