<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Gerenciamento de Pessoas - JSTL</title>
</head>
<body>
<h2>Gerenciamento de Pessoas com JSTL, Servlet e MySQL</h2>

<!-- Verifica se a lista está vazia antes de desenhar a tabela -->
<c:choose>
    <c:when test="${empty listaPessoas && not empty erro}">
        <p>${erro}</p>
        <p>Recarreggue a página.</p>
        <c:url var="urlRecarregar" value="pessoas"/>
        <a href="${urlRecarregar}">Recarregar</a> |
    </c:when>
    <c:when test="${empty listaPessoas}">
        <p>Nenhuma pessoa cadastrada até o momento.</p>
    </c:when>
    <c:otherwise>
        <table border="1" cellpadding="5">
            <thead>
            <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>Telefone</th>
                <th>Email</th>
                <th>Cidade</th>
                <th>Região</th>
                <th>Estado</th>
                <th>País</th>
                <th>Ações</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${listaPessoas}" varStatus="status">
                <tr style="${status.index % 2 == 0 ? 'background-color: #f2f2f2' : ''}">
                    <td>${p.id}</td>
                    <td><c:out value="${p.nome}"/></td>
                    <td><c:out value="${p.telefone}"/></td>
                    <td><c:out value="${p.email}"/></td>
                    <td><c:out value="${not empty p.cidade ? p.cidade.nome : '-'}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${empty p.cidade}">
                                <c:out value="Indefinida"/>
                            </c:when>
                            <c:when test="${p.cidade.nome eq 'Manaus'}">
                                <c:out value="Capital"/>
                            </c:when>
                            <c:otherwise>
                                <c:out value="Interior"/>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${not empty p.cidade.estado ? p.cidade.estado.sigla : '-'}"/></td>
                    <td><c:out value="${not empty p.cidade.estado.pais ? p.cidade.estado.pais.nome : '-'}"/></td>
                    <td>
                        <!-- Constrói a URL de edição -->
                        <c:url var="urlEditar" value="pessoas">
                            <c:param name="acao" value="editar"/>
                            <c:param name="id" value="${p.id}"/>
                        </c:url>
                        <!-- Constrói a URL de remoção -->
                        <c:url var="urlRemover" value="pessoas">
                            <c:param name="acao" value="remover"/>
                            <c:param name="id" value="${p.id}"/>
                        </c:url>

                        <a href="${urlEditar}">Editar</a> |
                        <a href="${urlRemover}" onclick="return confirm('Deseja realmente excluir ${p.nome}?');">
                            Remover
                        </a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>

        </table>
    </c:otherwise>
</c:choose>
<br>

<c:url var="urlCadastrar" value="pessoas">
    <c:param name="acao" value="cadastrar"/>
</c:url>
<a href="${urlCadastrar}">Cadastrar Nova Pessoa</a>

</body>
</html>