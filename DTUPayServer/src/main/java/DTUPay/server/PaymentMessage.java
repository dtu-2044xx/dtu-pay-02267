package DTUPay.server;

import java.util.ArrayList;

public record PaymentMessage<T>(ArrayList<T> payments) {
}