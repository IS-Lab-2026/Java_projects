package pharmacy;

import java.time.LocalDateTime;

public record Sale(LocalDateTime time, String customer, String phone, String medicine,
                   int quantity, long total, String worker) {}
