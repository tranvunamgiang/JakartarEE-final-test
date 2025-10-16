package com.example.jspfinal.cotroller; // <-- SỬA LỖI CHÍNH TẢ

import com.example.jspfinal.dao.PlayerDAO;
import com.example.jspfinal.entity.PlayerIndex;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/player")
public class PlayerServlet extends HttpServlet {
    private PlayerDAO playerDAO;

    @Override
    public void init() {
        playerDAO = new PlayerDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Thêm dòng này để xử lý tiếng Việt
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "add"; // Mặc định
        }

        try {
            switch (action) {
                case "update":
                    updatePlayer(request, response);
                    break;
                default:
                    addPlayer(request, response);
                    break;
            }
        } catch (Exception e) {
            // Ném lỗi để server có thể xử lý
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list"; // Mặc định là hiển thị danh sách
        }

        try {
            switch (action) {
                case "edit":
                    showEditForm(request, response);
                    break;
                case "delete":
                    deletePlayer(request, response);
                    break;
                default:
                    listPlayers(request, response);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void listPlayers(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<PlayerIndex> playerList = playerDAO.getAllPlayerIndex();
        request.setAttribute("playerList", playerList);
        request.getRequestDispatcher("player.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        PlayerIndex playerToEdit = playerDAO.getPlayerIndexById(id);
        request.setAttribute("playerToEdit", playerToEdit);
        listPlayers(request, response);
    }

    private void addPlayer(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            String playerName = request.getParameter("playerName");
            int playerAge = Integer.parseInt(request.getParameter("playerAge"));
            String indexName = request.getParameter("indexName");
            float value = Float.parseFloat(request.getParameter("value"));

            String errorMessage = validateData(playerName, playerAge, value, indexName);
            if (errorMessage != null) {
                // Nếu có lỗi, gửi lỗi lại và hiển thị form
                request.setAttribute("errorMessage", errorMessage);
                listPlayers(request, response);
                return;
            }

            playerDAO.addPlayer(playerName, playerAge, indexName, value);
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Tuổi và Giá trị phải là số.");
            listPlayers(request, response);
            return;
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Lỗi CSDL: " + e.getMessage());
            listPlayers(request, response);
            return;
        }
        response.sendRedirect("player");
    }

    private void updatePlayer(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String playerName = request.getParameter("playerName");
            int playerAge = Integer.parseInt(request.getParameter("playerAge"));
            String indexName = request.getParameter("indexName");
            float value = Float.parseFloat(request.getParameter("value"));

            // Thêm validate cho update
            String errorMessage = validateData(playerName, playerAge, value, indexName);
            if (errorMessage != null) {
                request.setAttribute("errorMessage", errorMessage);
                PlayerIndex playerToEdit = new PlayerIndex(id, playerName, playerAge, indexName, value);
                request.setAttribute("playerToEdit", playerToEdit); // Giữ lại dữ liệu người dùng đã nhập
                listPlayers(request, response);
                return;
            }

            playerDAO.updatePlayerIndex(id, playerName, playerAge, indexName, value);

        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Tuổi và Giá trị phải là số.");
            listPlayers(request, response);
            return;
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Lỗi khi cập nhật: " + e.getMessage());
            listPlayers(request, response);
            return;
        }
        response.sendRedirect("player");
    }

    private void deletePlayer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            // Sửa lại tên phương thức cho đúng
            playerDAO.deletePlayerIndexById(id);
        } catch (Exception e) {
            // In lỗi ra console để debug
            System.err.println("Lỗi khi xóa: " + e.getMessage());
            e.printStackTrace();
        }
        response.sendRedirect("player");
    }

    private String validateData(String name, int age, float value, String indexName) {
        if (name == null || name.trim().isEmpty()) {
            return "Tên cầu thủ không được để trống.";
        }
        if (age <= 0 || age > 100) {
            return "Tuổi không hợp lệ (phải từ 1-100).";
        }
        if (indexName == null || indexName.trim().isEmpty()){
            return "Chỉ số không được để trống";
        }
        if ("speed".equals(indexName) && (value < 10 || value > 100)) {
            return "Giá trị của 'speed' phải từ 10 đến 100.";
        }
        if ("strength".equals(indexName) && (value < 0 || value > 100)) {
            return "Giá trị của 'strength' phải từ 0 đến 10.";
        }
        if ("accurate".equals(indexName) && (value < 0 || value > 100)) {
            return "Giá trị của 'accurate' phải từ 0 đến 1.";
        }
        return null; // Không có lỗi
    }
}