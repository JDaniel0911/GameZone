package com.gamezone.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gamezone.models.VideoGame;
import com.gamezone.models.Sale;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class JsonRepository {
    private final ObjectMapper objectMapper;
    private final String gamesFilePath = "videogames.json";
    private final String salesFilePath = "sales.json";

    public JsonRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }


    public void saveVideoGames(List<VideoGame> games) throws IOException {
        objectMapper.writeValue(new File(gamesFilePath), games);
    }


    public List<VideoGame> loadVideoGames() throws IOException {
        File file = new File(gamesFilePath);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        return objectMapper.readValue(file, objectMapper.getTypeFactory().constructCollectionType(List.class, VideoGame.class));
    }


    public void saveSales(List<Sale> sales) throws IOException {
        objectMapper.writeValue(new File(salesFilePath), sales);
    }


    public List<Sale> loadSales() throws IOException {
        File file = new File(salesFilePath);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        return objectMapper.readValue(file, objectMapper.getTypeFactory().constructCollectionType(List.class, Sale.class));
    }
}
