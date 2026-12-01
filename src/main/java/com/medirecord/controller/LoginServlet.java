package com.medirecord.controller;

import com.medirecord.dao.UsuarioDAO;
import com.medirecord.model.Usuario;
import com.medirecord.util.PasswordUtil;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

private UsuarioDAO usuarioDAO = new UsuarioDAO();

@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

request.getRequestDispatcher("/login.jsp").forward(request, response);
}

@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

String correo = request.getParameter("correo");
String password = request.getParameter("password");

if (correo == null || password == null ||
correo.trim().isEmpty() || password.isEmpty()) {

request.setAttribute("error", "Completa todos los campos.");
request.getRequestDispatcher("/login.jsp").forward(request, response);
return;
}

Usuario usuario = usuarioDAO.buscarPorCorreo(correo);

if (usuario == null || !PasswordUtil.verificar(password, usuario.getPasswordHash())) {

    request.setAttribute("error", "Correo o contraseña incorrectos.");
    request.getRequestDispatcher("/login.jsp").forward(request, response);
    return;
}

HttpSession session = request.getSession();
request.changeSessionId();

usuario.setPasswordHash(null);

session.setAttribute("usuario", usuario);
session.setAttribute("usuarioId", usuario.getId());

response.sendRedirect(request.getContextPath() + "/medicamentos");

}

}