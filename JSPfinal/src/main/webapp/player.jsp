<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Player Information</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">

    <style>
        /* 2. Thêm một vài CSS tùy chỉnh để có màu sắc đẹp hơn */
        body {
            background-color: #f8f9fa;
            padding-bottom: 60px; /* Thêm padding để footer không che nội dung */
        }
        .table thead {
            background-color: #343a40; /* Màu nền tối cho header của bảng */
            color: white;
        }
        .action-icons a {
            text-decoration: none;
            margin: 0 5px;
            font-size: 1.2rem;
        }
        .footer {
            position: fixed;
            left: 0;
            bottom: 0;
            width: 100%;
            background-color: #343a40;
            color: white;
            text-align: center;
            padding: 10px 0;
        }
    </style>
</head>
<body>

<div class="container mt-4">

    <h2 class="text-center mb-4 text-primary">Player Information</h2>

    <div class="card p-4 mb-4 shadow-sm">
        <form action="player" method="post" class="row g-3 align-items-end">
            <input type="hidden" name="action" value="${playerToEdit != null ? 'update' : 'add'}">
            <input type="hidden" name="id" value="<c:out value='${playerToEdit.id}' />">

            <div class="col-md-6">
                <label for="playerName" class="form-label">Player name:</label>
                <input type="text" id="playerName" name="playerName" class="form-control" value="<c:out value='${playerToEdit.playerName}' />" required>
            </div>
            <div class="col-md-6">
                <label for="playerAge" class="form-label">Player age:</label>
                <input type="number" id="playerAge" name="playerAge" class="form-control" value="<c:out value='${playerToEdit.playerAge}' />" required>
            </div>
            <div class="col-md-5">
                <label for="indexName" class="form-label">Index name:</label>
                <select id="indexName" name="indexName" class="form-select" required>
                    <option value="" disabled ${empty playerToEdit ? 'selected' : ''}>Choose...</option>
                    <option value="speed" ${playerToEdit.indexName == 'speed' ? 'selected' : ''}>speed</option>
                    <option value="strength" ${playerToEdit.indexName == 'strength' ? 'selected' : ''}>strength</option>
                    <option value="accurate" ${playerToEdit.indexName == 'accurate' ? 'selected' : ''}>accurate</option>
                </select>
            </div>
            <div class="col-md-5">
                <label for="value" class="form-label">Value:</label>
                <input type="number" step="any" id="value" name="value" class="form-control" value="<c:out value='${playerToEdit.value}' />" required>
            </div>
            <div class="col-md-2 d-grid">
                <button type="submit" class="btn btn-primary">
                    ${playerToEdit != null ? 'Update' : 'Add'}
                </button>
            </div>
        </form>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
                ${errorMessage}
        </div>
    </c:if>

    <table class="table table-striped table-bordered table-hover shadow-sm">
        <thead class="text-center">
        <tr>
            <th>Id</th>
            <th>Player name</th>
            <th>Player age</th>
            <th>Index name</th>
            <th>Value</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody class="text-center">
        <c:forEach var="player" items="${playerList}">
            <tr>
                <td>${player.id}</td>
                <td>${player.playerName}</td>
                <td>${player.playerAge}</td>
                <td>${player.indexName}</td>
                <td>${player.value}</td>
                <td class="action-icons">
                    <a href="player?action=edit&id=${player.id}" class="text-warning" title="Edit"><i class="bi bi-pencil-square"></i></a>
                    <a href="player?action=delete&id=${player.id}" class="text-danger" title="Delete" onclick="return confirm('Are you sure?')"><i class="bi bi-trash"></i></a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<footer class="footer">
    <div class="container">
        <span>Web Component Development using Java - SET02</span>
    </div>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>