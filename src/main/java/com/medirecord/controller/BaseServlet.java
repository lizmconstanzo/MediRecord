package com.medirecord.controller;

import java.io.IOException;

import com.medirecord.model.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Clase abstracta base de los servlets de MediRecord.
 *
 * Aplica, antes de cada petición, lo que todos los controladores necesitan
 * (codificación UTF-8 y control de sesión) mediante el método plantilla
 * {@link #service(HttpServletRequest, HttpServletResponse)}. Cada servlet concreto
 * decide si exige sesión sobrescribiendo {@link #requiereSesion()} (polimorfismo)
 * y comparte los métodos auxiliares (mensajes flash, redirecciones, parseo).
 */
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected static final String ATTR_USUARIO = "usuario";
    protected static final String ATTR_EXITO = "mensajeExito";
    protected static final String ATTR_ERROR = "mensajeError";

    /** Por defecto toda página exige usuario autenticado; las públicas lo sobrescriben. */
    protected boolean requiereSesion() {
        return true;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (requiereSesion() && obtenerUsuarioId(req) <= 0) {
            redirigir(req, resp, "/login.jsp");
            return;
        }
        super.service(req, resp);
    }

    /** Id del usuario autenticado, o 0 si no hay sesión (nunca se asume un usuario por defecto). */
    protected int obtenerUsuarioId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(ATTR_USUARIO) instanceof Usuario usuario) {
            return usuario.getId();
        }
        return 0;
    }

    protected void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    protected void irA(HttpServletRequest req, HttpServletResponse resp, String vista)
            throws ServletException, IOException {
        req.getRequestDispatcher(vista).forward(req, resp);
    }

    /** Mensajes "flash": se guardan en sesión antes de redirigir y se muestran una sola vez. */
    protected void flashExito(HttpServletRequest req, String mensaje) {
        req.getSession(true).setAttribute(ATTR_EXITO, mensaje);
    }

    protected void flashError(HttpServletRequest req, String mensaje) {
        req.getSession(true).setAttribute(ATTR_ERROR, mensaje);
    }

    /** Pasa los mensajes flash de la sesión a la petición actual y los elimina de la sesión. */
    protected void trasladarMensajesFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        for (String atributo : new String[] { ATTR_EXITO, ATTR_ERROR }) {
            Object valor = session.getAttribute(atributo);
            if (valor != null) {
                req.setAttribute(atributo, valor);
                session.removeAttribute(atributo);
            }
        }
    }

    protected static int parseEntero(String valor, int valorPorDefecto) {
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return valorPorDefecto;
        }
    }

    protected static String textoLimpio(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
