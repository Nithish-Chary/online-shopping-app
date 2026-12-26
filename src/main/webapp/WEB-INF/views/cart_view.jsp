<%@ page import="java.util.List" %>
<%@ page import="com.genpact.online_shopping_app.entity.Cart" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@page import ="com.genpact.online_shopping_app.entity.Product"%>
<html>
<head>
    <title>Cart Items</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #f8f9fa;
        }
    </style>
</head>
<body>
    <div class="container mt-5">
        <h2 class="text-center mb-4">Cart Items</h2>
        <table class="table">
            <thead>
                <tr>
                    <th>Product Name</th>
                    <th>Category</th>
                    <th>Product Details</th>
                    <th>Quantity</th>
                    <th>Update cart</th>
                    <th>Delete cart</th>
                    <th>Action</th>  
                </tr>
            </thead>
            <tbody>
                <%
             
                    List<Cart> cartItems = (List<Cart>) request.getAttribute("cartItems");
                    if (cartItems != null) {
                        for (Cart cartItem : cartItems) {
                        	List<Product> productList = (List<Product>) request.getAttribute("productList");
                        	for(Product product:productList){
                        	  if(product.getProductId().equals(cartItem.getvProductId())){ 
                        		 
                %>
                <tr>
                	<td><%= product.getCategory() %></td>
                    <td><%= product.getCategory() %></td>
                    <td><%= product.getProductDescription() %></td>
                    <td><%= cartItem.getQuantity() %></td>
                    <td>
                    <form action="update/<%= cartItem.getCartId() %>" method="get">
	                    <input type="number" name="quantity" value="<%= cartItem.getQuantity() %>">
	                    <button type="submit" class="btn btn-primary">Update Cart</button>
                    </form>
                    </td>
                    <td>
                     	<form action="delete/<%= cartItem.getCartId() %>" method="get">
                            <input type="hidden" name="cartItemId" value="<%= cartItem.getCartId() %>">
                            <button type="submit" class="btn btn-danger">Delete Cart</button>
                        </form>
                    </td>
                    <td>
                        <form action="order/<%= cartItem.getCartId() %>" method="get">
                            <input type="hidden" name="cartItemId" value="<%= cartItem.getCartId() %>">
                            <button type="submit" class="btn btn-success">Place Order</button>
                        </form>
                    </td>
                </tr>
                <%
                        }
                    }
                        }
                    }
                %>
            </tbody>
        </table>
    </div>
</body>
</html>