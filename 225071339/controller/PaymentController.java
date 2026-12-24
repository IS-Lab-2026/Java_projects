package moviebookingsystem.controller;

import moviebookingsystem.dao.PaymentDao;
import moviebookingsystem.model.Payment;
import java.util.List;

public class PaymentController {

    private PaymentDao paymentDao;

    public PaymentController() {
        paymentDao = new PaymentDao();
    }

    public boolean addPayment(Payment payment) {
        return paymentDao.addPayment(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentDao.getAllPayments();
    }

    public boolean updatePayment(Payment payment) {
        return paymentDao.updatePayment(payment);
    }

    public boolean deletePayment(int paymentId) {
        return paymentDao.deletePayment(paymentId);
    }
}