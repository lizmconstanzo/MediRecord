package com.medirecord.controller;

import java.io.IOException;

import com.medirecord.model.Usuario;
import com.medirecord.service.UsuarioService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        irA(request, response, "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String correo = request.getParameter("correo");
        String password = request.getParameter("password");

        if (correo == null || password == null || correo.trim().isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Completa todos los campos.");
            irA(request, response, "/login.jsp");
            return;
        }

        Usuario usuario = usuarioService.autenticar(correo, password);
        if (usuario == null) {
            request.setAttribute("error", "Correo o contraseña incorrectos.");
            irA(request, response, "/login.jsp");
            return;
        }

        HttpSession session = request.getSession();
        request.changeSessionId(); // evita fijación de sesión
        session.setAttribute(ATTR_USUARIO, usuario);

        redirigir(request, response, "/medicamentos");
    }
}
