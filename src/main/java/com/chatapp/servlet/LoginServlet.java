package com.chatapp.servlet;

import com.chatapp.dao.UserDao;
import com.chatapp.exception.AuthException;
import com.chatapp.model.User;
import com.chatapp.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                throw new AuthException("Username and password are required");
            }

            username = username.trim();
            authenticate(username, password);

            // Set session attribute
            request.getSession(true).setAttribute("username", username);
            response.sendRedirect("chat.html");

        } catch (AuthException e) {
            response.sendRedirect("index.html?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("index.html?error=" + URLEncoder.encode("Database error: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void authenticate(String username, String password) throws AuthException, SQLException {
        User user = userDao.findByUsername(username);
        if (user == null) {
            throw new AuthException("Invalid username or password");
        }

        String hashedInput = PasswordUtil.hashPassword(password);
        if (!user.getPasswordHash().equals(hashedInput)) {
            throw new AuthException("Invalid username or password");
        }
    }
}
