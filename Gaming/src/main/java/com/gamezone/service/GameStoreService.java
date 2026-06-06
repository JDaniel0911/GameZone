package com.gamezone.service;

import com.gamezone.models.Sale;
import com.gamezone.models.VideoGame;
import com.gamezone.persistence.JsonRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


public class GameStoreService {
    private final JsonRepository repository;
    private List<VideoGame> catalog;
    private List<Sale> sales;

    public GameStoreService() {
        this.repository = new JsonRepository();
        try {
            this.catalog = repository.loadVideoGames();
            this.sales = repository.loadSales();
        } catch (IOException e) {
            this.catalog = new ArrayList<>();
            this.sales = new ArrayList<>();
        }
    }


    public void addVideoGame(VideoGame game) throws GameStoreException {

        if (game.getTitle() == null || game.getTitle().trim().isEmpty()) {
            throw new GameStoreException("El título no puede estar vacío.");
        }
        if (game.getPrice() <= 0) {
            throw new GameStoreException("El precio debe ser mayor a 0.");
        }
        if (game.getStock() < 0) {
            throw new GameStoreException("El stock no puede ser negativo.");
        }


        boolean exists = catalog.stream()
                .anyMatch(g -> g.getTitle().equalsIgnoreCase(game.getTitle()));
        
        if (exists) {
            throw new GameStoreException("El videojuego ya existe en el catálogo.");
        }

        catalog.add(game);
        saveData();
    }


    public List<VideoGame> getAllVideoGames() {
        return new ArrayList<>(catalog);
    }


    public List<VideoGame> searchByTitle(String title) {
        if (title == null || title.trim().isEmpty()) return null;
        List<VideoGame> results = catalog.stream()
                .filter(g -> g.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
        return results.isEmpty() ? null : results;
    }


    public List<VideoGame> searchByPlatform(String platform) {
        if (platform == null || platform.trim().isEmpty()) return null;
        List<VideoGame> results = catalog.stream()
                .filter(g -> g.getPlatform().equalsIgnoreCase(platform))
                .collect(Collectors.toList());
        return results.isEmpty() ? null : results;
    }


    public void updateVideoGame(String oldTitle, VideoGame newGame) throws GameStoreException {
        for (int i = 0; i < catalog.size(); i++) {
            if (catalog.get(i).getTitle().equalsIgnoreCase(oldTitle)) {
                catalog.set(i, newGame);
                saveData();
                return;
            }
        }
        throw new GameStoreException("Videojuego no encontrado para actualizar.");
    }


    public void deleteVideoGame(String title) throws GameStoreException {
        boolean removed = catalog.removeIf(g -> g.getTitle().equalsIgnoreCase(title));
        if (!removed) {
            throw new GameStoreException("Videojuego no encontrado para eliminar.");
        }
        saveData();
    }


    public double sellVideoGame(String title, int quantity) throws GameStoreException {
        VideoGame game = catalog.stream()
                .filter(g -> g.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElseThrow(() -> new GameStoreException("El videojuego no existe en el catálogo."));

        if (game.getStock() < quantity) {
            throw new GameStoreException("No hay stock suficiente. Stock disponible: " + game.getStock());
        }


        game.setStock(game.getStock() - quantity);
        

        double unitPrice = game.calculateFinalPrice();
        Sale sale = new Sale(UUID.randomUUID().toString(), game, quantity, unitPrice);
        
        sales.add(sale);
        saveData();
        
        return sale.getTotal();
    }


    public List<Sale> getAllSales() {
        return new ArrayList<>(sales);
    }

    private void saveData() {
        try {
            repository.saveVideoGames(catalog);
            repository.saveSales(sales);
        } catch (IOException e) {
            System.err.println("Error al guardar los datos: " + e.getMessage());
        }
    }
}
