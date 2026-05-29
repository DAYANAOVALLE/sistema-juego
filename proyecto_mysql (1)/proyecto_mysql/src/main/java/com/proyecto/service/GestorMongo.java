package com.proyecto.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.ReplaceOptions;

import com.proyecto.database.ConexionMongo;

import org.bson.Document;

public class GestorMongo {

    // ═══════════════════════════════════════
    // GUARDAR REGISTRO ACTUAL EN MONGO
    // ═══════════════════════════════════════
    public void guardarRegistroMongo(
            String nombreUsuario,
            Registro r
    ) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> coleccion =
                    db.getCollection("registros");

            Document doc = new Document()
                    .append("id", r.getId())
                    .append("nombreUsuario", nombreUsuario)
                    .append("genero", r.getGenero())
                    .append("edad", r.getEdad())
                    .append("sentimiento", r.getSentimiento())
                    .append("horasJuego", r.getHorasJuego())
                    .append("horasProductivas", r.getHorasProductivas())
                    .append("fechaRegistro", new java.util.Date());

            // 🔥 UPSERT
            coleccion.replaceOne(
                    new Document()
                            .append("id", r.getId())
                            .append("nombreUsuario", nombreUsuario),
                    doc,
                    new ReplaceOptions().upsert(true)
            );

            System.out.println(
                    "✅ Registro actual guardado en MongoDB"
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error guardando registro Mongo"
            );

            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════
    // ACTUALIZAR REGISTRO ACTUAL
    // ═══════════════════════════════════════
    public void actualizarRegistroMongo(
            int id,
            String nombreUsuario,
            Registro r
    ) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> coleccion =
                    db.getCollection("registros");

            Document filtro = new Document()
                    .append("id", id)
                    .append("nombreUsuario", nombreUsuario);

            Document nuevosDatos = new Document()
                    .append("id", id)
                    .append("nombreUsuario", nombreUsuario)
                    .append("genero", r.getGenero())
                    .append("edad", r.getEdad())
                    .append("sentimiento", r.getSentimiento())
                    .append("horasJuego", r.getHorasJuego())
                    .append("horasProductivas", r.getHorasProductivas())
                    .append("fechaActualizacion", new java.util.Date());

            Document update =
                    new Document("$set", nuevosDatos);

            coleccion.updateOne(filtro, update);

            System.out.println(
                    "✅ Registro actualizado en MongoDB"
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error actualizando registro Mongo"
            );

            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════
    // GUARDAR HISTORIAL DE VERSIONES
    // ═══════════════════════════════════════
    public void guardarHistorialRegistro(
            String nombreUsuario,
            Registro r
    ) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> coleccion =
                    db.getCollection("registros_historial");

            Document doc = new Document()
                    .append("registroId", r.getId())
                    .append("nombreUsuario", nombreUsuario)
                    .append("genero", r.getGenero())
                    .append("edad", r.getEdad())
                    .append("sentimiento", r.getSentimiento())
                    .append("horasJuego", r.getHorasJuego())
                    .append("horasProductivas", r.getHorasProductivas())
                    .append("fechaVersion", new java.util.Date());

            coleccion.insertOne(doc);

            System.out.println(
                    "📦 Registro antiguo guardado en historial Mongo"
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error guardando historial Mongo"
            );

