package com.proyecto.database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class ConexionMongo {

    private static final String URI = "mongodb://172.30.16.238:27017";
    private static ConexionMongo instancia;
    private MongoClient cliente;
    private MongoDatabase database;

    private ConexionMongo() {
        cliente = MongoClients.create(URI);
        database = cliente.getDatabase("sistema_juego");
    }

    public static ConexionMongo getInstance() {
        if (instancia == null) {
            instancia = new ConexionMongo();
        }
        return instancia;
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public void cerrar() {
        if (cliente != null) {
            cliente.close();
        }
    }
}