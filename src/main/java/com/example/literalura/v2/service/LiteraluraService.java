package com.example.literalura.v2.service;

import com.example.literalura.v2.dto.DatosAutor;
import com.example.literalura.v2.dto.DatosBusqueda;
import com.example.literalura.v2.dto.DatosLibro;
import com.example.literalura.v2.model.AutorInfo;
import com.example.literalura.v2.model.Libro;
import com.example.literalura.v2.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LiteraluraService {

    @Autowired
    public LibroRepository libroRepository;

    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/";

    public void buscarLibroPorTitulo(String titulo) {
        try {
            var json = consumoAPI.obtenerDatos(URL_BASE + "books/?search=" + titulo.replace(" ", "%20"));
            DatosBusqueda datosBusqueda = conversor.obtenerDatos(json, DatosBusqueda.class);

            if (datosBusqueda.resultados().isEmpty()) {
                System.out.println("No se encontraron libros con el título: " + titulo);
                return;
            }

            // Tomar el primer resultado
            DatosLibro datosLibro = datosBusqueda.resultados().get(0);

            // Verificar si el libro ya existe
            Optional<Libro> libroExistente = libroRepository.findAll().stream()
                    .filter(l -> l.getTitulo().equalsIgnoreCase(datosLibro.titulo()))
                    .findFirst();

            if (libroExistente.isPresent()) {
                System.out.println("El libro ya está registrado en la base de datos.");
                return;
            }

            // Procesar autor
            AutorInfo autorInfo = procesarAutor(datosLibro.autores());


            // Obtener el primer idioma disponible
            String idioma = datosLibro.idiomas().isEmpty() ? "en" : datosLibro.idiomas().get(0);

            Libro libro = new Libro(datosLibro.titulo(), autorInfo.nombre(), idioma,
                    datosLibro.numeroDescargas(), autorInfo.anoNacimiento(),
                    autorInfo.anoFallecimiento());

            System.out.println("Libro guardado exitosamente:");
            System.out.println("Título: " + datosLibro.titulo());
            System.out.println("Autor: " + autorInfo.nombre());
            System.out.println("Idioma: " + idioma);
            System.out.println("Número de descargas: " + datosLibro.numeroDescargas());

            libroRepository.save(libro);

        } catch (Exception e) {
            System.out.println("Error al buscar el libro: " + e.getMessage());
        }
    }

    private AutorInfo procesarAutor(List<DatosAutor> datosAutores) {
        if (datosAutores.isEmpty()) {
            return new AutorInfo("Autor desconocido", null, null);
        }

        DatosAutor datosAutor = datosAutores.get(0);
        String nombreCompleto = datosAutor.nombre();

        // Separar apellido y nombre
        String[] nombres = nombreCompleto.split(" ");
        String autorFormateado;
        if (nombres.length > 1) {
            String apellido = nombres[nombres.length - 1];
            String nombre = String.join(" ", java.util.Arrays.copyOf(nombres, nombres.length - 1));
            autorFormateado = apellido + ", " + nombre;
        } else {
            autorFormateado = nombreCompleto;
        }

        return new AutorInfo(autorFormateado, datosAutor.anoNacimiento(), datosAutor.anoFallecimiento());
    }

    public void listarTodosLosLibros() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la base de datos.");
            return;
        }

        System.out.println("\n=== LIBROS REGISTRADOS ===");
        for (Libro libro : libros) {
            System.out.println("Título: " + libro.getTitulo());
            System.out.println("Autor: " + libro.getAutor());
            System.out.println("Idioma: " + libro.getIdioma());
            System.out.println("Número de descargas: " + libro.getNumeroDescargas());
            System.out.println("---");
        }
    }

    public void listarAutoresRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay autores registrados en la base de datos.");
            return;
        }

        List<String> autores = libros.stream()
                .map(Libro::getAutor)
                .distinct()
                .toList();

        System.out.println("\n=== AUTORES REGISTRADOS ===");
        for (String autor : autores) {
            System.out.println("Autor: " + autor);

            List<Libro> librosDelAutor = libros.stream()
                    .filter(libro -> libro.getAutor().equals(autor))
                    .toList();

            Libro primerLibro = librosDelAutor.get(0);
            if (primerLibro.getAnoNacimiento() != null) {
                System.out.println("Fecha de nacimiento: " + primerLibro.getAnoNacimiento());
            }
            if (primerLibro.getAnoFallecimiento() != null) {
                System.out.println("Fecha de fallecimiento: " + primerLibro.getAnoFallecimiento());
            }

            List<String> titulosLibros = librosDelAutor.stream()
                    .map(Libro::getTitulo)
                    .toList();
            System.out.println("Libros: " + titulosLibros);
            System.out.println("---");
        }
    }

    public void listarAutoresVivosEnAno(Integer ano) {
        List<Libro> libros = libroRepository.findAutoresVivosEnAno(ano);
        if (libros.isEmpty()) {
            System.out.println("No hay autores vivos registrados para el año " + ano);
            return;
        }

        List<String> autores = libros.stream()
                .map(Libro::getAutor)
                .distinct()
                .toList();

        System.out.println("\n=== AUTORES VIVOS EN " + ano + " ===");
        for (String autor : autores) {
            System.out.println("Autor: " + autor);

            List<Libro> librosDelAutor = libros.stream()
                    .filter(libro -> libro.getAutor().equals(autor))
                    .toList();

            Libro primerLibro = librosDelAutor.get(0);
            if (primerLibro.getAnoNacimiento() != null) {
                System.out.println("Fecha de nacimiento: " + primerLibro.getAnoNacimiento());
            }
            if (primerLibro.getAnoFallecimiento() != null) {
                System.out.println("Fecha de fallecimiento: " + primerLibro.getAnoFallecimiento());
            }

            List<String> titulosLibros = librosDelAutor.stream()
                    .map(Libro::getTitulo)
                    .toList();
            System.out.println("Libros: " + titulosLibros);
            System.out.println("---");
        }
    }

    public void listarLibrosPorIdioma(String idioma) {
        List<Libro> libros = libroRepository.findByIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("No hay libros en idioma '" + idioma + "' registrados.");
            return;
        }

        System.out.println("\n=== LIBROS EN " + idioma.toUpperCase() + " ===");
        for (Libro libro : libros) {
            System.out.println("Título: " + libro.getTitulo());
            System.out.println("Autor: " + libro.getAutor());
            System.out.println("Número de descargas: " + libro.getNumeroDescargas());
            System.out.println("---");
        }
    }
}