            e.printStackTrace();
        }
    }
    public void guardarHistorialJuegoBiblioteca(
            String nombreUsuario,
            JuegoBiblioteca j
    ) {
        try {

            MongoDatabase db = ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> col =
                    db.getCollection("biblioteca_historial");

            Document doc = new Document()
                    .append("juegoId", j.getId())
                    .append("nombreUsuario", nombreUsuario)
                    .append("titulo", j.getTitulo())
                    .append("genero", j.getGenero())
                    .append("plataforma", j.getPlataforma())
                    .append("publisher", j.getPublisher())
                    .append("estadoEmocional", j.getEstadoEmocional())
                    .append("comentario", j.getComentario())
                    .append("fechaVersion", new java.util.Date());

            col.insertOne(doc);

            System.out.println("📦 Historial de juego guardado en Mongo");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void guardarJuegoBibliotecaEliminado(
            String nombreUsuario,
            JuegoBiblioteca j
    ) {
        try {

            MongoDatabase db = ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> col =
                    db.getCollection("biblioteca_eliminados");

            Document doc = new Document()
                    .append("juegoId", j.getId())
                    .append("nombreUsuario", nombreUsuario)
                    .append("titulo", j.getTitulo())
                    .append("genero", j.getGenero())
                    .append("plataforma", j.getPlataforma())
                    .append("publisher", j.getPublisher())
                    .append("estadoEmocional", j.getEstadoEmocional())
                    .append("comentario", j.getComentario())
                    .append("fechaEliminacion", new java.util.Date());

            col.insertOne(doc);

            System.out.println("🗑 Juego eliminado guardado en Mongo");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════
    // GUARDAR USUARIO EN MONGO
    // ═══════════════════════════════════════
    public void guardarUsuario(Usuario u) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> coleccion =
                    db.getCollection("usuarios");

            Document doc = new Document()
                    .append("nombreUsuario", u.getNombreUsuario())
                    .append("password", u.getPassword())
                    .append("rol", u.getRol())
                    .append("fechaRegistro", new java.util.Date());

            coleccion.replaceOne(
                    new Document(
                            "nombreUsuario",
                            u.getNombreUsuario()
                    ),
                    doc,
                    new ReplaceOptions().upsert(true)
            );

            System.out.println(
                    "✅ Usuario guardado/sincronizado en MongoDB"
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error guardando usuario Mongo"
            );

            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════
    // AUTENTICAR USUARIO DESDE MONGO
    // ═══════════════════════════════════════
    public Usuario autenticarMongo(
            String nombre,
            String password
    ) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> coleccion =
                    db.getCollection("usuarios");

            Document filtro = new Document()
                    .append("nombreUsuario", nombre)
                    .append("password", password);

            Document doc =
                    coleccion.find(filtro).first();

            if (doc != null) {

                System.out.println(
                        "✅ Usuario encontrado en MongoDB"
                );

                return new Usuario(
                        doc.getString("nombreUsuario"),
                        doc.getString("password"),
                        doc.getString("rol")
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "❌ Error autenticando usuario Mongo"
            );

            e.printStackTrace();
        }

        return null;
    }

    // ═══════════════════════════════════════
    // RESPALDO DE ELIMINADOS
    // ═══════════════════════════════════════
    public void guardarRegistroEliminado(
            String nombreUsuario,
            Registro r
    ) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> coleccion =
                    db.getCollection("registros_eliminados");

            Document doc = new Document()
                    .append("registroId", r.getId())
                    .append("nombreUsuario", nombreUsuario)
                    .append("genero", r.getGenero())
                    .append("edad", r.getEdad())
                    .append("sentimiento", r.getSentimiento())
                    .append("horasJuego", r.getHorasJuego())
                    .append("horasProductivas", r.getHorasProductivas())
                    .append("fechaEliminacion", new java.util.Date());

            coleccion.insertOne(doc);

            System.out.println(
                    "🗑 Registro eliminado respaldado en Mongo"
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error guardando respaldo Mongo"
            );

            e.printStackTrace();
        }
    }

    // ═══════════════════════════════════════
    // EXPORTACIONES
    // ═══════════════════════════════════════
    public void guardarExportacionMongo(
            String nombreUsuario,
            int total,
            double costo
    ) {

        try {

            MongoDatabase db =
                    ConexionMongo.getInstance().getDatabase();

            MongoCollection<Document> col =
                    db.getCollection("exportaciones");

            Document doc = new Document()
                    .append("nombreUsuario", nombreUsuario)
                    .append("totalRegistros", total)
                    .append("costo", costo)
                    .append("fecha", new java.util.Date());

            col.insertOne(doc);

            System.out.println(
                    "📦 Exportación guardada en Mongo"
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error guardando exportación Mongo"
            );

            e.printStackTrace();
        }
    }
}