import dao.PeliculaDAO;
import dao.ActorDAO;
import modelo.Pelicula;
import modelo.Actor;

void main() {
    String url = "jdbc:sqlite:cine.db";

    PeliculaDAO peliDAO = new PeliculaDAO(url);
    ActorDAO actorDAO = new ActorDAO(url);

    peliDAO.inicializarTablas();
    peliDAO.vaciarDatos();

    Pelicula peliDemo = new Pelicula("Harry Potter y la piedra filosofal", "Fantasía", 152, 125000000.00);
    peliDAO.insertarPelicula(peliDemo);
    System.out.println(peliDemo);

    peliDemo.setTitulo("Harry Potter y la piedra filosofal (Extendida)");
    peliDemo.setDuracion(159);
    peliDemo.setPresupuesto(130000000.00);
    peliDAO.actualizarPelicula(peliDemo.getId(), peliDemo.getTitulo(), peliDemo.getGenero(), peliDemo.getDuracion(), peliDemo.getPresupuesto());

    peliDAO.borrarPelicula(peliDemo.getId());

    Actor actorDemo = new Actor("Daniel Radcliffe", "Reino Unido", 12);
    actorDAO.insertarActor(actorDemo);
    System.out.println(actorDemo);

    actorDemo.setEdad(36);
    actorDAO.actualizarActor(actorDemo.getId(), actorDemo.getNombre(), actorDemo.getNacionalidad(), actorDemo.getEdad());

    actorDAO.borrarActor(actorDemo.getId());

    peliDAO.obtenerPeliculasConTotalActores().forEach(System.out::println);

    peliDAO.obtenerActoresDePelicula(1).forEach(System.out::println);

    actorDAO.asignarActor(2, 1, "Papel Especial");
    peliDAO.obtenerPeliculasConMasDe3Actores().forEach(System.out::println);

    peliDAO.obtenerTop3PeliculasMasCaras().forEach(System.out::println);

    System.out.println(peliDAO.obtenerMasLargaPorGenero("Acción"));

    actorDAO.asignarActor(1, 2, "Cameo Temporal");
    actorDAO.eliminarActorDePelicula(1, 2);

    actorDAO.obtenerNumeroActoresPorNacionalidad().forEach(System.out::println);

    System.out.printf("%.2f\n", actorDAO.obtenerEdadMediaActores());

    actorDAO.obtenerActoresSinPelicula().forEach(System.out::println);
}