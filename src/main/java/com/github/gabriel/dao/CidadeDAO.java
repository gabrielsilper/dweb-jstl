package com.github.gabriel.dao;

import com.github.gabriel.database.Conexao;
import com.github.gabriel.model.Cidade;
import com.github.gabriel.model.Estado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CidadeDAO {
    public List<Cidade> listar() throws SQLException {
        List<Cidade> lista = new ArrayList<>();
        String sql = """
                SELECT c.id, c.nome, e.id AS estado_id, e.sigla AS estado_sigla
                FROM cidade c
                INNER JOIN estado e ON c.estado_id = e.id
                ORDER BY c.nome
                """;
        try (
                Connection conn = Conexao.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                Estado estado = new Estado();
                estado.setId(rs.getInt("estado_id"));
                estado.setSigla(rs.getString("estado_sigla"));

                Cidade cidade = new Cidade();
                cidade.setId(rs.getInt("id"));
                cidade.setNome(rs.getString("nome"));
                cidade.setEstado(estado);

                lista.add(cidade);
            }
        }
        return lista;
    }
}
