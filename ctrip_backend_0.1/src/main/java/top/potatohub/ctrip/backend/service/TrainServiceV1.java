package top.potatohub.ctrip.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.potatohub.ctrip.backend.entities.Train;
import top.potatohub.ctrip.backend.entities.TrainSeat;
import top.potatohub.ctrip.backend.mapper.TrainMapper;

import java.util.Date;
import java.util.List;

@Service
public class TrainServiceV1 implements TrainService {

    @Autowired
    private TrainMapper trainMapper;

    @Override
    public List<Train> searchTrains(String departure_id,
                                    String departure_type,
                                    String arrival_id,
                                    String arrival_type,
                                    String date_string,
                                    String sort,
                                    int page, int size) {
        int offset = SearchParams.offset(page, size);
        Date date = SearchParams.date(date_string);
        String validSort = SearchParams.direction(sort);
        return trainMapper.searchTrains(departure_id, departure_type, arrival_id, arrival_type, date, validSort, offset, size);
    }

    @Override
    public List<TrainSeat> getTrainSeats(String trainId) {
        return trainMapper.getSeatsByTrainId(trainId);
    }
}
