package com.github.gabriel;

import com.github.gabriel.dao.CidadeDAO;
import com.github.gabriel.dao.PessoaDAO;
import com.github.gabriel.servlet.PessoaServlet;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class Main {
    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8081);
        tomcat.getConnector();

        String webapp = new File("src/main/webapp").getAbsolutePath();
        Context context = tomcat.addWebapp("", webapp);

        String nomeServlet = "PessoaServlet";

        PessoaDAO pessoaDAO = new PessoaDAO();
        CidadeDAO cidadeDAO = new CidadeDAO();

        PessoaServlet pessoaServlet = new PessoaServlet(pessoaDAO, cidadeDAO);

        Tomcat.addServlet(context, nomeServlet, pessoaServlet);
        context.addServletMappingDecoded("/pessoas", nomeServlet);

        System.out.println("Servidor rodando em: http://localhost:8081/");
        tomcat.start();
        tomcat.getServer().await();
    }
}