package gtics;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
class Games {

    private static final String READ = """
        SELECT j.nombre, j.descripcion, j.precio, j.image,
               g.nombre AS genero, p.nombre AS plataforma,
               e.nombre AS editora, d.nombre AS distribuidora
        FROM juegos j
        LEFT JOIN generos g ON g.idgenero = j.idgenero
        LEFT JOIN plataformas p ON p.idplataforma = j.idplataforma
        LEFT JOIN editoras e ON e.ideditora = j.ideditora
        LEFT JOIN distribuidoras d ON d.iddistribuidora = j.iddistribuidora
        """;

    private final JdbcClient db;

    Games(JdbcClient db) {
        this.db = db;
    }

    List<Orders.View> listar() {
        return db.sql(READ + " ORDER BY j.idjuego")
            .query(Orders.View.class)
            .list();
    }

    Optional<Orders.View> obtener(int id) {
        return db.sql(READ + " WHERE j.idjuego = ?")
            .param(id)
            .query(Orders.View.class)
            .optional();
    }

    int crear(Orders.Input juego) {
        var key = new GeneratedKeyHolder();
        db.sql("""
            INSERT INTO juegos (nombre, descripcion, precio, image,
                                idgenero, idplataforma, ideditora, iddistribuidora)
            VALUES (:nombre, :descripcion, :precio, :image,
                    :idgenero, :idplataforma, :ideditora, :iddistribuidora)
            """)
            .paramSource(parametros(juego))
            .update(key, "idjuego");
        return key.getKey().intValue();
    }

    boolean actualizar(int id, Orders.Input juego) {
        return db.sql("""
            UPDATE juegos
            SET nombre = :nombre, descripcion = :descripcion, precio = :precio, image = :image,
                idgenero = :idgenero, idplataforma = :idplataforma,
                ideditora = :ideditora, iddistribuidora = :iddistribuidora
            WHERE idjuego = :id
            """)
            .paramSource(parametros(juego).addValue("id", id))
            .update() == 1;
    }

    private MapSqlParameterSource parametros(Orders.Input juego) {
        return new MapSqlParameterSource()
            .addValue("nombre", juego.nombre())
            .addValue("descripcion", juego.descripcion())
            .addValue("precio", juego.precio())
            .addValue("image", juego.image())
            .addValue("idgenero", juego.idgenero())
            .addValue("idplataforma", juego.idplataforma())
            .addValue("ideditora", juego.ideditora())
            .addValue("iddistribuidora", juego.iddistribuidora());
    }
}
