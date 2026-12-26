<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Register"/>
<%@ include file="header.jspf" %>
<section class="panel narrow">
  <h1>Create an account</h1>
  <p>For this local project, use fictional details and a unique demo password.</p>
  <form class="stack" action="/signup" method="post">
    <%@ include file="csrf.jspf" %>
    <label>Name<input name="name" maxlength="60" required></label>
    <label>Email<input type="email" name="email" maxlength="180" required autocomplete="off"></label>
    <label>Password<input name="password" type="password" minlength="10" maxlength="72" autocomplete="new-password" required placeholder="At least 10 characters"></label>
    <label>Role<select name="role"><option value="CUSTOMER">Customer</option><option value="VENDOR">Vendor</option></select></label>
    <button>Register</button>
  </form>
  <p>Have an account? <a href="/signin">Sign in</a></p>
</section>
<%@ include file="footer.jspf" %>
