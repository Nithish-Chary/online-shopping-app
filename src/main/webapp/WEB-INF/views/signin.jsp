<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Sign in"/>
<%@ include file="header.jspf" %>
<%@ include file="demo.jspf" %>
<section class="panel narrow">
  <h1>Sign in</h1>
  <c:if test="${param.error != null}"><p role="alert" class="error alert">Could not sign in. Check your details and account access.</p></c:if>
  <form class="stack" action="/login" method="post">
    <%@ include file="csrf.jspf" %>
    <label>Email<input name="username" type="email" autocomplete="username" required></label>
    <label>Password<input name="password" type="password" autocomplete="current-password" required></label>
    <button>Sign in</button>
  </form>
  <p>New here? <a href="/signup">Create an account</a></p>
</section>
<%@ include file="footer.jspf" %>
