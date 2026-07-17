package io.github.sammool.trading;

import org.springframework.boot.SpringApplication;

public class TestTradingRiskLedgerApplication {

	public static void main(String[] args) {
		SpringApplication.from(TradingRiskLedgerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
