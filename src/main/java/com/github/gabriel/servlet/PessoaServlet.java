package com.github.gabriel.servlet;

import com.github.gabriel.dao.CidadeDAO;
import com.github.gabriel.dao.PessoaDAO;
import com.github.gabriel.model.Cidade;
import com.github.gabriel.model.Pessoa;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

public class PessoaServlet extends HttpServlet {
    private final PessoaDAO pessoaDAO;
    private final CidadeDAO cidadeDAO;

    public PessoaServlet(PessoaDAO pessoaDAO, CidadeDAO cidadeDAO) {
        this.pessoaDAO = pessoaDAO;
        this.cidadeDAO = cidadeDAO;
    }

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {
        String acao = req.getParameter("acao");

        try {
            switch (acao) {
                case "cadastrar" -> {
                    req.setAttribute("listaCidades", cidadeDAO.listar());
                    req.getRequestDispatcher("cadastro.jsp").forward(req, resp);
                }
                case "editar" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    req.setAttribute("pessoa", pessoaDAO.buscarPorId(id));
                    req.setAttribute("listaCidades", cidadeDAO.listar());
                    req.getRequestDispatcher("cadastro.jsp").forward(req, resp);
                }
                case "remover" -> {
                    String idParam = req.getParameter("id");
                    if (idParam != null && !idParam.isEmpty()) {
                        int id = Integer.parseInt(idParam);
                        pessoaDAO.remover(id);
                    }

                    resp.sendRedirect("pessoas");
                }
                case null, default -> {
                    req.setAttribute("listaPessoas", pessoaDAO.listar());
                    req.getRequestDispatcher("pessoas.jsp").forward(req, resp);
                }
            }
        } catch (SQLException e) {
            req.setAttribute("erro", "Erro ao listar pessoas");
            req.getRequestDispatcher("pessoas.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            req.setAttribute("erro", "ID informado não é um número inteiro");
            req.getRequestDispatcher("pessoas.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("erro", "Erro inesperado!");
            req.getRequestDispatcher("pessoas.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String acao = req.getParameter("acao");

        if ("salvar".equals(acao)) {
            String idParam = req.getParameter("id");
            String nome = req.getParameter("nome");
            String telefone = req.getParameter("telefone");
            String email = req.getParameter("email");
            String cidadeIdParam = req.getParameter("cidadeId");

            if (nome == null || nome.isBlank()) {
                req.setAttribute("erro", "O nome é obrigatório!");
                req.getRequestDispatcher("cadastro.jsp").forward(req, resp);
                return;
            }

            Pessoa pessoa = new Pessoa();
            pessoa.setNome(nome);
            pessoa.setTelefone(telefone);
            pessoa.setEmail(email);

            if (cidadeIdParam != null && !cidadeIdParam.isEmpty()) {
                Cidade cidade = new Cidade();
                cidade.setId(Integer.parseInt(cidadeIdParam));
                pessoa.setCidade(cidade);
            }
            try {
                if (idParam != null && !idParam.trim().isEmpty()) {
                    pessoa.setId(Integer.parseInt(idParam));
                    pessoaDAO.atualizar(pessoa);
                } else {
                    pessoaDAO.inserir(pessoa);
                }

                resp.sendRedirect("pessoas");
            } catch (SQLException e) {
                throw new ServletException("Erro ao salvar pessoa no banco de dados", e);
            }
        }
    }
}
