package com.audible.service;

import java.util.List;

import com.audible.dto.AudiobookDto;
import com.audible.exception.AudibleException;

public interface AudiobookService {

    List<AudiobookDto> findAll()throws AudibleException;

    AudiobookDto findById(Long id) throws AudibleException;

    List<AudiobookDto> search(String query)throws AudibleException;
}
