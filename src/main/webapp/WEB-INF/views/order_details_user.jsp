<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1" isELIgnored="false" %>
<%@page import="java.util.*"%>
<%@page import="com.genpact.online_shopping_app.entity.OrderEntity"%>
<%@page import ="com.genpact.online_shopping_app.entity.Product"%>
<%@ page import="com.genpact.online_shopping_app.entity.Cart" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>All Orders</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-T3c6CoIi6uLrA9TneNEoa7RxnatzjcDSCmG1MXxSR1GAsXEV/Dwwykc2MPK8M2HN" crossorigin="anonymous">
</head>
<body>
    <div class="container mt-5">
        <h2 class="text-center mb-4">Order List</h2>
        <table class="table table-bordered table-striped">
            <thead class="table-dark">
                <tr>
                    <th>Order Id</th>
                     <th>Product Name</th>
               		 <th> Product Description</th>
                    <th>Order Date</th>
                    <th>Total Amount</th>
                
                </tr>
            </thead>
            <tbody>
                <% List<OrderEntity> orderList = (List<OrderEntity>) request.getAttribute("orderList");
                    if (orderList != null) {
                        for (OrderEntity order : orderList) {
                        	List<Cart> cartItems = (List<Cart>) request.getAttribute("cartItems");
                            if (cartItems != null) {
                                for (Cart cartItem : cartItems) {
                                	List<Product> productList = (List<Product>) request.getAttribute("productList");
                                	for(Product product:productList){
                                	  if(product.getProductId().equals(cartItem.getvProductId())){ 
                %>
                <tr>
                <td><%= order.getOrderId() %></td>
                <td><%= product.getProductName() %></td>
                <td><%= product.getProductDescription() %></td>
                <td><%= order.getOrderDate() %></td>
                <td><%= order.getTotalAmount() %></td>
               
            </tr>
                <% 
                                	  }
                                	}
                                }
                            }
                        }
                    }
                                	
                %>
            </tbody>
        </table>
    </div>
    <!-- Bootstrap JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js" integrity="sha384-KyZXEAg3QhqLMpG8r+Knujsl5+06bMQFi4tZ+J8izL4G5xh6AHD66k4JFc+8wewg" crossorigin="anonymous"></script>
</body>
</html>