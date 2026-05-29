package com.proyecto.service;

import org.apache.hc.client5.http.fluent.Request;
import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FreeToGameService {

    public List<Juego> obtenerJuegos() {

        List<Juego> lista = new ArrayList<>();

        try {

            String url =
                    "https://www.freetogame.com/api/games";

            String response =
                    Request.get(url)
                            .execute()
                            .returnContent()
                            .asString(StandardCharsets.UTF_8);

            JSONArray array =
                    new JSONArray(response);

            for (int i = 0; i < array.length(); i++) {

                JSONObject game =
                        array.getJSONObject(i);

                Juego juego =
                        new Juego(
                                game.getString("title"),
                                game.getString("genre"),
                                game.getString("platform"),
                                game.getString("publisher")
                        );

                lista.add(juego);
            }

        } catch (Exception e) {

            System.out.println("❌ Error API");
            e.printStackTrace();
        }

        return lista;
    }
}