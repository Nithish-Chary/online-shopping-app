<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Inventory"/>
<%@ include file="header.jspf" %>
<div class="title-row"><h1>Inventory<span class="dot">.</span></h1><span>${fn:length(listings)} listings</span></div>
<details class="panel">
  <summary>+ Add product</summary>
  <%@ include file="product-form.jspf" %>
</details>
<c:forEach var="listing" items="${listings}">
  <article class="inventory">
    <div class="line">
      <div class="photo pic${listing.photo}" aria-hidden="true"></div>
      <div><strong><c:out value="${listing.productName}"/></strong>
        <small>${listing.category} · <fmt:formatNumber value="${listing.price}" type="currency" currencySymbol="$" minFractionDigits="2" maxFractionDigits="2"/> · ${listing.stockQuantity} in stock</small>
      </div>
      <form method="post" action="/vendor/listing">
        <%@ include file="csrf.jspf" %>
        <input type="hidden" name="id" value="${listing.id}">
        <input type="hidden" name="revision" value="${listing.revision}">
        <button class="outline" name="active" value="${!listing.active}">${listing.active ? 'Archive' : 'Relist'}</button>
      </form>
    </div>
    <details><summary>Edit product</summary><%@ include file="product-form.jspf" %></details>
  </article>
</c:forEach>
<%@ include file="footer.jspf" %>
