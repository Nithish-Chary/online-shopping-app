<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Shop"/>
<%@ include file="header.jspf" %>
<%@ include file="demo.jspf" %>
<div class="title-row">
  <h1>Everyday essentials<span class="dot">.</span></h1>
  <form class="search" method="get" action="/" role="search">
    <input type="hidden" name="category" value="${fn:escapeXml(category)}">
    <input type="hidden" name="sort" value="${fn:escapeXml(sort)}">
    <input name="q" type="search" placeholder="Search products" aria-label="Search products" maxlength="80" value="${fn:escapeXml(q)}">
    <button class="plain" type="submit" aria-label="Search">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="10" cy="10" r="7"/><path d="m15 15 6 6"/></svg>
    </button>
  </form>
</div>
<div class="filter-row">
  <form method="get" action="/" class="pills">
    <input type="hidden" name="q" value="${fn:escapeXml(q)}">
    <input type="hidden" name="sort" value="${fn:escapeXml(sort)}">
    <button name="category" value="" aria-pressed="${empty category}">All products</button>
    <c:forEach var="cat" items="${categories}">
      <button name="category" value="${cat}" aria-pressed="${category == cat}">${cat}</button>
    </c:forEach>
  </form>
  <form method="get" action="/" class="sort">
    <input type="hidden" name="q" value="${fn:escapeXml(q)}">
    <input type="hidden" name="category" value="${fn:escapeXml(category)}">
    <span class="muted">${fn:length(results)} ${fn:length(results) == 1 ? 'item' : 'items'}</span>
    <select aria-label="Sort by" name="sort" onchange="this.form.submit()">
      <option value="">Featured</option>
      <option value="low" ${sort == 'low' ? 'selected' : ''}>Price ↑</option>
      <option value="high" ${sort == 'high' ? 'selected' : ''}>Price ↓</option>
    </select>
    <noscript><button>Sort</button></noscript>
  </form>
</div>
<section class="grid" aria-label="Products">
  <c:forEach var="p" items="${results}">
    <article class="product">
      <div class="photo pic${p.photo}" role="img" aria-label="${fn:escapeXml(p.productName)}"></div>
      <div class="product-meta"><span class="eyebrow">${p.category}</span><span class="stock">${p.stockQuantity == 0 ? 'Sold out' : ''}</span></div>
      <div class="product-name"><h2><c:out value="${p.productName}"/></h2><strong><fmt:formatNumber value="${p.price}" type="currency" currencySymbol="$" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
      <p><c:out value="${p.productDescription}"/></p>
      <c:choose>
        <c:when test="${p.stockQuantity == 0}"><button class="outline wide" disabled>Out of stock</button></c:when>
        <c:when test="${viewer.role == 'CUSTOMER'}">
          <form action="/cart/add" method="post">
            <%@ include file="csrf.jspf" %>
            <input type="hidden" name="productId" value="${p.id}">
            <button class="outline wide" type="submit"><span aria-hidden="true">+</span> Add to cart</button>
          </form>
        </c:when>
        <c:when test="${empty viewer}"><a class="button outline wide" href="/signin">Sign in to shop</a></c:when>
        <c:otherwise><span class="stock">${p.stockQuantity} in stock</span></c:otherwise>
      </c:choose>
    </article>
  </c:forEach>
</section>
<c:if test="${empty results}">
  <section class="empty"><h2>No matching products</h2><p>Try another name or clear the filters.</p><a class="button" href="/">Show all products</a></section>
</c:if>
<%@ include file="footer.jspf" %>
