package DTUPay.server.dto;

import java.util.ArrayList;

public record StringListMsg(CorrelationId correlationId, ArrayList<String> strings){}