<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Insert title here</title>
</head>
<body>
    <!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add Product</title>
    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/3.4.0/css/bootstrap.min.css">
    <style>
        body {
            background-color: #e7d9f2;
        }
        .container {
            margin-top: 7%;
            margin-left: 9%;
            margin-right: 2px;
        }
        form {
            border: 2px solid rgb(253, 250, 250);
            border-radius: 10px;
            background-color: #bae2f8;
            padding: 10px;
            margin: 0 auto; 
        }
    </style>
</head>
<body>
	

    <div class="container">
        <div class="row">
            <div class="col-md-12 text-center"> 
                <h4 class="mx-auto m-2">Update Product details</h4>
        
        <div class="row">
            <form action="update/product" method="post"  class="col-md-6 col-md-offset-3">
                <div class="row">
                <div class="col-md-6 form-group">
                        <label for="productId">Product Id</label>
                        <input type="text" placeholder= ${productId} name="productId" class="form-control" value="${productId}" required>
                    </div> 
                    <div class="col-md-6 form-group">
                        <label for="productName">Product Name</label>
                        <input type="text" placeholder="Enter Product Name" name="productName" class="form-control"  required>
                    </div>
                    <div class="col-md-6 form-group">
                        <label for="category">Category</label>
                        
                        <select  name="category" id="category" class="form-control" required>
                            <option value="Womens Wear">Womens Wear</option>
                            <option value="Womens Wear">Mens Wear</option>
                            <option value="Kids Wear">Kids Wear</option>
                            <option value="Watches">Watches</option>
                            <option value="Electronics">Electronics</option>
                            <option value="FootWear">FootWear</option>
                        </select>
                    </div>
                </div>
                <div class="form-group">
                    <label for="productDescription">Product Description</label>
                    <textarea name="productDescription" class="form-control" id="productDescription" required></textarea>
                </div>
                <div class="row">
                    <div class="col-md-6 form-group">
                        <label for="price">Price</label>
                        <input type="number" placeholder="Enter Unit Price" name="price" class="form-control" id="price" required>
                    </div>
                    <div class="col-md-6 form-group">
                        <label for="stockQuantity">Stock Quantity</label>
                        <input type="number" placeholder="Enter Stock Quantity" name="stockQuantity" class="form-control" id="stockQuantity" required>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-6 text-center" style="margin-bottom: 2px;">
                        <button type="reset" class="btn btn-danger">Reset</button>
                    </div>
                    <div class="col-md-6 text-center">
                        <button type="submit" class="btn btn-success">Update Product</button>
                    </div>
                </div>
            </form>
        </div>
    </div>
</body>
</html>

</body>
</html>