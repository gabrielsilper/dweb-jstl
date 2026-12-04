<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
         language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>${not empty pessoa ? 'Editar Pessoa' : 'Cadastro de Pessoas'} - JSTL</title>
</head>
<body>
<h2>${not empty pessoa ? 'Editar Pessoa' : 'Cadastro de Pessoas'}</h2>

<c:if test="${not empty erro}">
    <p>
        ${erro}
    </p>
</c:if>

<form method="POST" action="pessoas" accept-charset="UTF-8">
    <!-- Campo oculto: vazio no cadastro; preenchido com o ID do banco na edição -->
    <input type="hidden" name="id" value="${pessoa.id}">

    <label for="nome">Nome:</label><br>
    <input type="text" id="nome" name="nome" value="${pessoa.nome}" required><br><br>

    <label for="telefone">Telefone:</label><br>
    <input type="text" id="telefone" name="telefone" value="${pessoa.telefone}" required><br><br>

    <label for="email">Email:</label><br>
    <input type="email" id="email" name="email" value="${pessoa.email}" required>
    <br><br>

    <label for="cidade">Cidade:</label><br>
    <select id="cidade" name="cidadeId">
        <option value="">Selecione uma cidade...</option>
        <c:forEach var="c" items="${listaCidades}">
            <option value="${c.id}" ${pessoa.cidade.id == c.id ?'selected' : ''}>
                <c:out value="${c.nome}"/>
                (<c:out value="${c.estado.sigla}"/>)
            </option>
        </c:forEach>
    </select>
    <br><br>

    <button type="submit" name="acao" value="salvar">
        ${not empty pessoa ? 'Atualizar' : 'Cadastrar'}
    </button>

    <c:url var="urlCancelar" value="pessoas"/>
    <a href="${urlCancelar}">Cancelar</a>
</form>
</body>
</html>