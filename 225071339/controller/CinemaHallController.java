package moviebookingsystem.controller;

import moviebookingsystem.dao.CinemaHallDao;
import moviebookingsystem.model.CinemaHall;
import java.util.List;

public class CinemaHallController {

    private CinemaHallDao cinemaHallDao;

    public CinemaHallController() {
        cinemaHallDao = new CinemaHallDao();
    }

    public boolean addCinemaHall(CinemaHall hall) {
        return cinemaHallDao.addCinemaHall(hall);
    }

    public List<CinemaHall> getAllCinemaHalls() {
        return cinemaHallDao.getAllCinemaHalls();
    }

    public boolean updateCinemaHall(CinemaHall hall) {
        return cinemaHallDao.updateCinemaHall(hall);
    }

    public boolean deleteCinemaHall(int hallId) {
        return cinemaHallDao.deleteCinemaHall(hallId);
    }
}
