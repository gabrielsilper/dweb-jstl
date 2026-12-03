package com.github.gabriel.servlet;

import com.github.gabriel.dao.PessoaDAO;
import com.github.gabriel.model.Pessoa;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

public class PessoaServlet extends HttpServlet {
    private final PessoaDAO pessoaDAO;

    public PessoaServlet(PessoaDAO pessoaDAO) {
        this.pessoaDAO = pessoaDAO;
    }

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {
        try {
            String id = req.getParameter("id");

            req.setAttribute("tituloPagina", "Perfil da Pessoa");

            if (id != null && !id.isBlank()) {
                int idInteger = Integer.parseInt(id);
                Pessoa pessoa = pessoaDAO.buscarPorId(idInteger);
                req.setAttribute("pessoaDestaque", pessoa);
            }

            req.getRequestDispatcher("detalhe.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Erro ao acessar o banco de dados", e);
        }
    }
}
