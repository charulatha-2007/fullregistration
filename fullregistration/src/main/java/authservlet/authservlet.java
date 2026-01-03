package authservlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet implementation class authservlet
 */
@WebServlet("/authservlet")
public class authservlet extends HttpServlet {
	Connection con;

    // init()
    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/userdb?useSSL=false&serverTimezone=UTC",
                "root",
                "root"
            );
            System.out.println("DB CONNECTED");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // service()
    @Override
    public void service(ServletRequest request, ServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (con == null) {
            out.println("<h3>Database connection failed</h3>");
            return;
        }

        String action = request.getParameter("action");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {

            if ("register".equals(action)) {

                PreparedStatement ps =
                        con.prepareStatement("INSERT INTO users VALUES (?, ?)");
                ps.setString(1, username);
                ps.setString(2, password);
                ps.executeUpdate();

                out.println("<h2>Registration Successful</h2>");
                out.println("<a href='login.html'>Login</a>");
            }

            else if ("login".equals(action)) {

                PreparedStatement ps =
                        con.prepareStatement(
                                "SELECT * FROM users WHERE username=? AND password=?");

                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    out.println("<h2>Welcome, " + username + "</h2>");
                } else {
                    out.println("<h2>Invalid Login</h2>");
                    out.println("<a href='login.html'>Try Again</a>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error occurred</h3>");
        }
    }

    // destroy()
    @Override
    public void destroy() {
        try {
            if (con != null)
                con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}