package com.ec.chat_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = {
	"spring.flyway.enabled=false",
	"testcontainers.enabled=false",
	"spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
	"spring.datasource.username=sa",
	"spring.datasource.password=",
	"spring.jpa.hibernate.ddl-auto=create-drop",
	"app.realtime.broker.enabled=false"
})
class ChatBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
