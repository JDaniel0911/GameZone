package com.gamezone.view;

import com.gamezone.models.DigitalVideoGame;
import com.gamezone.models.PhysicalVideoGame;
import com.gamezone.models.Sale;
import com.gamezone.models.VideoGame;
import com.gamezone.service.GameStoreException;
import com.gamezone.service.GameStoreService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;


public class MainWindow {
    private final GameStoreService service;
    private TableView<VideoGame> gamesTable;
    private TableView<Sale> salesTable;

    public MainWindow() {
        this.service = new GameStoreService();
    }

    public void start(Stage primaryStage) {
        primaryStage.setTitle("GameZone - Sistema de Gestión");

        // Layout principal
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Menú Lateral
        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        // Centro: Tablas
        TabPane tabPane = new TabPane();
        
        Tab gamesTab = new Tab("Inventario de Videojuegos");
        gamesTab.setClosable(false);
        gamesTable = createGamesTable();
        gamesTab.setContent(gamesTable);

        Tab salesTab = new Tab("Registro de Ventas");
        salesTab.setClosable(false);
        salesTable = createSalesTable();
        salesTab.setContent(salesTable);

        tabPane.getTabs().addAll(gamesTab, salesTab);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        refreshGamesTable();
        refreshSalesTable();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(0, 10, 0, 0));
        sidebar.setPrefWidth(200);

        Label titleLabel = new Label("MENÚ DE ACCIONES");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Button btnAdd = new Button("1. Agregar Videojuego");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setOnAction(e -> showAddGameDialog());

        Button btnList = new Button("2. Listar Todos");
        btnList.setMaxWidth(Double.MAX_VALUE);
        btnList.setOnAction(e -> refreshGamesTable());

        Button btnSearchTitle = new Button("3. Buscar por Título");
        btnSearchTitle.setMaxWidth(Double.MAX_VALUE);
        btnSearchTitle.setOnAction(e -> showSearchByTitleDialog());

        Button btnSearchPlatform = new Button("4. Buscar por Plataforma");
        btnSearchPlatform.setMaxWidth(Double.MAX_VALUE);
        btnSearchPlatform.setOnAction(e -> showSearchByPlatformDialog());

        Button btnSell = new Button("5. Realizar Venta");
        btnSell.setMaxWidth(Double.MAX_VALUE);
        btnSell.setOnAction(e -> showSellDialog());

        Button btnShowSales = new Button("6. Mostrar Ventas");
        btnShowSales.setMaxWidth(Double.MAX_VALUE);
        btnShowSales.setOnAction(e -> refreshSalesTable());

        Button btnUpdate = new Button("Actualizar Seleccionado");
        btnUpdate.setMaxWidth(Double.MAX_VALUE);
        btnUpdate.setStyle("-fx-background-color: #e6f3ff;");
        btnUpdate.setOnAction(e -> showUpdateGameDialog());

        Button btnDelete = new Button("Eliminar Seleccionado");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        btnDelete.setStyle("-fx-background-color: #ffcccc;");
        btnDelete.setOnAction(e -> deleteSelectedGame());

        Button btnExit = new Button("7. Salir");
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.setOnAction(e -> System.exit(0));

