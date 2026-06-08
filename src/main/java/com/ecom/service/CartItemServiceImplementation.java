package com.ecom.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecom.exception.CartItemException;
import com.ecom.exception.UserException;
import com.ecom.model.Cart;
import com.ecom.model.CartItem;
import com.ecom.model.Product;
import com.ecom.model.User;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;

@Service
public class CartItemServiceImplementation implements CartItemService{

	private CartItemRepository cartItemRepository;
	private UserService userService;
	private CartRepository cartRepsoitory;
	
	public CartItemServiceImplementation(
			CartItemRepository cartItemRepository,
			UserService userService,
			CartRepository cartRepsoitory
			) {
		this.cartItemRepository = cartItemRepository;
		this.userService = userService;
		this.cartRepsoitory = cartRepsoitory;
	}
	
	
	@Override
	public CartItem createCartItem(CartItem cartItem) {

		cartItem.setQuantity(1);
		cartItem.setPrice(cartItem.getProduct().getPrice()*cartItem.getQuantity());	//5*100=500
		cartItem.setDiscountedPrice(cartItem.getProduct().getDiscountedPrice()*cartItem.getQuantity());
		
		CartItem createdCartItem = cartItemRepository.save(cartItem);
		
		return createdCartItem;
	}

	@Override
	public CartItem updateCartItem(Long userId, Long id, CartItem cartItem) throws CartItemException, UserException {

		System.out.println("!!!!!!!!!!!! update item service called here");
		System.out.println("userId is here :");
		System.out.println(userId);
		System.out.println("id is here :");
		System.out.println(id);
		System.out.println("cartItem is here :");
		System.out.println(cartItem);
		System.out.println("Data is up here ⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️⬆️");
		
		
		CartItem item  = findCartItemById(id);
		User user = userService.findUserById(item.getUserId());
		
		if(user.getId().equals(userId)) {
			item.setQuantity(cartItem.getQuantity());
			item.setPrice(item.getProduct().getPrice()*item.getQuantity());
			item.setDiscountedPrice(item.getProduct().getDiscountedPrice()*item.getQuantity());
		}
		
		return cartItemRepository.save(item);
	}

	@Override
	public CartItem isCartItemExist(Cart cart, Product product, String size, Long userId) {

		CartItem cartItem = cartItemRepository.isCartItemExists(cart, product, size, userId);
		
		return cartItem;		
	}

	@Override
	public void removeCartItem(Long userId, Long cartItemId) throws CartItemException, UserException {
		
		CartItem cartItem = findCartItemById(cartItemId);				//cartItemId se wo cart item dhundta hai database mein.
		
		User user = userService.findUserById(cartItem.getUserId());			//Us cart item ke andar userId stored hota hai, toh us userId se user ko fetch karta hai. Ye wo user hai jiska ye item hai.
		
		User reqUser = userService.findUserById(userId);					// Phir userId jo parameter mein aaya (yaani jo abhi logged in hai), usse bhi fetch karta hai.
		
		if(user.getId().equals(reqUser.getId())) {							//Agar same hain - delete, Agar different hain - exception throw karo,matlab koi aur ka item delete karne ki koshish ho rahi hai
			cartItemRepository.deleteById(cartItemId);
		}
		else {
			throw new UserException("You can't remove another user's item");
		}
		
	}

	@Override
	public CartItem findCartItemById(Long cartItemId) throws CartItemException {

		Optional<CartItem> opt = cartItemRepository.findById(cartItemId);
		
		if(opt.isPresent()) {
			return opt.get();
		}
		
		throw new CartItemException("cartitem not found with id :"+cartItemId);
	}

}
