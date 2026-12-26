package com.gawa_wallet.Gawa_wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@EntityScan(basePackages = {"com.gawa_wallet.Gawa_wallet.model"})
@EnableJpaRepositories(basePackages = {"com.gawa_wallet.Gawa_wallet.repository"})
public class GawaWalletApplication {

	public static void main(String[] args) {
		SpringApplication.run(GawaWalletApplication.class, args);
	}

}
