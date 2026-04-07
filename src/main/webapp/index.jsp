<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="model.*" %>
<%
    String error = (String) request.getAttribute("error");
    PostDTO post = (PostDTO) request.getAttribute("post");
    List<CategoryDTO> categories = (List<CategoryDTO>) request.getAttribute("categories");
    String ctx = request.getContextPath();
    if (post == null) { response.sendRedirect(ctx + "/list.do"); return; }
    if (categories == null) categories = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
	처음 페이지 입니다.
</body>
</html>