package com.tictactoe;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "RestartServlet", value = "/restart")
public class RestartServlet extends HttpServlet {

    // ✅ Добавляем поддержку GET (на случай, если кто-то перейдёт по ссылке)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Инвалидируем сессию и перенаправляем на /start
        req.getSession().invalidate();
        resp.sendRedirect("/start");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Инвалидируем сессию и перенаправляем на /start
        req.getSession().invalidate();
        resp.sendRedirect("/start");
    }
}