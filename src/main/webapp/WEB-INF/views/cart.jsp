<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Cart"/>
<%@ include file="header.jspf" %>
<div class="title-row"><h1>Your cart<span class="dot">.</span></h1><a href="/">Continue shopping →</a></div>
<c:choose>
  <c:when test="${empty cart.rows}">
    <section class="empty"><h2>Your cart is empty</h2><p>Choose a product to start an order.</p><a href="/" class="button">Shop now</a></section>
  </c:when>
  <c:otherwise>
    <div class="cart-layout">
      <section aria-label="Cart items">
        <c:forEach var="row" items="${cart.rows}">
          <article class="cart-line">
            <div class="photo pic${row.product.photo}" aria-hidden="true"></div>
            <div class="cart-body">
              <div class="between"><h2><c:out value="${row.product.productName}"/></h2><strong><fmt:formatNumber value="${row.amount}" type="currency" currencySymbol="$" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
              <p><fmt:formatNumber value="${row.product.price}" type="currency" currencySymbol="$" minFractionDigits="2" maxFractionDigits="2"/> each · ${row.product.active ? row.product.stockQuantity : 0} available</p>
              <c:if test="${!row.available}"><p class="error">Reduce the quantity or remove this item.</p></c:if>
              <div class="actions">
                <form method="post" action="/cart/update">
                  <%@ include file="csrf.jspf" %>
                  <input type="hidden" name="productId" value="${row.product.id}">
                  <input aria-label="Quantity for ${fn:escapeXml(row.product.productName)}" name="quantity" type="number" min="1" max="99" required value="${row.quantity}">
                  <button class="outline">Update</button>
                </form>
                <form method="post" action="/cart/remove">
                  <%@ include file="csrf.jspf" %>
                  <input type="hidden" name="productId" value="${row.product.id}">
                  <button class="plain">Remove</button>
                </form>
              </div>
            </div>
          </article>
        </c:forEach>
      </section>
      <aside class="panel summary">
        <h2>Order summary</h2>
        <p class="between"><span>Items</span><span>${units}</span></p>
        <div class="between total"><strong>Total</strong><strong><fmt:formatNumber value="${cart.total}" type="currency" currencySymbol="$" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
        <form method="post" action="/checkout">
          <%@ include file="csrf.jspf" %>
          <input name="displayedTotal" type="hidden" value="${cart.total}">
          <button class="wide" ${cart.ready ? '' : 'disabled'}>Place demo order →</button>
        </form>
        <small>No payment or delivery. Stock changes only after you place the order.</small>
      </aside>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="footer.jspf" %>
