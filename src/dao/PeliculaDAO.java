package dao;

import modelo.Pelicula;
import modelo.Actor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class PeliculaDAO {
    private String url;

    public PeliculaDAO(String url) {
        this.url = url;
    }


    public void insertarPelicula(Pelicula p) {
        String sql = "INSERT INTO peliculas (titulo, genero, duracion, presupuesto) VALUES (?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getTitulo());
            ps.setString(2, p.getGenero());
            ps.setInt(3, p.getDuracion());
            ps.setDouble(4, p.getPresupuesto());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar película: " + e.getMessage());
        }
    }


    public void actualizarPelicula(int id, String titulo, String genero, int duracion, double presupuesto) {
        String sql = "UPDATE peliculas SET titulo = ?, genero = ?, duracion = ?, presupuesto = ? WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, genero);
            ps.setInt(3, duracion);
            ps.setDouble(4, presupuesto);
            ps.setInt(5, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al actualizar película: " + e.getMessage());
        }
    }


    public void borrarPelicula(int id) {
        String sqlReparto = "DELETE FROM reparto WHERE pelicula_id = ?";
        String sqlPeli = "DELETE FROM peliculas WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url)) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlReparto);
                 PreparedStatement ps2 = con.prepareStatement(sqlPeli)) {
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
            System.out.println("Error al borrar película: " + e.getMessage());
        }
    }


    public List<String> obtenerPeliculasConTotalActores() {
        List<String> resultados = new ArrayList<>();
        String sql = "SELECT p.titulo, COUNT(r.actor_id) AS total_actores " +
                "FROM peliculas p LEFT JOIN reparto r ON p.id = r.pelicula_id " +
                "GROUP BY p.id, p.titulo";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultados.add(rs.getString("titulo") + " -> " + rs.getInt("total_actores") + " actores");
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener películas con total de actores: " + e.getMessage());
        }
        return resultados;
    }


    public List<Actor> obtenerActoresDePelicula(int idPelicula) {
        List<Actor> actores = new ArrayList<>();
        String sql = "SELECT a.* FROM actores a INNER JOIN reparto r ON a.id = r.actor_id WHERE r.pelicula_id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPelicula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Actor a = new Actor(rs.getString("nombre"), rs.getString("nacionalidad"), rs.getInt("edad"));
                    a.setId(rs.getInt("id"));
                    actores.add(a);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener actores de la película: " + e.getMessage());
        }
        return actores;
    }


    public List<Pelicula> obtenerPeliculasConMasDe3Actores() {
        List<Pelicula> peliculas = new ArrayList<>();
        String sql = "SELECT p.* FROM peliculas p INNER JOIN reparto r ON p.id = r.pelicula_id " +
                "GROUP BY p.id, p.titulo, p.genero, p.duracion, p.presupuesto " +
                "HAVING COUNT(r.actor_id) > 3";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pelicula p = new Pelicula(rs.getString("titulo"), rs.getString("genero"), rs.getInt("duracion"), rs.getDouble("presupuesto"));
                p.setId(rs.getInt("id"));
                peliculas.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener películas con más de 3 actores: " + e.getMessage());
        }
        return peliculas;
    }


    public List<Pelicula> obtenerTop3PeliculasMasCaras() {
        List<Pelicula> peliculas = new ArrayList<>();
        String sql = "SELECT * FROM peliculas ORDER BY presupuesto DESC LIMIT 3";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pelicula p = new Pelicula(rs.getString("titulo"), rs.getString("genero"), rs.getInt("duracion"), rs.getDouble("presupuesto"));
                p.setId(rs.getInt("id"));
                peliculas.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener top 3 películas: " + e.getMessage());
        }
        return peliculas;
    }


    public Pelicula obtenerMasLargaPorGenero(String genero) {
        String sql = "SELECT * FROM peliculas WHERE genero = ? ORDER BY duracion DESC LIMIT 1";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, genero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pelicula p = new Pelicula(rs.getString("titulo"), rs.getString("genero"), rs.getInt("duracion"), rs.getDouble("presupuesto"));
                    p.setId(rs.getInt("id"));
                    return p;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener película más larga: " + e.getMessage());
        }
        return null;
    }


    public void inicializarTablas() {
        try (Connection con = DriverManager.getConnection(url);
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS peliculas (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "titulo TEXT, " +
                    "genero TEXT, " +
                    "duracion INTEGER, " +
                    "presupuesto REAL)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS actores (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre TEXT, " +
                    "nacionalidad TEXT, " +
                    "edad INTEGER)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS reparto (" +
                    "actor_id INTEGER, " +
                    "pelicula_id INTEGER, " +
                    "personaje TEXT, " +
                    "PRIMARY KEY (actor_id, pelicula_id), " +
                    "FOREIGN KEY (actor_id) REFERENCES actores(id), " +
                    "FOREIGN KEY (pelicula_id) REFERENCES peliculas(id))");
        } catch (SQLException e) {
            System.out.println("Error al inicializar las tablas: " + e.getMessage());
        }
    }

    public void vaciarDatos() {
        try (Connection con = DriverManager.getConnection(url);
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate("DELETE FROM reparto");
            stmt.executeUpdate("DELETE FROM peliculas");
            stmt.executeUpdate("DELETE FROM actores");
            stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='peliculas' OR name='actores'");
        } catch (SQLException e) {
            System.out.println("Error al limpiar las tablas: " + e.getMessage());
        }
    }
}