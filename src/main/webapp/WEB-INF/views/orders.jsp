<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="My orders"/>
<%@ include file="header.jspf" %>
<div class="title-row"><h1>My orders<span class="dot">.</span></h1><a href="/">Continue shopping →</a></div>
<%@ include file="receipts.jspf" %>
<%@ include file="footer.jspf" %>
