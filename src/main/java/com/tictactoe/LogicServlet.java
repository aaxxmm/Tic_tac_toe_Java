package com.tictactoe;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "LogicServlet", value = "/logic")
public class LogicServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession currentSession = req.getSession();
        Field field = extractField(currentSession);
        int index = getSelectedIndex(req);
        Sign currentSign = field.getField().get(index);

        // Если ячейка занята — ничего не делаем
        if (Sign.EMPTY != currentSign) {
            RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/index.jsp");
            dispatcher.forward(req, resp);
            return;
        }

        // Ставим крестик
        field.getField().put(index, Sign.CROSS);

        // Проверяем победу крестиков
        if (checkWin(resp, currentSession, field)) {
            return;
        }

        // Получаем пустую ячейку для хода нолика
        int emptyFieldIndex = field.getEmptyFieldIndex();

        // Если есть пустая ячейка — ставим нолик
        if (emptyFieldIndex >= 0) {
            field.getField().put(emptyFieldIndex, Sign.NOUGHT);

            // Проверяем победу ноликов
            if (checkWin(resp, currentSession, field)) {
                return;
            }

            // Обновляем данные в сессии (если игра продолжается)
            currentSession.setAttribute("data", field.getFieldData());
            currentSession.setAttribute("field", field);
            resp.sendRedirect("/index.jsp");
        }
        // Если пустой ячейки нет и никто не победил — это ничья
        else {
            // Убираем winner, если он был установлен (на всякий случай)
            currentSession.removeAttribute("winner");
            // Устанавливаем флаг ничьей
            currentSession.setAttribute("draw", true);
            // Обновляем данные
            currentSession.setAttribute("data", field.getFieldData());
            // Редирект
            resp.sendRedirect("/index.jsp");
        }
    }

    private int getSelectedIndex(HttpServletRequest request) {
        String click = request.getParameter("click");
        if (click == null || !click.matches("\\d+")) {
            return 0;
        }
        int index = Integer.parseInt(click);
        return (index >= 0 && index <= 8) ? index : 0;
    }

    private Field extractField(HttpSession currentSession) {
        Object fieldAttribute = currentSession.getAttribute("field");
        if (fieldAttribute == null || !(fieldAttribute instanceof Field)) {
            currentSession.invalidate();
            throw new RuntimeException("Session is broken, try one more time");
        }
        return (Field) fieldAttribute;
    }

    /**
     * Метод проверяет победу.
     * Возвращает true, если игра окончена (победа или ничья)
     */
    private boolean checkWin(HttpServletResponse response, HttpSession currentSession, Field field) throws IOException {
        Sign winner = field.checkWin();
        List<Sign> data = field.getFieldData();
        currentSession.setAttribute("data", data);

        // Только проверяем победу, ничью НЕ обрабатываем здесь
        if (Sign.CROSS == winner || Sign.NOUGHT == winner) {
            currentSession.setAttribute("winner", winner);
            // Убираем флаг ничьей, если был
            currentSession.removeAttribute("draw");
            response.sendRedirect("/index.jsp");
            return true;
        }

        // Ничья обрабатывается только в основном методе doGet()
        return false;
    }
}