package com.example.dynamicendpoint.controller;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.*;

@RestController
@RequestMapping("/api")
public class GenericCrudController {

    @Autowired
    private DataSource dataSource;

    private List<String> tables = new ArrayList<>();

    @PostConstruct
    public void init() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        SqlRowSet rowSet = jdbc.queryForRowSet("SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'");
        while (rowSet.next()) {
            tables.add(rowSet.getString("table_name"));
        }
    }

    // GET all rows from a table
    @GetMapping("/{table}")
    public List<Map<String, Object>> getAll(@PathVariable String table) {
        if (!tables.contains(table)) throw new IllegalArgumentException("Table not found");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        return jdbc.queryForList("SELECT * FROM " + table);
    }

    // GET row by ID (assuming 'id' column)
    @GetMapping("/{table}/{id}")
    public Map<String, Object> getById(@PathVariable String table, @PathVariable int id) {
        if (!tables.contains(table)) throw new IllegalArgumentException("Table not found");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        return jdbc.queryForMap("SELECT * FROM " + table + " WHERE id = ?", id);
    }

    // Simple POST insert (assuming all columns are provided in body)
    @PostMapping("/{table}")
    public String addRow(@PathVariable String table, @RequestBody Map<String, Object> body) {
        if (!tables.contains(table)) throw new IllegalArgumentException("Table not found");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        String columns = String.join(",", body.keySet());
        String values = String.join(",", Collections.nCopies(body.size(), "?"));
        jdbc.update("INSERT INTO " + table + " (" + columns + ") VALUES (" + values + ")", body.values().toArray());
        return "OK";
    }

    // Simple DELETE by ID
    @DeleteMapping("/{table}/{id}")
    public String deleteRow(@PathVariable String table, @PathVariable int id) {
        if (!tables.contains(table)) throw new IllegalArgumentException("Table not found");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("DELETE FROM " + table + " WHERE id = ?", id);
        return "Deleted";
    }
}