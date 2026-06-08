package com.ecom.service;

import org.springframework.stereotype.Service;

import com.ecom.exception.ProductException;
import com.ecom.model.Cart;
import com.ecom.model.CartItem;
import com.ecom.model.Product;
import com.ecom.model.User;
import com.ecom.repository.CartRepository;
import com.ecom.request.AddItemRequest;

@Service
public class CartServiceImplementation implements CartService{

	private CartRepository cartRepository;
	private CartItemService cartItemService;
	private ProductService productService;
	
	public CartServiceImplementation(
			CartRepository cartRepsoitory,
			CartItemService cartItemService,
			ProductService productService
			) {
		this.cartRepository = cartRepsoitory;
		this.cartItemService = cartItemService;
		this.productService = productService;
	}
	
	@Override
	public Cart createCart(User user) {

		Cart cart = new Cart();
		cart.setUser(user);
		
		return cartRepository.save(cart);
	}

	@Override
	public String addCartItem(Long userId, AddItemRequest req) throws ProductException {

		Cart cart = cartRepository.findByUserId(userId);										//Database se us user ka cart fetch ho raha hai.
		Product product = productService.findProductById(req.getProductId());					//Request me jo productId aayi hai uske basis pe product fetch ho raha hai.
		
		CartItem isPresent = cartItemService.isCartItemExist(cart, product,	req.getSize(), userId);	//Check karna ki item already cart me hai ya nahi
		if(isPresent == null) {
			CartItem cartItem = new CartItem();
			cartItem.setProduct(product);
			cartItem.setCart(cart);
			cartItem.setQuantity(req.getQuantity());
			cartItem.setUserId(userId);
			
//			int price = req.getQuantity()*product.getDiscountedPrice();
//			cartItem.setPrice(price);
			int price = req.getQuantity() * product.getPrice();
			int discountedPrice = req.getQuantity() * product.getDiscountedPrice();

			cartItem.setPrice(price);
			cartItem.setDiscountedPrice(discountedPrice);
			
			cartItem.setSize(req.getSize());
			
			CartItem createdCartItem = cartItemService.createCartItem(cartItem);
			
			cart.getCartItems().add(createdCartItem);											//new item getting added in the cartItem List in cart
			
		}
		
		return "Item Added to Cart";
	}

	@Override
	public Cart findUserCart(Long userId) {

		Cart cart = cartRepository.findByUserId(userId);
		
		int totalPrice = 0;
		int totalDiscountedPrice = 0;
		int totalItem = 0;
		
		for(CartItem cartItem:cart.getCartItems()) {
			totalPrice = totalPrice + cartItem.getPrice();
			totalDiscountedPrice = totalDiscountedPrice + cartItem.getDiscountedPrice();
			totalItem = totalItem + cartItem.getQuantity();
		}
		
		cart.setTotalDiscountedPrice(totalDiscountedPrice);
		cart.setTotalItem(totalItem);
		cart.setTotalPrice(totalPrice);
		cart.setDiscount(totalPrice-totalDiscountedPrice);
		
		return cartRepository.save(cart);
	}

}
