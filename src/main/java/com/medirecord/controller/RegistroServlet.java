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

@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

private UsuarioDAO usuarioDAO = new UsuarioDAO();

@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

request.getRequestDispatcher("/registro.jsp").forward(request, response);
}

@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

String nombre = request.getParameter("nombre");
String correo = request.getParameter("correo");
String password = request.getParameter("password");

if (nombre == null || correo == null || password == null ||
nombre.trim().isEmpty() || correo.trim().isEmpty() || password.isEmpty()) {

request.setAttribute("error", "Todos los campos son obligatorios.");
request.getRequestDispatcher("/registro.jsp").forward(request, response);
return;
}

if (usuarioDAO.buscarPorCorreo(correo) != null) {

request.setAttribute("error", "Este correo ya está registrado.");
request.getRequestDispatcher("/registro.jsp").forward(request, response);
return;
}

Usuario usuario = new Usuario();

usuario.setNombre(nombre);
usuario.setCorreo(correo);
usuario.setPasswordHash(PasswordUtil.encriptar(password));
usuario.setRol("USER");

if (usuarioDAO.registrar(usuario)) {

    response.sendRedirect(request.getContextPath() + "/login.jsp?registro=exitoso");

} else {

    request.setAttribute("error", "No se pudo registrar el usuario.");
    request.getRequestDispatcher("/registro.jsp").forward(request, response);
}

}

}