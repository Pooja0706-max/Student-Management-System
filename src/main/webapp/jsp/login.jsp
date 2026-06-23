<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href='https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css' rel='stylesheet'>
    <style>
        .input-icon-wrapper {
            position: relative;
            display: flex;
            align-items: center;
        }
        .input-icon-wrapper i {
            position: absolute;
            left: 1rem;
            color: var(--text-light);
            font-size: 1.2rem;
            transition: var(--transition);
            pointer-events: none;
        }
        .input-icon-wrapper input {
            padding-left: 3rem !important;
        }
        .input-icon-wrapper input:focus ~ i {
            color: var(--primary-color);
        }
        .auth-logo {
            width: 64px;
            height: 64px;
            background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
            border-radius: 16px;
            display: flex;
            justify-content: center;
            align-items: center;
            color: white;
            font-size: 2rem;
            margin: 0 auto 1.5rem auto;
            box-shadow: var(--shadow-glow);
        }
        .btn-primary-login {
            padding: 1rem;
            font-size: 1.1rem;
            border-radius: 12px;
            letter-spacing: 0.5px;
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 8px;
        }
        .btn-primary-login:hover i {
            transform: translateX(4px);
            transition: var(--transition);
        }
    </style>
</head>
<body>
    <div class="auth-container">
        <div class="auth-card animate-fade-in">
            <div class="auth-header">
                <div class="auth-logo">
                    <i class='bx bxs-graduation'></i>
                </div>
                <h1>SMS Portal</h1>
                <p>Welcome back! Please login to continue.</p>
            </div>
            
            <c:if test="${not empty successMsg}">
                <div class="alert alert-success" style="margin-bottom: 2rem; border-radius: 12px; font-weight: 500; display: flex; align-items: center; gap: 10px; color: var(--success); background: rgba(16, 185, 129, 0.1); border: 1px solid rgba(16, 185, 129, 0.2); padding: 1rem;">
                    <i class='bx bx-check-circle' style="font-size: 1.2rem;"></i> ${successMsg}
                </div>
            </c:if>

            <c:if test="${not empty error}">
                <div class="alert alert-danger" style="margin-bottom: 2rem; border-radius: 12px; font-weight: 500; display: flex; align-items: center; gap: 10px;">
                    <i class='bx bx-error-circle' style="font-size: 1.2rem;"></i> ${error}
                </div>
            </c:if>
            
            <form action="${pageContext.request.contextPath}/login" method="post">
                <div class="form-group">
                    <label for="username">Username</label>
                    <div class="input-icon-wrapper">
                        <input type="text" id="username" name="username" class="form-control" required placeholder="Enter your username">
                        <i class='bx bx-user'></i>
                    </div>
                </div>
                <div class="form-group" style="margin-bottom: 2rem;">
                    <label for="password">Password</label>
                    <div class="input-icon-wrapper">
                        <input type="password" id="password" name="password" class="form-control" required placeholder="Enter your password">
                        <i class='bx bx-lock-alt'></i>
                    </div>
                </div>
                <button type="submit" class="btn btn-primary btn-primary-login">
                    Login to Dashboard <i class='bx bx-right-arrow-alt' style="font-size: 1.3rem;"></i>
                </button>
            </form>
        </div>
    </div>
    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
