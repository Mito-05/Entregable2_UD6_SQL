package dao;

import modelo.Pelicula;
import modelo.Actor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ActorDAO {
    private String url;

    public ActorDAO(String url) {
        this.url = url;
    }


    public void insertarActor(Actor a) {
        String sql = "INSERT INTO actores (nombre, nacionalidad, edad) VALUES (?, ?, ?)";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getNacionalidad());
            ps.setInt(3, a.getEdad());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar actor: " + e.getMessage());
        }
    }


    public void actualizarActor(int id, String nombre, String nacionalidad, int edad) {
        String sql = "UPDATE actores SET nombre = ?, nacionalidad = ?, edad = ? WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, nacionalidad);
            ps.setInt(3, edad);
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al actualizar actor: " + e.getMessage());
        }
    }


    public void borrarActor(int id) {
        String sqlReparto = "DELETE FROM reparto WHERE actor_id = ?";
        String sqlActor = "DELETE FROM actores WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url)) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlReparto);
                 PreparedStatement ps2 = con.prepareStatement(sqlActor)) {
                ps1.setInt(1, id);
                ps1.executeUpdate();

                ps2.setInt(1, id);
                ps2.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error al borrar actor: " + e.getMessage());
        }
    }


    public void asignarActor(int idActor, int idPelicula, String personaje) {
        String sql = "INSERT INTO reparto (actor_id, pelicula_id, personaje) VALUES (?, ?, ?)";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActor);
            ps.setInt(2, idPelicula);
            ps.setString(3, personaje);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Se ignora para mantener ejecuciones continuas sin excepciones de clave primaria duplicada
        }
    }


    public void eliminarActorDePelicula(int idActor, int idPelicula) {
        String sql = "DELETE FROM reparto WHERE actor_id = ? AND pelicula_id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActor);
            ps.setInt(2, idPelicula);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar actor del reparto: " + e.getMessage());
        }
    }


    public List<String> obtenerNumeroActoresPorNacionalidad() {
        List<String> resultados = new ArrayList<>();
        String sql = "SELECT nacionalidad, COUNT(id) AS total FROM actores GROUP BY nacionalidad";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultados.add(rs.getString("nacionalidad") + " -> " + rs.getInt("total") + " actores");
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener actores por nacionalidad: " + e.getMessage());
        }
        return resultados;
    }


    public double obtenerEdadMediaActores() {
        String sql = "SELECT AVG(edad) FROM actores";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al calcular edad media: " + e.getMessage());
        }
        return 0.0;
    }


    public List<Actor> obtenerActoresSinPelicula() {
        List<Actor> actores = new ArrayList<>();
        String sql = "SELECT a.* FROM actores a LEFT JOIN reparto r ON a.id = r.actor_id WHERE r.actor_id IS NULL";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Actor a = new Actor(rs.getString("nombre"), rs.getString("nacionalidad"), rs.getInt("edad"));
                a.setId(rs.getInt("id"));
                actores.add(a);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener actores huérfanos de película: " + e.getMessage());
        }
        return actores;
    }
}