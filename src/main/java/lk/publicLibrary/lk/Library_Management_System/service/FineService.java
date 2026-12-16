package lk.publicLibrary.lk.Library_Management_System.service;

import lk.publicLibrary.lk.Library_Management_System.dto.FineDto;

import java.util.List;

public interface FineService {

    FineDto generateFine(Integer borrowingId);

    List<FineDto> getAllFines();

    FineDto getFineById(Integer fineId);

    FineDto payFine(Integer fineId);
}
