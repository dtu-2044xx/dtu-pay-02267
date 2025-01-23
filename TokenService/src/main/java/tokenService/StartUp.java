package tokenService;

import messaging.implementations.RabbitMqQueue;
/**
    @author Miklos (s240069)
*/ 
public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		var mq = new RabbitMqQueue("rabbitMq");
		new TokenService(mq);
	}
}