        sidebar.getChildren().addAll(titleLabel, btnAdd, btnList, btnSearchTitle, btnSearchPlatform, btnSell, btnShowSales, btnUpdate, btnDelete, new Separator(), btnExit);
        return sidebar;
    }

    private TableView<VideoGame> createGamesTable() {
        TableView<VideoGame> table = new TableView<>();

        TableColumn<VideoGame, String> colTitle = new TableColumn<>("Título");
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<VideoGame, Double> colPrice = new TableColumn<>("Precio Base");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<VideoGame, String> colPlatform = new TableColumn<>("Plataforma");
        colPlatform.setCellValueFactory(new PropertyValueFactory<>("platform"));

        TableColumn<VideoGame, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        TableColumn<VideoGame, String> colGenre = new TableColumn<>("Género");
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));

        table.getColumns().addAll(colTitle, colPrice, colPlatform, colStock, colGenre);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        return table;
    }

    private TableView<Sale> createSalesTable() {
        TableView<Sale> table = new TableView<>();

        TableColumn<Sale, String> colId = new TableColumn<>("ID Venta");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Sale, String> colGame = new TableColumn<>("Videojuego");
        colGame.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getVideoGame().getTitle()));

        TableColumn<Sale, Integer> colQty = new TableColumn<>("Cant.");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<Sale, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Sale, String> colDate = new TableColumn<>("Fecha");
        colDate.setCellValueFactory(new PropertyValueFactory<>("saleDate"));

        table.getColumns().addAll(colId, colGame, colQty, colTotal, colDate);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        return table;
    }

    private void refreshGamesTable() {
        List<VideoGame> games = service.getAllVideoGames();
        gamesTable.setItems(FXCollections.observableArrayList(games));
        gamesTable.refresh();
    }

    private void refreshSalesTable() {
        List<Sale> sales = service.getAllSales();
        salesTable.setItems(FXCollections.observableArrayList(sales));
        salesTable.refresh();
    }

    private void showAddGameDialog() {
        Dialog<VideoGame> dialog = new Dialog<>();
        dialog.setTitle("Agregar Nuevo Videojuego");
        dialog.setHeaderText("Ingrese los datos del videojuego");

        ButtonType saveButtonType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtTitle = new TextField();
        TextField txtPrice = new TextField();
        TextField txtPlatform = new TextField();
        TextField txtStock = new TextField();
        TextField txtGenre = new TextField();
        ComboBox<String> cbType = new ComboBox<>(FXCollections.observableArrayList("Digital", "Físico"));
        cbType.setValue("Digital");

        // Campos específicos
        Label lblExtra1 = new Label("Tamaño (GB):");
        TextField txtExtra1 = new TextField();
        Label lblExtra2 = new Label("Plat. Descarga:");
        TextField txtExtra2 = new TextField();

        cbType.setOnAction(e -> {
            if (cbType.getValue().equals("Digital")) {
                lblExtra1.setText("Tamaño (GB):");
                lblExtra2.setText("Plat. Descarga:");
            } else {
                lblExtra1.setText("Condición (Nuevo/Usado):");
                lblExtra2.setText("Distribuidor:");
            }
        });

        grid.add(new Label("Tipo:"), 0, 0);
        grid.add(cbType, 1, 0);
        grid.add(new Label("Título:"), 0, 1);
        grid.add(txtTitle, 1, 1);
        grid.add(new Label("Precio:"), 0, 2);
        grid.add(txtPrice, 1, 2);
        grid.add(new Label("Plataforma:"), 0, 3);
        grid.add(txtPlatform, 1, 3);
        grid.add(new Label("Stock:"), 0, 4);
        grid.add(txtStock, 1, 4);
        grid.add(new Label("Género:"), 0, 5);
        grid.add(txtGenre, 1, 5);
        grid.add(lblExtra1, 0, 6);
        grid.add(txtExtra1, 1, 6);
        grid.add(lblExtra2, 0, 7);
        grid.add(txtExtra2, 1, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String type = cbType.getValue();
                    String title = txtTitle.getText();
                    double price = Double.parseDouble(txtPrice.getText());
                    String platform = txtPlatform.getText();
                    int stock = Integer.parseInt(txtStock.getText());
                    String genre = txtGenre.getText();

                    if (type.equals("Digital")) {
                        double size = Double.parseDouble(txtExtra1.getText());
                        String dlPlatform = txtExtra2.getText();
                        return new DigitalVideoGame(title, price, platform, stock, genre, size, dlPlatform);
                    } else {
                        String condition = txtExtra1.getText();
                        String distributor = txtExtra2.getText();
                        return new PhysicalVideoGame(title, price, platform, stock, genre, condition, distributor);
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Datos numéricos inválidos.");
                }
            }
            return null;
        });

        Optional<VideoGame> result = dialog.showAndWait();
        result.ifPresent(game -> {
            try {
                service.addVideoGame(game);
                refreshGamesTable();
                showAlert("Éxito", "Videojuego agregado correctamente.");
            } catch (GameStoreException ex) {
                showAlert("Error", ex.getMessage());
            }
        });
    }

    private void showUpdateGameDialog() {
        VideoGame selected = gamesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Por favor seleccione un videojuego de la tabla para actualizar.");
            return;
        }

        Dialog<VideoGame> dialog = new Dialog<>();
        dialog.setTitle("Actualizar Videojuego");
        dialog.setHeaderText("Modifique los datos de: " + selected.getTitle());

        ButtonType saveButtonType = new ButtonType("Actualizar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtTitle = new TextField(selected.getTitle());
        TextField txtPrice = new TextField(String.valueOf(selected.getPrice()));
        TextField txtPlatform = new TextField(selected.getPlatform());
        TextField txtStock = new TextField(String.valueOf(selected.getStock()));
        TextField txtGenre = new TextField(selected.getGenre());

        // Campos específicos según tipo
        Label lblExtra1 = new Label();
        TextField txtExtra1 = new TextField();
        Label lblExtra2 = new Label();
        TextField txtExtra2 = new TextField();

        if (selected instanceof DigitalVideoGame) {
            DigitalVideoGame dvg = (DigitalVideoGame) selected;
            lblExtra1.setText("Tamaño (GB):");
            txtExtra1.setText(String.valueOf(dvg.getSizeGB()));
            lblExtra2.setText("Plat. Descarga:");
            txtExtra2.setText(dvg.getDownloadPlatform());
        } else {
            PhysicalVideoGame pvg = (PhysicalVideoGame) selected;
            lblExtra1.setText("Condición (Nuevo/Usado):");
            txtExtra1.setText(pvg.getCondition());
            lblExtra2.setText("Distribuidor:");
            txtExtra2.setText(pvg.getDistributor());
        }

        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitle, 1, 0);
        grid.add(new Label("Precio:"), 0, 1);
        grid.add(txtPrice, 1, 1);
        grid.add(new Label("Plataforma:"), 0, 2);
        grid.add(txtPlatform, 1, 2);
        grid.add(new Label("Stock:"), 0, 3);
        grid.add(txtStock, 1, 3);
        grid.add(new Label("Género:"), 0, 4);
        grid.add(txtGenre, 1, 4);
        grid.add(lblExtra1, 0, 5);
        grid.add(txtExtra1, 1, 5);
        grid.add(lblExtra2, 0, 6);
        grid.add(txtExtra2, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String title = txtTitle.getText();
                    double price = Double.parseDouble(txtPrice.getText());
                    String platform = txtPlatform.getText();
                    int stock = Integer.parseInt(txtStock.getText());
                    String genre = txtGenre.getText();

                    if (selected instanceof DigitalVideoGame) {
                        double size = Double.parseDouble(txtExtra1.getText());
                        String dlPlatform = txtExtra2.getText();
                        return new DigitalVideoGame(title, price, platform, stock, genre, size, dlPlatform);
                    } else {
                        String condition = txtExtra1.getText();
                        String distributor = txtExtra2.getText();
                        return new PhysicalVideoGame(title, price, platform, stock, genre, condition, distributor);
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Datos numéricos inválidos.");
                }
            }
            return null;
        });

        Optional<VideoGame> result = dialog.showAndWait();
        result.ifPresent(newGame -> {
            try {
                service.updateVideoGame(selected.getTitle(), newGame);
                refreshGamesTable();
                showAlert("Éxito", "Videojuego actualizado correctamente.");
            } catch (GameStoreException ex) {
                showAlert("Error", ex.getMessage());
            }
        });
    }

    private void showSearchByTitleDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Buscar por Título");
        dialog.setHeaderText("Ingrese el título a buscar:");
        dialog.showAndWait().ifPresent(title -> {
            List<VideoGame> results = service.searchByTitle(title);
            if (results != null) {
                gamesTable.setItems(FXCollections.observableArrayList(results));
            } else {
                showAlert("Información", "No se encontraron videojuegos con ese título.");
            }
        });
    }

    private void showSearchByPlatformDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Buscar por Plataforma");
        dialog.setHeaderText("Ingrese la plataforma a buscar:");
        dialog.showAndWait().ifPresent(platform -> {
            List<VideoGame> results = service.searchByPlatform(platform);
            if (results != null) {
                gamesTable.setItems(FXCollections.observableArrayList(results));
            } else {
                showAlert("Información", "No se encontraron videojuegos en esa plataforma.");
            }
        });
    }

    private void showSellDialog() {
        Dialog<SaleRequest> dialog = new Dialog<>();
        dialog.setTitle("Realizar Venta");
        dialog.setHeaderText("Ingrese los datos de la venta");

        ButtonType sellButtonType = new ButtonType("Vender", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(sellButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtTitle = new TextField();
        VideoGame selected = gamesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtTitle.setText(selected.getTitle());
        }

        TextField txtQty = new TextField("1");

        grid.add(new Label("Título del Videojuego:"), 0, 0);
        grid.add(txtTitle, 1, 0);
        grid.add(new Label("Cantidad:"), 0, 1);
        grid.add(txtQty, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == sellButtonType) {
                try {
                    String title = txtTitle.getText();
                    int qty = Integer.parseInt(txtQty.getText());
                    return new SaleRequest(title, qty);
                } catch (NumberFormatException ex) {
                    showAlert("Error", "La cantidad debe ser un número entero.");
                }
            }
            return null;
        });

        Optional<SaleRequest> result = dialog.showAndWait();
        result.ifPresent(request -> {
            try {
                double total = service.sellVideoGame(request.title, request.quantity);
                refreshGamesTable();
                refreshSalesTable();
                showAlert("Venta Exitosa", "Total de la venta: $" + total);
            } catch (GameStoreException ex) {
                showAlert("Error", ex.getMessage());
            }
        });
    }

    // Clase auxiliar para capturar datos de venta
    private static class SaleRequest {
        String title;
        int quantity;
        SaleRequest(String title, int quantity) {
            this.title = title;
            this.quantity = quantity;
        }
    }

    private void deleteSelectedGame() {
        VideoGame selected = gamesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Por favor seleccione un videojuego de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Eliminación");
        confirm.setHeaderText("¿Está seguro de eliminar '" + selected.getTitle() + "'?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    service.deleteVideoGame(selected.getTitle());
                    refreshGamesTable();
                    showAlert("Éxito", "Videojuego eliminado.");
                } catch (GameStoreException ex) {
                    showAlert("Error", ex.getMessage());
                }
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if (title.equalsIgnoreCase("error")) alert.setAlertType(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
