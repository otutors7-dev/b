package com.ecommerce.controller;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // declares a spring bean - with request handling logic
public class HelloWorldController {
	public HelloWorldController() {
		System.out.println("in ctor of " + getClass());
	}
	/*
	 * Request handling method
	 * URI /
	 * Method GET
	 * Renders home.jsp , with dynamic TimeStamp
	 */
	@GetMapping("/")//=@RequestMapping(method=GET)
	//IoC - since SC auto injects empty map of model attributes @ run time
	public String renderHomePage(Model modelMap) {
		System.out.println("in render home page "+modelMap);//{}
		//add TS
		modelMap.addAttribute("time_stamp", LocalDateTime.now());
		return "home";
		
	}
	/*
	 * Handler rets explicitly LVN (implcitly model map) -> D.S
	 * D.S -> sends LVN -> V.R -> AVN - /WEB-INF/views/home.jsp
	 * D.S -> checks for model attributes -> yes 
	 * -> adds them under request scope
	 * -> forwards(ReuqestDispatcher rd=request.getRequestDispatcher(AVN); rd.forward(request,resp);
	 * -> JSP : EL ${...} render
	 */
}
