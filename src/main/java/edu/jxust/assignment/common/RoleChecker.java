package edu.jxust.assignment.common;

public class RoleChecker {
    public static void requireAdmin() {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(403, "无权限：仅管理员可操作");
        }
    }
    public static void requireTeacherOrAdmin() {
        String role = UserContext.getRole();
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            throw new BusinessException(403, "无权限：仅教师或管理员可操作");
        }
    }
    public static void requireStudent() {
        if (!"STUDENT".equals(UserContext.getRole())) {
            throw new BusinessException(403, "无权限：仅学生可操作");
        }
    }
}
