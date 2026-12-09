package com.hrgait.iar;


import com.hrgait.iar.model.MeetingRoom;
import com.hrgait.iar.repository.MeetingRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MeetingRoomRepository roomRepository;

    @Override
    public void run(String... args) {
        if (roomRepository.count() == 0) {
            List<MeetingRoom> rooms = List.of(
                    new MeetingRoom(null, "Scomadi - Turismo 2", 8),
                    new MeetingRoom(null, "Scomadi - Turismo 3", 8),
                    new MeetingRoom(null, "Scomadi - Technica 2", 20),
                    new MeetingRoom(null, "Scomadi - Technica 3", 20),
                    new MeetingRoom(null, "Triumph - Speed 2", 10),
                    new MeetingRoom(null, "Head Office - Nusantara HO", 12)
            );
            roomRepository.saveAll(rooms);
        }
    }
}
