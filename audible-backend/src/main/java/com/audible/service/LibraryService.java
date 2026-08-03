package com.audible.service;

import java.util.List;

import com.audible.dto.AudiobookDto;
import com.audible.exception.AudibleException;

public interface LibraryService {

    List<AudiobookDto> viewLibrary(Long customerId)throws AudibleException;

    void addToLibrary(Long customerId, Long audioId)throws AudibleException;

    void addCartItemsToLibrary(Long customerId)throws AudibleException;

    void removeFromLibrary(Long customerId, Long audioId)throws AudibleException;
}

