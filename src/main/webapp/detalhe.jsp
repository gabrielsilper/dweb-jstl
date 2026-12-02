<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="pt-br">
    <head>
        <meta charset="UTF-8">
        <title>${tituloPagina}</title>
    </head>
    <body>
        <h2>${tituloPagina}</h2>
        <!-- Navegação por propriedades (chama getNome(), getEmail(), etc.) -->
        <p><strong>Nome:</strong> ${pessoaDestaque.nome}</p>
        <p><strong>Telefone:</strong> ${pessoaDestaque.telefone}</p>
        <p><strong>E-mail:</strong> ${pessoaDestaque.email}</p>

        <!-- Operador ternário e 'empty' para tratar cidade nula com segurança -->
        <p><strong>Cidade:</strong> ${not empty pessoaDestaque.cidade ? pessoaDestaque.cidade.nome : 'Não informada'}</p>
        <p><strong>Estado:</strong> ${not empty pessoaDestaque.cidade.estado ? pessoaDestaque.cidade.estado.sigla : '-'}</p>
    </body>
</html>