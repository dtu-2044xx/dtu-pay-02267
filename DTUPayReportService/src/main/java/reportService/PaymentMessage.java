package reportService;

import java.util.ArrayList;

public record PaymentMessage<T>(ArrayList<T> payments) {
}