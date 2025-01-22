package DTUPay.server;

import java.util.ArrayList;

public record StringListMsg(CorrelationId correlationId, ArrayList<String> strings){}