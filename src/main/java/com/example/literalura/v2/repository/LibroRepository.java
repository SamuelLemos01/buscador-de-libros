package com.example.literalura.v2.repository;

import com.example.literalura.v2.model.AutorInfo;
import com.example.literalura.v2.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    @Query("SELECT l.autor, l.anoNacimiento, l.anoFallecimiento, " +
            "COUNT(l.id) as numeroLibros " +
            "FROM Libro l " +
            "GROUP BY l.autor, l.anoNacimiento, l.anoFallecimiento")
    List<Object[]> findAutoresConLibros();

    @Query("SELECT l FROM Libro l WHERE l.idioma = :idioma")
    List<Libro> findByIdioma(String idioma);

    @Query("SELECT DISTINCT l FROM Libro l WHERE " +
            "l.anoNacimiento <= :ano AND " +
            "(l.anoFallecimiento IS NULL OR l.anoFallecimiento >= :ano)")
    List<Libro> findAutoresVivosEnAno(Integer ano);
}
