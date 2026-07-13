package com.tictactoe;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet(name = "InitServlet", value = "/start")
public class InitServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Создание новой сессии
        HttpSession currentSession = req.getSession(true);

        // Создание игрового поля
        Field field = new Field();

        // ✅ Очищаем ВСЕ флаги состояния игры
        currentSession.removeAttribute("winner");
        currentSession.removeAttribute("draw");

        // Получение списка значений поля
        List<Sign> data = field.getFieldData();

        // Добавление в сессию параметров поля
        currentSession.setAttribute("field", field);
        currentSession.setAttribute("data", data);

        // Перенаправление запроса на страницу index.jsp
        getServletContext().getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
