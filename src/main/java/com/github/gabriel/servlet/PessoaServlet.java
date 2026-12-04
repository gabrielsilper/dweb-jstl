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
        String acao = req.getParameter("acao");
        if (acao == null) {
            acao = "listar";
        }
        try {
            if (acao.equals("listar")) {
                req.setAttribute("listaPessoas", pessoaDAO.listar());
                req.getRequestDispatcher("pessoas.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException("Erro ao listar pessoas", e);
        }
    }
}
