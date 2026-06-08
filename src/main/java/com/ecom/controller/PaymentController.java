package com.ecom.controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecom.exception.OrderException;
import com.ecom.exception.UserException;
import com.ecom.model.Order;
import com.ecom.repository.OrderRepository;
import com.ecom.response.ApiResponse;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;
import com.razorpay.Payment;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@RestController
@RequestMapping("/api")
public class PaymentController {

	@Autowired
	private OrderService orderService;
	@Autowired
	private UserService userService;
	@Autowired
	private OrderRepository orderRepository;
	
	
	@PostMapping("/payments/{orderId}")
	public ResponseEntity<PaymentLinkResponse> createPaymentLink(
			@PathVariable Long orderId,
			@RequestHeader("Authorization") String jwt
			)throws RazorpayException,UserException,OrderException{
		
		Order order = orderService.findOrderById(orderId);
		
		try {
			
			RazorpayClient razorPay = new RazorpayClient("rzp_test_Sqcvcn9Rhdqor5", "3BQ5yaPwPfYYCsJ63EB0BdVf"); //rzp_test_Sqcvcn9Rhdqor5 , 3BQ5yaPwPfYYCsJ63EB0BdVf 
			
			JSONObject paymentLinkRequest = new JSONObject();
			paymentLinkRequest.put("amount", order.getTotalDiscountedPrice()*100);
			paymentLinkRequest.put("currency", "INR");
			
			JSONObject customer = new JSONObject();
			customer.put("name", order.getUser().getFirstName());
			customer.put("contact", order.getUser().getMobile());
			customer.put("email", order.getUser().getEmail());
			
			paymentLinkRequest.put("customer", customer);
			
			JSONObject notify = new JSONObject();
			notify.put("sms", true);
			notify.put("email", true);
			paymentLinkRequest.put("notify", notify);
			
			paymentLinkRequest.put("callback_url", "http://localhost:4200/payment-success?order_id="+order.getId());	//after payment page will be opened
			paymentLinkRequest.put("callback_method", "get");
			
			
			PaymentLink payment = razorPay.paymentLink.create(paymentLinkRequest);
			String paymentLinkId = payment.get("id");
			String paymentLinkUrl = payment.get("short_url");
			
			PaymentLinkResponse res = new PaymentLinkResponse();
			res.setPayment_link_id(paymentLinkId);
			res.setPayment_link_url(paymentLinkUrl);
			
			return new ResponseEntity<PaymentLinkResponse>(res,HttpStatus.CREATED);
			
		} catch (Exception e) {
			throw new RazorpayException(e.getMessage());
		}
		
		
	}
	
	@GetMapping("/payments")
	public ResponseEntity<ApiResponse> updatePayment(
			@RequestParam(name="payment_id") String paymentId,
			@RequestParam(name="order_id") Long orderId
			)throws RazorpayException, OrderException{
		
		RazorpayClient razorPay = new RazorpayClient("rzp_test_Sqcvcn9Rhdqor5", "3BQ5yaPwPfYYCsJ63EB0BdVf"); //rzp_test_Sqcvcn9Rhdqor5 , 3BQ5yaPwPfYYCsJ63EB0BdVf 
		Order order = orderService.findOrderById(orderId);
		
		try {
			
			Payment payment = razorPay.payments.fetch(paymentId);
			
			if(payment.get("status").equals("captured")) {
				order.setOrderStatus("PLACED");
				order.getPaymentDetails().setPaymentId(paymentId);
				order.getPaymentDetails().setStatus("COMPLETED");
				
				orderRepository.save(order);
			}
			
			ApiResponse res = new ApiResponse();
			res.setMessage("Your order get placed");
			res.setStatus(true);
			
			return new ResponseEntity<ApiResponse>(res,HttpStatus.OK);
			
		} catch (Exception e) {
			throw new RazorpayException(e.getMessage());
		}
		
		
	}
	

	


	
}
