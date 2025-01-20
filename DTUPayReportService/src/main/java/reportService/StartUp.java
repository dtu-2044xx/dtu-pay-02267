package reportService;

import messaging.implementations.RabbitMqQueue;
import repositories.ReadModelRepository;

public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		var mq = new RabbitMqQueue("rabbitMq");
		new ReadModelRepository(mq);
	}
}
