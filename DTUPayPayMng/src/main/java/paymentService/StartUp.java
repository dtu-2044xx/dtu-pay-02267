package paymentService;

import dtu.ws.fastmoney.BankServiceService;
import messaging.implementations.RabbitMqQueue;

public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		var mq = new RabbitMqQueue("rabbitMq");
		var bank = new BankServiceService().getBankServicePort();
		new PaymentService(mq, bank);
	}
}
