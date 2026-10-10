package es.ugr.tienda.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class ExportService {

    private final JdbcTemplate jdbcTemplate;

    public ExportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String exportProducts() {
        List<String> statements = jdbcTemplate.queryForList("SCRIPT TABLE PRODUCTS", String.class);

        StringBuilder sb = new StringBuilder();
        sb.append("-- Exportación de la tabla PRODUCTS\n");
        sb.append("-- Generado el ").append(LocalDateTime.now()).append("\n\n");
        for (String statement : statements) {
            sb.append(statement).append("\n");
        }
        return sb.toString();
    }
}
