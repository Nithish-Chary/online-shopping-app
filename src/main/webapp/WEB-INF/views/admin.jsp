<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Admin"/>
<%@ include file="header.jspf" %>
<div class="title-row"><h1>Store overview<span class="dot">.</span></h1></div>
<div class="stats">
  <a href="#accounts">Accounts <strong>${fn:length(accounts)}</strong></a>
  <a href="#products">Listings <strong>${fn:length(products)}</strong></a>
  <a href="#orders">Orders <strong>${fn:length(orders)}</strong></a>
</div>
<h2 id="accounts">Accounts</h2>
<section class="table-wrap">
  <table><thead><tr><th>ID</th><th>Name</th><th>Role</th><th>Access</th><th>Action</th></tr></thead>
    <tbody><c:forEach var="account" items="${accounts}">
      <tr>
        <td>#${account.id}</td><td><c:out value="${account.name}"/></td><td>${account.role}</td>
        <td>${account.enabled ? 'Enabled' : 'Disabled'}</td>
        <td><c:choose>
          <c:when test="${account.sample || account.role == 'ADMIN'}">Protected</c:when>
          <c:otherwise>
            <form action="/admin/access" method="post">
              <%@ include file="csrf.jspf" %>
              <input type="hidden" name="id" value="${account.id}">
              <button name="enabled" value="${!account.enabled}" class="outline">${account.enabled ? 'Disable' : 'Enable'}</button>
            </form>
          </c:otherwise>
        </c:choose></td>
      </tr>
    </c:forEach></tbody>
  </table>
</section>
<h2 id="orders">Orders</h2>
<%@ include file="receipts.jspf" %>
<h2 id="products">Listings</h2>
<section class="table-wrap">
  <table><thead><tr><th>Product</th><th>Vendor</th><th>Price</th><th>Stock</th><th>Status</th></tr></thead>
  <tbody><c:forEach var="item" items="${products}">
    <tr><td><c:out value="${item.productName}"/></td><td>#${item.vendorId}</td>
      <td><fmt:formatNumber value="${item.price}" type="currency" currencySymbol="$" minFractionDigits="2" maxFractionDigits="2"/></td><td>${item.stockQuantity}</td>
      <td>${item.active ? 'Listed' : 'Archived'}</td></tr>
  </c:forEach></tbody></table>
</section>
<%@ include file="footer.jspf" %>
