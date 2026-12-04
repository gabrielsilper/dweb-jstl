package com.github.gabriel.dao;

import com.github.gabriel.database.Conexao;
import com.github.gabriel.model.Cidade;
import com.github.gabriel.model.Estado;
import com.github.gabriel.model.Pais;
import com.github.gabriel.model.Pessoa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PessoaDAO {
    public Pessoa buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT p.id, p.nome, p.telefone, p.email,
                c.id AS cidade_id, c.nome AS cidade_nome,
                e.id AS estado_id, e.nome AS estado_nome, e.sigla AS
                estado_sigla,
                pa.id AS pais_id, pa.nome AS pais_nome, pa.sigla AS
                pais_sigla
                FROM pessoa p
                LEFT JOIN cidade c ON p.cidade_id = c.id
                LEFT JOIN estado e ON c.estado_id = e.id
                LEFT JOIN pais pa ON e.pais_id = pa.id
                WHERE p.id = ?
                """;

        try (
                Connection conn = Conexao.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPessoa(rs);
                }
            }
        }
        return null;
    }

    public List<Pessoa> listar() throws SQLException {
        List<Pessoa> lista = new ArrayList<>();
        String sql = """
                SELECT p.id, p.nome, p.telefone, p.email,
                c.id AS cidade_id, c.nome AS cidade_nome,
                e.id AS estado_id, e.nome AS estado_nome, e.sigla AS
                estado_sigla,
                pa.id AS pais_id, pa.nome AS pais_nome, pa.sigla AS
                pais_sigla
                FROM pessoa p
                LEFT JOIN cidade c ON p.cidade_id = c.id
                LEFT JOIN estado e ON c.estado_id = e.id
                LEFT JOIN pais pa ON e.pais_id = pa.id
                ORDER BY p.id
                """;
        try (Connection conn = Conexao.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                lista.add(mapearPessoa(rs));
            }
        }
        return lista;
    }

    public void inserir(Pessoa p) throws SQLException {
        String sql = "INSERT INTO pessoa (nome, telefone, email, cidade_id) VALUES (?, ?, ?, ?)";

        try (
                Connection conn = Conexao.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setString(1, p.getNome());
            stmt.setString(2, p.getTelefone());
            stmt.setString(3, p.getEmail());
            if (p.getCidade() != null && p.getCidade().getId() > 0) {
                stmt.setInt(4, p.getCidade().getId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.executeUpdate();
        }
    }

    public void atualizar(Pessoa p) throws SQLException {
        String sql = "UPDATE pessoa SET nome = ?, telefone = ?, email = ?, cidade_id = ? WHERE id = ?";
        try (
                Connection conn = Conexao.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setString(1, p.getNome());
            stmt.setString(2, p.getTelefone());
            stmt.setString(3, p.getEmail());
            if (p.getCidade() != null && p.getCidade().getId() > 0) {
                stmt.setInt(4, p.getCidade().getId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, p.getId());
            stmt.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM pessoa WHERE id = ?";
        try (Connection conn = Conexao.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    protected Pessoa mapearPessoa(ResultSet rs) throws SQLException {
        Pessoa p = new Pessoa();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setTelefone(rs.getString("telefone"));
        p.setEmail(rs.getString("email"));

        int cidadeId = rs.getInt("cidade_id");

        if (!rs.wasNull()) {
            Pais pais = new Pais();
            pais.setId(rs.getInt("pais_id"));
            pais.setNome(rs.getString("pais_nome"));
            pais.setSigla(rs.getString("pais_sigla"));

            Estado estado = new Estado();
            estado.setId(rs.getInt("estado_id"));
            estado.setNome(rs.getString("estado_nome"));
            estado.setSigla(rs.getString("estado_sigla"));
            estado.setPais(pais);

            Cidade cidade = new Cidade();
            cidade.setId(cidadeId);
            cidade.setNome(rs.getString("cidade_nome"));
            cidade.setEstado(estado);

            p.setCidade(cidade);
        }
        return p;
    }
}
