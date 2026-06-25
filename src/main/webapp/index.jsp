<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%
    // Redirect to login page as the entry point
    response.sendRedirect(request.getContextPath() + "/home");
%>