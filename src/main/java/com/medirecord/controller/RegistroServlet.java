package com.medirecord.controller;

import java.io.IOException;

import com.medirecord.service.UsuarioService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/registro")
public class RegistroServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        irA(request, response, "/registro.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String error = usuarioService.registrar(
                request.getParameter("nombre"),
                request.getParameter("correo"),
                request.getParameter("password"));

        if (error != null) {
            request.setAttribute("error", error);
            irA(request, response, "/registro.jsp");
            return;
        }
        redirigir(request, response, "/login.jsp?registro=exitoso");
    }
}

