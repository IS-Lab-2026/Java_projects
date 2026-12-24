package moviebookingsystem.controller;

import moviebookingsystem.dao.SeatDao;
import moviebookingsystem.model.Seat;
import java.util.List;

public class SeatController {

    private SeatDao seatDao;

    public SeatController() {
        seatDao = new SeatDao();
    }

    public boolean addSeat(Seat seat) {
        return seatDao.addSeat(seat);
    }

    public List<Seat> getAllSeats() {
        return seatDao.getAllSeats();
    }

    public boolean updateSeat(Seat seat) {
        return seatDao.updateSeat(seat);
    }

    public boolean deleteSeat(int seatId) {
        return seatDao.deleteSeat(seatId);
    }
}