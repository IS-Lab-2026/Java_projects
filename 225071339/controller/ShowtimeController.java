package moviebookingsystem.controller;

import moviebookingsystem.dao.ShowtimeDao;
import moviebookingsystem.model.ShowTime;
import java.util.List;

public class ShowtimeController {

    private ShowtimeDao showtimeDao;

    public ShowtimeController() {
        showtimeDao = new ShowtimeDao();
    }

    public boolean addShowtime(ShowTime showtime) {
        return showtimeDao.addShowtime(showtime);
    }

    public List<ShowTime> getAllShowtimes() {
        return showtimeDao.getAllShowtimes();
    }

    public boolean updateShowtime(ShowTime showtime) {
        return showtimeDao.updateShowtime(showtime);
    }

    public boolean deleteShowtime(int showtimeId) {
        return showtimeDao.deleteShowtime(showtimeId);
    }
}
