package com.example.literalura.v2.principal;

import com.example.literalura.v2.service.LiteraluraService;

import java.util.Scanner;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private LiteraluraService literaluraService;

    public Principal(LiteraluraService literaluraService) {
        this.literaluraService = literaluraService;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    ╔══════════════════════════════════════════════════════════════╗
                    ║                    LITERALURA - MENÚ PRINCIPAL               ║
                    ╠══════════════════════════════════════════════════════════════╣
                    ║  1 - Buscar libro por título                                 ║
                    ║  2 - Listar libros registrados                               ║
                    ║  3 - Listar autores registrados                              ║
                    ║  4 - Listar autores vivos en un determinado año              ║
                    ║  5 - Listar libros por idioma                                ║
                    ║  0 - Salir                                                   ║
                    ║                                                              ║
                    ╚══════════════════════════════════════════════════════════════╝
                    """;
            System.out.println(menu);
            System.out.print("Elige una opción: ");
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1:
                    buscarLibro();
                    break;
                case 2:
                    listarLibros();
                    break;
                case 3:
                    listarAutores();
                    break;
                case 4:
                    listarAutoresVivosEnAno();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("¡Hasta luego!");
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibro() {
        System.out.println("\n=== BUSCAR LIBRO ===");
        System.out.print("Ingresa el título del libro que deseas buscar: ");
        String titulo = teclado.nextLine();

        literaluraService.buscarLibroPorTitulo(titulo);
    }

    private void listarLibros() {
        literaluraService.listarTodosLosLibros();
    }

    private void listarLibrosPorIdioma() {
        System.out.println("\n=== LISTAR LIBROS POR IDIOMA ===");
        System.out.println("Idiomas disponibles:");
        System.out.println("es - Español");
        System.out.println("en - Inglés");
        System.out.println("fr - Francés");
        System.out.println("de - Alemán");
        System.out.println("it - Italiano");
        System.out.println("pt - Portugués");
        System.out.print("Ingresa el código del idioma: ");
        String idioma = teclado.nextLine();

        literaluraService.listarLibrosPorIdioma(idioma);
    }

    private void listarAutores() {
        literaluraService.listarAutoresRegistrados();
    }

    private void listarAutoresVivosEnAno() {
        System.out.println("\n=== BUSCAR AUTORES VIVOS EN UN AÑO ===");
        System.out.print("Ingresa el año: ");
        Integer ano = teclado.nextInt();
        teclado.nextLine();

        literaluraService.listarAutoresVivosEnAno(ano);
    }
}
