package com.esprit.candidat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class CandidatServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void servesCandidateDtoForFeignClient() throws Exception {
		mockMvc.perform(get("/mic1/candidates/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstname").value("Badia"))
				.andExpect(jsonPath("$.address.id").value(1))
				.andExpect(jsonPath("$.address.candidateId").value(1));
	}
}
