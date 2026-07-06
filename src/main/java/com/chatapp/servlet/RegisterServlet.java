package com.chatapp.servlet;

import com.chatapp.dao.UserDao;
import com.chatapp.model.User;
import com.chatapp.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.sendRedirect("index.html?error=Username and password cannot be empty");
            return;
        }

        username = username.trim();
        if (username.length() < 3 || username.length() > 20) {
            response.sendRedirect("index.html?error=Username must be between 3 and 20 characters");
            return;
        }

        if (password.length() < 6) {
            response.sendRedirect("index.html?error=Password must be at least 6 characters");
            return;
        }

        try {
            if (userDao.findByUsername(username) != null) {
                response.sendRedirect("index.html?error=Username already exists");
                return;
            }

            String passwordHash = PasswordUtil.hashPassword(password);
            User user = new User(0, username, passwordHash);
            userDao.createUser(user);

            response.sendRedirect("index.html?success=Registration successful! Please log in.");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("index.html?error=Database error occurred: " + e.getMessage());
        }
    }
}
