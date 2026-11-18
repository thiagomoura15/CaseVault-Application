package com.northbridge.casevault;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

//Spring Boot test will start the whole app for the test
@SpringBootTest

//MockMvc, so we can send requests without opening a browser
@AutoConfigureMockMvc
class LoginSecurityTest {

	@Autowired
	MockMvc mvc; //fake browser that sends requests to app

	//test to make sure user needs to be authenticated to have access to home page
	@Test
	void unknownVisitorIsSentToLogin() throws Exception {
		mvc.perform(get("/"))
				//if not authorised then redirect to login page
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}


	//test to ensure if real user inputs incorrect password, they will stay unauthenticated
	@Test
	void wrongPasswordIsRejected() throws Exception {
		mvc.perform(formLogin("/login").user("client.knox").password("wrong-password"))
				.andExpect(unauthenticated());
	}

}
